package com.example.productservice.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

@Configuration
@ConfigurationProperties(prefix = "topics")
@Data
public class TopicProps {
    private String users;
    private String products;
    private String orders;
}
