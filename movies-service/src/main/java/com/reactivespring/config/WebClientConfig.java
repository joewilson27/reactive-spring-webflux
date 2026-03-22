package com.reactivespring.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.reactive.function.client.WebClient;

@Configuration
public class WebClientConfig {

    // this will automatically create the web client instance for your application
    @Bean
    public WebClient webClient(WebClient.Builder builder) {
        return builder.build();
    }

}
