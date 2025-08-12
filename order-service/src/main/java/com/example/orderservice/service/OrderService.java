package com.example.orderservice.service;

import com.example.orderservice.dto.*;
import com.example.orderservice.dto.proxy.ProductResponse;
import com.example.orderservice.event.Events;
import com.example.orderservice.event.OrderEvent;
import com.example.orderservice.excption.BadRequestException;
import com.example.orderservice.excption.NotFoundException;
import com.example.orderservice.model.Order;
import com.example.orderservice.model.OrderStatus;
import com.example.orderservice.producer.GenericEventProducer;
import com.example.orderservice.repository.OrderRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.time.LocalDateTime;
import java.util.List;
@Slf4j
@Service
@RequiredArgsConstructor
public class OrderService {

    private final OrderRepository orderRepository;
    private final ProductService productService;
    private final GenericEventProducer eventProducer;

    private final String ORDERS_TOPIC = "orders";

    public Mono<OrderResponse> placeOrder(String buyerId, CreateOrderRequest req) {
        if (req.getItems() == null || req.getItems().isEmpty()) {
            return Mono.error(new BadRequestException("order.items.required"));
        }

        // Load each product, validate qty & price, build items
        return Mono.defer(() ->
                reactor.core.publisher.Flux.fromIterable(req.getItems())
                        .flatMap(i -> productService.getProductById(i.getProductId())
                                .switchIfEmpty(Mono.error(new NotFoundException("product.not.found")))
                                .flatMap(p -> validateAndBuildItem(i.getQuantity(), p)))
                        .collectList()
        ).flatMap(items -> {
            int total = items.stream().mapToInt(OrderItem::getLineTotal).sum();

            Order order = Order.builder()
                    .buyerId(buyerId)
                    .items(items)
                    .total(total)
                    .status(OrderStatus.PENDING)
                    .createdAt(LocalDateTime.now())
                    .build();

            // Reserve stock in product-service (simple, no distributed txn)
            return reactor.core.publisher.Flux.fromIterable(items)
                    .flatMap(it -> productService.reserve(it.getProductId(), it.getQuantity()))
                    .then(orderRepository.save(order))
                    .flatMap(saved -> emitEvent(saved,Events.ORDER_CREATED).thenReturn(toResponse(saved)));
        });
    }

    public Mono<OrderResponse> getById(String id, String requesterId, boolean isAdmin) {
        return orderRepository.findById(id)
                .switchIfEmpty(Mono.error(new NotFoundException("order.not.found")))
                .flatMap(o -> {
                    if (!isAdmin && !o.getBuyerId().equals(requesterId)) {
                        return Mono.error(new BadRequestException("forbidden"));
                    }
                    return Mono.just(toResponse(o));
                });
    }

    public Mono<Void> takeAction(String id, String requesterId, boolean isAdmin, OrderStatus target) {
        return orderRepository.findById(id)
                .switchIfEmpty(Mono.error(new NotFoundException("order.not.found")))
                .flatMap(o -> {
                    // auth
                    if (!isAdmin && !o.getBuyerId().equals(requesterId)) {
                        return Mono.error(new BadRequestException("forbidden"));
                    }

                    OrderStatus current = o.getStatus();

                    // Idempotent no-op
                    if (current == target) {
                        return Mono.empty();
                    }

                    // Validate transition
                    if (!isAllowed(current, target)) {
                        return Mono.error(new BadRequestException("order.not.cancelable"));
                    }

                    Mono<Void> stockOp;
                    if (current == OrderStatus.PENDING && target == OrderStatus.CANCELED) {
                        stockOp = Flux.fromIterable(o.getItems())
                                .concatMap(i -> productService.release(i.getProductId(), i.getQuantity()))
                                .then();
                    } else if (current == OrderStatus.CANCELED && target == OrderStatus.CONFIRMED) {
                        stockOp = Flux.fromIterable(o.getItems())
                                .concatMap(i -> productService.reserve(i.getProductId(), i.getQuantity()))
                                .then();
                    } else if (current == OrderStatus.PENDING && target == OrderStatus.CONFIRMED) {
                        stockOp = Flux.fromIterable(o.getItems())
                                .concatMap(i -> productService.reserve(i.getProductId(), i.getQuantity()))
                                .then();
                    } else {
                        stockOp = Mono.empty();
                    }
                    Events event = toEvent(current, target);

                    return stockOp
                            .then(Mono.defer(() -> {          // save after stock ops
                                o.setStatus(target);
                                return orderRepository.save(o);
                            }))
                            .flatMap(saved -> emitEvent(saved, event))  // <-- COMPOSE the Kafka send
                            .then();
                })
                .doOnSubscribe(s -> log.info("updateOrderStatus start id={}, target={}", id, target))
                .doOnSuccess(v -> log.info("updateOrderStatus done id={}, target={}", id, target))
                .doOnError(e -> log.error("updateOrderStatus failed id={}, target={}, err={}", id, target, e.toString()));
    }

