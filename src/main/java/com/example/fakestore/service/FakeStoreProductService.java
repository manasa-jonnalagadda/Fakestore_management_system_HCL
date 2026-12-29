package com.example.fakestore.service;

import com.example.fakestore.dto.ExternalProductResponse;
import com.example.fakestore.exception.ExternalApiException;
import java.net.SocketTimeoutException;
import java.net.http.HttpTimeoutException;
import java.util.List;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestClientResponseException;

@Service
public class FakeStoreProductService {

    private final RestClient restClient;

    public FakeStoreProductService(RestClient fakeStoreRestClient) {
        this.restClient = fakeStoreRestClient;
    }

    public List<ExternalProductResponse> getProducts() {
        List<ExternalProductResponse> products;
        try {
            products = restClient.get()
                    .uri("/products")
                    .retrieve()
                    .body(new ParameterizedTypeReference<>() {
                    });
        } catch (RestClientResponseException exception) {
            throw mapResponseFailure(exception, false);
        } catch (ResourceAccessException exception) {
            throw mapConnectionFailure(exception);
        } catch (RestClientException exception) {
            throw invalidResponse(exception);
        }

        if (products == null) {
            throw invalidResponse(null);
        }

        return products.stream()
                .map(this::validateProduct)
                .toList();
    }

    public ExternalProductResponse getProductById(Long id) {
        ExternalProductResponse product;
        try {
            product = restClient.get()
                    .uri("/products/{id}", id)
                    .retrieve()
                    .body(ExternalProductResponse.class);
        } catch (RestClientResponseException exception) {
            throw mapResponseFailure(exception, true);
        } catch (ResourceAccessException exception) {
            throw mapConnectionFailure(exception);
        } catch (RestClientException exception) {
            throw invalidResponse(exception);
        }

        return validateProduct(product);
    }

    private ExternalProductResponse validateProduct(ExternalProductResponse product) {
        if (product == null
                || product.id() == null
                || product.title() == null
                || product.title().isBlank()
                || product.price() == null
                || product.description() == null
                || product.category() == null
                || product.image() == null
                || product.rating() == null
                || product.rating().rate() == null
                || product.rating().count() == null) {
            throw invalidResponse(null);
        }

        return product;
    }

    private ExternalApiException mapResponseFailure(
            RestClientResponseException exception,
            boolean productRequest) {
        int upstreamStatus = exception.getStatusCode().value();
        if (productRequest && upstreamStatus == HttpStatus.NOT_FOUND.value()) {
            return new ExternalApiException(
                    "The requested FakeStore product was not found",
                    HttpStatus.NOT_FOUND,
                    exception);
        }
        if (upstreamStatus == HttpStatus.GATEWAY_TIMEOUT.value()) {
            return new ExternalApiException(
                    "The FakeStore API request timed out",
                    HttpStatus.GATEWAY_TIMEOUT,
                    exception);
        }
        return new ExternalApiException(
                "The FakeStore API returned an unsuccessful response",
                HttpStatus.BAD_GATEWAY,
                exception);
    }

    private ExternalApiException mapConnectionFailure(ResourceAccessException exception) {
        if (hasTimeoutCause(exception)) {
            return new ExternalApiException(
                    "The FakeStore API request timed out",
                    HttpStatus.GATEWAY_TIMEOUT,
                    exception);
        }
        return new ExternalApiException(
                "The FakeStore API is unavailable",
                HttpStatus.BAD_GATEWAY,
                exception);
    }

    private boolean hasTimeoutCause(Throwable exception) {
        for (Throwable cause = exception; cause != null; cause = cause.getCause()) {
            if (cause instanceof SocketTimeoutException || cause instanceof HttpTimeoutException) {
                return true;
            }
        }
        return false;
    }

    private ExternalApiException invalidResponse(Throwable cause) {
        return new ExternalApiException(
                "The FakeStore API returned an invalid response",
                HttpStatus.BAD_GATEWAY,
                cause);
    }
}
