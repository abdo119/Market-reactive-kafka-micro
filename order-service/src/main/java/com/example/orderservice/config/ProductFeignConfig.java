package com.example.orderservice.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import reactivefeign.client.ReactiveHttpRequestInterceptor;

@Configuration
public class ProductFeignConfig {

    @Bean
    public ReactiveHttpRequestInterceptor authInterceptor(FeignTokenInterceptor delegate) {
        // expose as ReactiveHttpRequestInterceptor so Feign picks it up
        return delegate;
    }

    // If it doesn’t pick up in your setup, use an array:
    // @Bean
    // public ReactiveHttpRequestInterceptor[] interceptors(FeignTokenInterceptor i) {
    //     return new ReactiveHttpRequestInterceptor[]{ i };
    // }
}
