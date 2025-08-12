package com.example.orderservice.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import reactor.core.scheduler.Scheduler;
import reactor.core.scheduler.Schedulers;

@Configuration
public class ReactiveFeignSchedulerConfig {

    @Bean
    public Scheduler reactiveFeignScheduler() {
        return Schedulers.boundedElastic();
    }
}
