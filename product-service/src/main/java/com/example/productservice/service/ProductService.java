package com.example.productservice.service;

import com.example.productservice.dto.PagedResponse;
import com.example.productservice.dto.ProductRequest;
import com.example.productservice.dto.ProductResponse;
import com.example.productservice.event.Events;
import com.example.productservice.event.ProductEvent;
import com.example.productservice.exception.BadRequestException;
import com.example.productservice.exception.NotFoundException;
import com.example.productservice.entity.Product;
import com.example.productservice.exception.UnauthorizedException;
import com.example.productservice.producer.GenericEventProducer;
import com.example.productservice.repository.ProductRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Sort;
import org.springframework.data.mongodb.core.ReactiveMongoTemplate;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ProductService {

    private final ReactiveMongoTemplate mongoTemplate;
    private final ProductRepository productRepository;
    private final GenericEventProducer eventProducer;   // inject it
    private final String PRODUCTS_TOPIC = "products";   // or pull from props


    public Mono<PagedResponse<ProductResponse>> getAll(int page, int size, String sort) {
        int safePage = Math.max(page, 0);
        int safeSize = Math.min(Math.max(size, 1), 100); // cap page size

        // build the base query (add Criteria here if you add filters later)
        Query pageQuery = new Query()
                .with(parseSort(sort))
                .skip((long) safePage * safeSize)
                .limit(safeSize);

        // count must use the same criteria but without skip/limit/sort
        Query countQuery = new Query(); // same criteria as pageQuery if you add filters

        Mono<Long> totalMono = mongoTemplate.count(countQuery, Product.class);
        Mono<List<ProductResponse>> contentMono = mongoTemplate.find(pageQuery, Product.class)
                .map(this::mapToResponse)
                .collectList();

        return Mono.zip(contentMono, totalMono)
                .map(tuple -> {
                    List<ProductResponse> content = tuple.getT1();
                    long total = tuple.getT2();
                    int totalPages = (int) Math.ceil(total / (double) safeSize);
                    boolean hasNext = safePage + 1 < totalPages;

                    return PagedResponse.<ProductResponse>builder()
                            .content(content)
                            .totalElements(total)
                            .page(safePage)
                            .size(safeSize)
                            .totalPages(totalPages)
                            .hasNext(hasNext)
                            .build();
                });
    }

    public Mono<ProductResponse> getById(String id) {
        return productRepository.findById(id)
                .map(this::mapToResponse)
                .switchIfEmpty(Mono.error(new NotFoundException("product.not.found")));
    }

    public Mono<ProductResponse> create(ProductRequest request, String userId) {
        if (request.getCost() % 5 != 0) {
            return Mono.error(new BadRequestException("product.cost.invalid"));
        }

        Product product = Product.builder()
                .productName(request.getProductName())
                .amountAvailable(request.getAmountAvailable())
                .cost(request.getCost())
                .sellerId(userId)
                .creationDate(LocalDateTime.now())
                .build();

        return productRepository.save(product)
                .flatMap(saved -> {
                    var evt = ProductEvent.builder()
                            .id(saved.getId())
                            .productName(saved.getProductName())
                            .amountAvailable(saved.getAmountAvailable())
                            .cost(saved.getCost())
                            .sellerId(saved.getSellerId())
                            .time(saved.getCreationDate())
                            .eventType(Events.PRODUCT_CREATED)
                            .build();

                    return eventProducer
                            .send(PRODUCTS_TOPIC, saved.getId(), evt)
                            .thenReturn(mapToResponse(saved));
                });
    }

    public Mono<Void> delete(String id, String userId) {
        return productRepository.findById(id)
                .switchIfEmpty(Mono.error(new NotFoundException("product.not.found")))
                .flatMap(product -> {
                    if (!product.getSellerId().equals(userId)) {
                        return Mono.error(new UnauthorizedException("unauthorized"));
                    }
                    var evt = ProductEvent.builder()
                            .id(product.getId())
                            .sellerId(product.getSellerId())
                            .cost(product.getCost())
                            .amountAvailable(product.getAmountAvailable())
                            .productName(product.getProductName())
                            .eventType(Events.PRODUCT_DELETED)
                            .time(LocalDateTime.now())
                            .build();

                    return productRepository.deleteById(id)
                            .then(eventProducer.send(PRODUCTS_TOPIC, product.getId(), evt))
                            .then();
                });
    }



    private ProductResponse mapToResponse(Product product) {
        return ProductResponse.builder()
                .id(product.getId())
                .productName(product.getProductName())
                .amountAvailable(product.getAmountAvailable())
                .cost(product.getCost())
                .sellerId(product.getSellerId())
                .createdAt(product.getCreationDate())
                .build();
    }
    private Sort parseSort(String sortParam) {
        if (sortParam == null || sortParam.isBlank()) {
            return Sort.by(Sort.Order.asc("productName"));
        }
        String[] orders = sortParam.split(";");
        List<Sort.Order> list = new ArrayList<>();
        for (String o : orders) {
            String[] parts = o.split(",");
            String field = parts[0].trim();
            String dir = (parts.length > 1 ? parts[1].trim() : "asc");
            if (field.isEmpty()) continue;
            list.add("desc".equalsIgnoreCase(dir)
                    ? Sort.Order.desc(field)
                    : Sort.Order.asc(field));
        }
        return list.isEmpty() ? Sort.by(Sort.Order.asc("productName")) : Sort.by(list);
    }
}
