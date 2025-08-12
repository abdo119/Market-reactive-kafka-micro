package com.example.productservice.service;

import com.example.productservice.dto.*;
import com.example.productservice.entity.Product;
import lombok.RequiredArgsConstructor;
import org.bson.Document;
import org.springframework.data.domain.Sort;
import org.springframework.data.mongodb.core.ReactiveMongoTemplate;
import org.springframework.data.mongodb.core.aggregation.*;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.time.LocalDateTime;
import java.util.List;

import static org.springframework.data.mongodb.core.aggregation.Aggregation.*;

@Service
@RequiredArgsConstructor
public class ProductAggregationService {

    private final ReactiveMongoTemplate mongo;

    /* ========= Search with filters + paging ========= */

    public Flux<ProductResponse> findWithFilters(ProductFilter f) {
        Criteria criteria = buildCriteria(f);

        Sort order = resolveSort(f);
        Aggregation agg = newAggregation(
                match(criteria),
                sort(order),
                skip((long) f.getPage() * f.getSize()),
                limit(f.getSize()),
                project("id", "productName", "amountAvailable", "cost", "sellerId","creationDate") // keep output lean
        );

        return mongo.aggregate(agg, "products", Product.class)
                .map(this::toResponse);
    }

    public Mono<Long> countWithFilters(ProductFilter f) {
        Criteria criteria = buildCriteria(f);

        Aggregation agg = newAggregation(
                match(criteria),
                count().as("total")
        );

        return mongo.aggregate(agg, "products", Document.class)
                .map(doc -> {
                    Number n = doc.get("total", Number.class);
                    return n == null ? 0L : n.longValue();
                })
                .singleOrEmpty()
                .defaultIfEmpty(0L);
    }

    public Mono<PagedResponse<ProductResponse>> page(ProductFilter f) {
        Mono<List<ProductResponse>> content = findWithFilters(f).collectList();
        Mono<Long> total = countWithFilters(f);

        return Mono.zip(content, total).map(tuple -> {
            List<ProductResponse> items = tuple.getT1();
            long totalElements = tuple.getT2();
            int totalPages = (int) Math.ceil(totalElements / (double) f.getSize());

            return PagedResponse.<ProductResponse>builder()
                    .content(items)
                    .totalElements(totalElements)
                    .page(f.getPage())
                    .size(f.getSize())
                    .totalPages(totalPages)
                    .hasNext(f.getPage() + 1 < totalPages)
                    .build();
        });
    }

    /* ========= Analytics 1: Price histogram with $bucket =========
       Buckets: [0,500), [500,1000), [1000,2000), >=2000
     */

    public Flux<PriceBucket> priceHistogram() {
        BucketOperation bucket = bucket("cost")
                .withBoundaries(0, 500, 1000, 2000)   // open-closed intervals: [0,500), [500,1000), [1000,2000)
                .withDefaultBucket("2000+")           // >=2000
                .andOutputCount().as("count");

        Aggregation agg = newAggregation(bucket, project("count").and("_id").as("bucket"));

        // _id for numeric ranges will be 0/500/1000/2000; default is "2000+"
        return mongo.aggregate(agg, "products", Document.class)
                .map(doc -> {
                    Object id = doc.get("_id");
                    String label;
                    if (id instanceof Number n) {
                        int lower = n.intValue();
                        label = switch (lower) {
                            case 0 -> "0-499";
                            case 500 -> "500-999";
                            case 1000 -> "1000-1999";
                            default -> "2000+";
                        };
                    } else {
                        label = String.valueOf(id);
                    }
                    return new PriceBucket(label, doc.getInteger("count", 0));
                });
    }

    /* ========= Analytics 2: Top sellers by total stock value =========
       stockValue = amountAvailable * cost
     */

    public Flux<TopSeller> topSellers(int limit) {
        Aggregation agg = newAggregation(
                project("sellerId", "amountAvailable", "cost")
                        .andExpression("amountAvailable * cost").as("stockValue"),
                group("sellerId").sum("stockValue").as("totalStockValue"),
                project("totalStockValue").and("_id").as("sellerId"),
                sort(Sort.by(Sort.Direction.DESC, "totalStockValue")),
                limit(Math.min(Math.max(limit, 1), 50))
        );

        return mongo.aggregate(agg, "products", Document.class)
                .map(doc -> {
                    Number n = doc.get("totalStockValue", Number.class);
                    long total = n == null ? 0L : n.longValue();
                    return new TopSeller(doc.getString("sellerId"), total);
                });
    }

    /* ========= Analytics 3: Created per day (last N days) ========= */

    public Flux<DailyCreated> createdPerDay(int daysBack) {
        LocalDateTime from = LocalDateTime.now().minusDays(Math.max(daysBack, 1));

        Aggregation agg = newAggregation(
                match(Criteria.where("creationDate").gte(from)),
                project().and(DateOperators.DateToString
                        .dateOf("creationDate")
                        .toString("%Y-%m-%d")).as("day"),
                group("day").count().as("count"),
                project("count").and("_id").as("day"),
                sort(Sort.by(Sort.Direction.ASC, "day"))
        );

        return mongo.aggregate(agg, "products", Document.class)
                .map(doc -> new DailyCreated(doc.getString("day"), doc.getInteger("count", 0)));
    }

    /* ===================== Helpers ===================== */

    private Criteria buildCriteria(ProductFilter f) {
        Criteria current = null;



        Criteria seller = (f.getSellerId() != null && !f.getSellerId().isBlank())
                ? Criteria.where("sellerId").is(f.getSellerId())
                : null;

        Criteria min = (f.getMinPrice() != null)
                ? Criteria.where("cost").gte(f.getMinPrice())
                : null;

        Criteria max = (f.getMaxPrice() != null)
                ? Criteria.where("cost").lte(f.getMaxPrice())
                : null;

        Criteria stock = (Boolean.TRUE.equals(f.getInStockOnly()))
                ? Criteria.where("amountAvailable").gt(0)
                : null;

        Criteria createdFrom = (f.getCreatedFrom() != null)
                ? Criteria.where("creationDate").gte(f.getCreatedFrom())
                : null;

        Criteria createdTo = (f.getCreatedTo() != null)
                ? Criteria.where("creationDate").lte(f.getCreatedTo())
                : null;

        for (Criteria c : new Criteria[]{ seller, min, max, stock, createdFrom, createdTo}) {
            if (c == null) continue;
            current = (current == null) ? c : new Criteria().andOperator(current, c);
        }
        return current == null ? new Criteria() : current;
    }

    private Sort resolveSort(ProductFilter f) {
        Sort.Direction dir = "asc".equalsIgnoreCase(f.getSortDir()) ? Sort.Direction.ASC : Sort.Direction.DESC;
        String by = (f.getSortBy() == null || f.getSortBy().isBlank()) ? "id" : f.getSortBy();
        return switch (by) {
            case "name" -> Sort.by(dir, "productName");
            case "cost" -> Sort.by(dir, "cost");
            case "stock" -> Sort.by(dir, "amountAvailable");
            case "created" -> Sort.by(dir, "creationDate");
            default -> Sort.by(dir, "id");
        };
    }

    private ProductResponse toResponse(Product p) {
        return ProductResponse.builder()
                .id(p.getId())
                .productName(p.getProductName())
                .amountAvailable(p.getAmountAvailable())
                .cost(p.getCost())
                .sellerId(p.getSellerId())
                .createdAt(p.getCreationDate())
                .build();
    }

}
