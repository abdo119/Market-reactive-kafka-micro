package com.example.orderservice.config;

import org.springframework.http.HttpHeaders;
import org.springframework.stereotype.Component;
import reactivefeign.client.ReactiveHttpRequest;
import reactivefeign.client.ReactiveHttpRequestInterceptor;
import reactor.core.publisher.Mono;

import java.util.List;

import static com.example.orderservice.config.TokenCaptureFilter.CTX_KEY;


@Component
public class FeignTokenInterceptor implements ReactiveHttpRequestInterceptor {

    @Override
    public Mono<ReactiveHttpRequest> apply(ReactiveHttpRequest request) {
        return Mono.deferContextual(ctx -> {
            if (ctx.hasKey(CTX_KEY)) {
                String token = ctx.get(CTX_KEY);
                request.headers().put(HttpHeaders.AUTHORIZATION, List.of("Bearer " + token));
            }
            return Mono.just(request);
        });
    }
}
