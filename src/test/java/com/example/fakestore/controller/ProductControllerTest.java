package com.example.fakestore.controller;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.example.fakestore.dto.ProductPageResponse;
import com.example.fakestore.dto.ProductResponse;
import com.example.fakestore.exception.GlobalExceptionHandler;
import com.example.fakestore.service.ProductService;
import java.math.BigDecimal;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest(ProductController.class)
@Import(GlobalExceptionHandler.class)
class ProductControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private ProductService productService;

    @Test
    void createProductReturns201AndLocationHeader() throws Exception {
        when(productService.createProduct(any()))
                .thenReturn(new ProductResponse(
                        12L,
                        "Desk lamp",
                        new BigDecimal("24.50"),
                        "A useful desk lamp",
                        "Home",
                        null));

        mockMvc.perform(post("/api/products")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "title": "Desk lamp",
                                  "price": 24.50,
                                  "description": "A useful desk lamp",
                                  "category": "Home"
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", org.hamcrest.Matchers.endsWith("/api/products/12")))
                .andExpect(jsonPath("$.id").value(12))
                .andExpect(jsonPath("$.title").value("Desk lamp"));
    }

    @Test
    void emptyTitleReturnsFieldLevelBadRequest() throws Exception {
        mockMvc.perform(post("/api/products")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "title": "",
                                  "price": 24.50,
                                  "description": "A useful desk lamp",
                                  "category": "Home"
                                }
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.fieldErrors[0].field").value("title"));
    }

    @Test
    void listProductsPassesPaginationAndSortToService() throws Exception {
        when(productService.getAllProducts(any()))
                .thenReturn(new ProductPageResponse(List.of(), 1, 5, 0, 0, true));

        mockMvc.perform(get("/api/products")
                        .param("page", "1")
                        .param("size", "5")
                        .param("sortBy", "price")
                        .param("direction", "desc"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.pageNumber").value(1))
                .andExpect(jsonPath("$.pageSize").value(5))
                .andExpect(jsonPath("$.products").isArray());

        verify(productService).getAllProducts(
                PageRequest.of(1, 5, Sort.by(Sort.Direction.DESC, "price")));
    }

    @Test
    void negativePageReturnsFieldLevelBadRequest() throws Exception {
        mockMvc.perform(get("/api/products").param("page", "-1"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fieldErrors[0].field").value("page"));
    }
}
