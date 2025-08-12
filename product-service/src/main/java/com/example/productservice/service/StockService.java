package com.example.productservice.service;

import com.example.productservice.entity.Product;
import com.example.productservice.exception.BadRequestException;
import com.example.productservice.exception.NotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.data.mongodb.core.FindAndModifyOptions;
import org.springframework.data.mongodb.core.ReactiveMongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.data.mongodb.core.query.Update;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import reactor.core.publisher.Mono;

@Service
@RequiredArgsConstructor
public class StockService {

    private final ReactiveMongoTemplate mongoTemplate;

    public Mono<Void> reserve(String id, int qty) {
        if (qty <= 0)
            return Mono.error(new ResponseStatusException(HttpStatus.BAD_REQUEST, "product.qty.invalid"));

        return mongoTemplate.findById(id, Product.class, "products")
                .switchIfEmpty(Mono.error(new ResponseStatusException(HttpStatus.NOT_FOUND, "product.not.found")))
                .flatMap(p -> {
                    if (p.getAmountAvailable() == null || p.getAmountAvailable() < qty) {
                        return Mono.error(new ResponseStatusException(HttpStatus.BAD_REQUEST, "product.stock.not.enough"));
                    }
                    Query q = new Query(Criteria.where("_id").is(id).and("amountAvailable").gte(qty));
                    Update u = new Update().inc("amountAvailable", -qty);
                    return mongoTemplate.findAndModify(q, u, FindAndModifyOptions.options().returnNew(true),
                                    Product.class, "products")
                            .switchIfEmpty(Mono.error(new ResponseStatusException(HttpStatus.BAD_REQUEST, "product.stock.race")));
                })
                .then();
    }


    /** Optional: release (add back) qty, used on order cancel/failure */
    public Mono<Void> release(String productId, int qty) {
        if (qty <= 0) {
            return Mono.error(new BadRequestException("product.qty.invalid"));
        }
        Query q = new Query(Criteria.where("_id").is(productId));
        Update u = new Update().inc("amountAvailable", qty);

        return mongoTemplate.findAndModify(
                        q, u, FindAndModifyOptions.options().returnNew(true),
                        Product.class, "products")
                .switchIfEmpty(Mono.error(new NotFoundException("product.not.found"))).then();
    }
}
