package com.example.fakestore.service;

import com.example.fakestore.dto.ProductRequest;
import com.example.fakestore.dto.ProductPageResponse;
import com.example.fakestore.dto.ProductResponse;
import com.example.fakestore.entity.Product;
import com.example.fakestore.exception.ProductNotFoundException;
import com.example.fakestore.repository.ProductRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class ProductService {

    private final ProductRepository productRepository;

    public ProductService(ProductRepository productRepository) {
        this.productRepository = productRepository;
    }

    public ProductResponse createProduct(ProductRequest request) {
        Product product = new Product(
                request.title(),
                request.price(),
                request.description(),
                request.category(),
                request.image());

        return toResponse(productRepository.save(product));
    }

    @Transactional(readOnly = true)
    public ProductPageResponse getAllProducts(Pageable pageable) {
        Page<Product> productPage = productRepository.findAll(pageable);
        return new ProductPageResponse(
                productPage.getContent().stream().map(this::toResponse).toList(),
                productPage.getNumber(),
                productPage.getSize(),
                productPage.getTotalElements(),
                productPage.getTotalPages(),
                productPage.isLast());
    }

    @Transactional(readOnly = true)
    public ProductResponse getProductById(Long id) {
        return toResponse(findProductById(id));
    }

    public ProductResponse updateProduct(Long id, ProductRequest request) {
        Product product = findProductById(id);
        product.setTitle(request.title());
        product.setPrice(request.price());
        product.setDescription(request.description());
        product.setCategory(request.category());
        product.setImage(request.image());

        return toResponse(productRepository.save(product));
    }

    public void deleteProduct(Long id) {
        productRepository.delete(findProductById(id));
    }

    private Product findProductById(Long id) {
        return productRepository.findById(id)
                .orElseThrow(() -> new ProductNotFoundException(id));
    }

    private ProductResponse toResponse(Product product) {
        return new ProductResponse(
                product.getId(),
                product.getTitle(),
                product.getPrice(),
                product.getDescription(),
                product.getCategory(),
                product.getImage());
    }
}
