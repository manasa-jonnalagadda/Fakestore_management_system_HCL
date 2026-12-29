package com.example.fakestore.dto;

import java.util.List;

public record ProductPageResponse(
        List<ProductResponse> products,
        int pageNumber,
        int pageSize,
        long totalElements,
        int totalPages,
        boolean lastPage) {
}