    private Events toEvent(OrderStatus from, OrderStatus to) {
        if (from == OrderStatus.PENDING && to == OrderStatus.CANCELED)   return Events.ORDER_CANCELLED;
        if (from == OrderStatus.PENDING && to == OrderStatus.CONFIRMED)  return Events.ORDER_CREATED;
        return Events.ORDER_CANCELLED; // fallback
    }

    private boolean isAllowed(OrderStatus from, OrderStatus to) {
        if (from == OrderStatus.PENDING && (to == OrderStatus.CANCELED || to == OrderStatus.CONFIRMED)) return true;
        if (from == OrderStatus.CANCELED && to == OrderStatus.CONFIRMED) return true;
        // allow idempotent handled earlier
        return false;
    }

    private Mono<OrderItem> validateAndBuildItem(int qty, ProductResponse p) {
        if (qty <= 0) return Mono.error(new BadRequestException("qty.invalid"));
        if (p.getAmountAvailable() == null || p.getAmountAvailable() < qty) {
            return Mono.error(new BadRequestException("stock.not.enough"));
        }
        int unit = p.getCost();
        int lineTotal = unit * qty;
        return Mono.just(OrderItem.builder()
                .productId(p.getId())
                .productName(p.getProductName())
                .quantity(qty)
                .unitPrice(unit)
                .lineTotal(lineTotal)
                .build());
    }

    private Mono<Void> emitEvent(Order saved,Events events) {
        var evtItems = saved.getItems().stream().map(i ->
                Item.builder()
                        .productId(i.getProductId())
                        .quantity(i.getQuantity())
                        .unitPrice(i.getUnitPrice())
                        .lineTotal(i.getLineTotal())
                        .build()
        ).toList();

        var evt = OrderEvent.builder()
                .orderId(saved.getId())
                .buyerId(saved.getBuyerId())
                .items(evtItems)
                .total(saved.getTotal())
                .time(saved.getCreatedAt())
                .cost(saved.getTotal())
                .eventType(events)
                .build();

        return eventProducer.send(ORDERS_TOPIC, saved.getId(), evt);
    }

    private OrderResponse toResponse(Order o) {
        List<OrderItem> lines = o.getItems().stream().map(i ->
                OrderItem.builder()
                        .productId(i.getProductId())
                        .productName(i.getProductName())
                        .quantity(i.getQuantity())
                        .unitPrice(i.getUnitPrice())
                        .lineTotal(i.getLineTotal())
                        .build()
        ).toList();

        return OrderResponse.builder()
                .id(o.getId())
                .buyerId(o.getBuyerId())
                .items(lines)
                .total(o.getTotal())
                .status(o.getStatus().name())
                .createdAt(o.getCreatedAt())
                .build();
    }

    public Flux<OrderResponse> getMyOrders(String buyerId) {
        return orderRepository.findByBuyerId(buyerId)
                .filter(order -> order.getStatus() != OrderStatus.CANCELED)
                .map(this::mapToResponse);
    }
    private OrderResponse mapToResponse(Order order) {
        return OrderResponse.builder()
                .id(order.getId())
                .buyerId(order.getBuyerId())
                .items(
                        order.getItems().stream()
                                .map(line -> OrderItem.builder()
                                        .productId(line.getProductId())
                                        .productName(line.getProductName())
                                        .quantity(line.getQuantity())
                                        .unitPrice(line.getUnitPrice())
                                        .lineTotal(line.getLineTotal())
                                        .build()
                                )
                                .toList()
                )
                .total(order.getTotal())
                .status(order.getStatus().toString())
                .createdAt(order.getCreatedAt())
                .build();
    }


}
