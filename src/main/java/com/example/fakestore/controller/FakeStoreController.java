package com.example.fakestore.controller;

import com.example.fakestore.dto.ExternalProductResponse;
import com.example.fakestore.service.FakeStoreProductService;
import jakarta.validation.constraints.Positive;
import java.util.List;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/fakestore/products")
@Validated
public class FakeStoreController {

    private final FakeStoreProductService fakeStoreProductService;

    public FakeStoreController(FakeStoreProductService fakeStoreProductService) {
        this.fakeStoreProductService = fakeStoreProductService;
    }

    @GetMapping
    public ResponseEntity<List<ExternalProductResponse>> getProducts() {
        return ResponseEntity.ok(fakeStoreProductService.getProducts());
    }

    @GetMapping("/{id}")
    public ResponseEntity<ExternalProductResponse> getProductById(
            @PathVariable @Positive(message = "Product ID must be positive") Long id) {
        return ResponseEntity.ok(fakeStoreProductService.getProductById(id));
    }
}
