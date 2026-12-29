package com.example.fakestore.config;

import java.time.Duration;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.web.client.RestClient;

@Configuration
public class FakeStoreClientConfig {

    @Bean
    public RestClient fakeStoreRestClient(
            RestClient.Builder builder,
            @Value("${fakestore.api.base-url}") String baseUrl,
            @Value("${fakestore.api.connect-timeout}") Duration connectTimeout,
            @Value("${fakestore.api.read-timeout}") Duration readTimeout) {
        SimpleClientHttpRequestFactory requestFactory = new SimpleClientHttpRequestFactory();
        requestFactory.setConnectTimeout(connectTimeout);
        requestFactory.setReadTimeout(readTimeout);

        return builder
                .baseUrl(baseUrl)
                .requestFactory(requestFactory)
                .build();
    }
}
