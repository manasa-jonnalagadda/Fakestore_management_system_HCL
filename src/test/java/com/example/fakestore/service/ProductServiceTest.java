package com.example.fakestore.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.example.fakestore.dto.ProductPageResponse;
import com.example.fakestore.dto.ProductRequest;
import com.example.fakestore.dto.ProductResponse;
import com.example.fakestore.entity.Product;
import com.example.fakestore.exception.ProductNotFoundException;
import com.example.fakestore.repository.ProductRepository;
import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;

@ExtendWith(MockitoExtension.class)
class ProductServiceTest {

    @Mock
    private ProductRepository productRepository;

    @InjectMocks
    private ProductService productService;

    @Test
    void createProductPersistsProductAndReturnsResponseDto() {
        when(productRepository.save(any(Product.class))).thenAnswer(invocation -> {
            Product product = invocation.getArgument(0);
            product.setId(12L);
            return product;
        });

        ProductResponse response = productService.createProduct(validRequest());

        assertEquals(12L, response.id());
        assertEquals("Desk lamp", response.title());
        assertEquals(new BigDecimal("24.50"), response.price());
        verify(productRepository).save(any(Product.class));
    }

    @Test
    void getAllProductsReturnsPageMetadataAndMappedProducts() {
        PageRequest pageable = PageRequest.of(1, 2, Sort.by("price"));
        Product product = new Product(
                "Desk lamp",
                new BigDecimal("24.50"),
                "A useful desk lamp",
                "Home",
                "https://example.test/lamp.png");
        product.setId(12L);
        when(productRepository.findAll(pageable))
                .thenReturn(new PageImpl<>(List.of(product), pageable, 3));

        ProductPageResponse response = productService.getAllProducts(pageable);

        assertEquals(1, response.pageNumber());
        assertEquals(2, response.pageSize());
        assertEquals(3, response.totalElements());
        assertEquals(2, response.totalPages());
        assertEquals(true, response.lastPage());
        assertEquals(12L, response.products().get(0).id());
    }

    @Test
    void getProductByIdThrowsWhenProductDoesNotExist() {
        when(productRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(ProductNotFoundException.class, () -> productService.getProductById(99L));
    }

    private ProductRequest validRequest() {
        return new ProductRequest(
                "Desk lamp",
                new BigDecimal("24.50"),
                "A useful desk lamp",
                "Home",
                "https://example.test/lamp.png");
    }
}
