package com.example.fakestore.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withException;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withStatus;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withSuccess;

import com.example.fakestore.dto.ExternalProductResponse;
import com.example.fakestore.exception.ExternalApiException;
import java.net.SocketTimeoutException;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.web.client.RestClient;

class FakeStoreProductServiceTest {

    private static final String BASE_URL = "https://fakestoreapi.test";

    private MockRestServiceServer mockServer;
    private FakeStoreProductService fakeStoreProductService;

    @BeforeEach
    void setUp() {
        RestClient.Builder builder = RestClient.builder().baseUrl(BASE_URL);
        mockServer = MockRestServiceServer.bindTo(builder).build();
        fakeStoreProductService = new FakeStoreProductService(builder.build());
    }

    @AfterEach
    void verifyRequests() {
        mockServer.verify();
    }

    @Test
    void getProductByIdReturnsExternalDtoWithNestedRating() {
        mockServer.expect(requestTo(BASE_URL + "/products/1"))
                .andRespond(withSuccess("""
                        {
                          "id": 1,
                          "title": "External product",
                          "price": 12.50,
                          "description": "A product from the external store",
                          "category": "electronics",
                          "image": "https://example.test/product.png",
                          "rating": { "rate": 4.2, "count": 10 }
                        }
                        """, MediaType.APPLICATION_JSON));

        ExternalProductResponse response = fakeStoreProductService.getProductById(1L);

        assertEquals(1L, response.id());
        assertEquals("External product", response.title());
        assertEquals(4.2, response.rating().rate().doubleValue());
        assertEquals(10, response.rating().count());
    }

    @Test
    void getProductByIdMapsUpstreamNotFoundTo404() {
        mockServer.expect(requestTo(BASE_URL + "/products/42"))
                .andRespond(withStatus(HttpStatus.NOT_FOUND));

        ExternalApiException exception = assertThrows(
                ExternalApiException.class,
                () -> fakeStoreProductService.getProductById(42L));

        assertEquals(HttpStatus.NOT_FOUND, exception.getStatus());
    }

    @Test
    void getProductByIdMapsTimeoutTo504() {
        mockServer.expect(requestTo(BASE_URL + "/products/1"))
                .andRespond(withException(new SocketTimeoutException("timed out")));

        ExternalApiException exception = assertThrows(
                ExternalApiException.class,
                () -> fakeStoreProductService.getProductById(1L));

        assertEquals(HttpStatus.GATEWAY_TIMEOUT, exception.getStatus());
    }
}
