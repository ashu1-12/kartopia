package com.ecommerce.flipkartclone.serviceImpl;

import com.ecommerce.flipkartclone.dto.ProductRequest;
import com.ecommerce.flipkartclone.dto.ProductResponse;
import com.ecommerce.flipkartclone.entity.Product;
import com.ecommerce.flipkartclone.repository.ProductRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.*;

public class ProductServiceImplTest {

    private ProductRepository productRepository;
    private ProductServiceImpl productService;

    @BeforeEach
    void setUp() {
        productRepository = mock(ProductRepository.class);
        productService = new ProductServiceImpl(productRepository);
    }

    private ProductRequest buildRequest() {
        ProductRequest req = new ProductRequest();
        req.setName("iPhone 15");
        req.setDescription("Latest iPhone");
        req.setBrand("Apple");
        req.setPrice(BigDecimal.valueOf(79999));
        req.setStockQuantity(10);
        req.setImageUrl("https://example.com/iphone15.jpg");
        return req;
    }

    private Product buildEntity() {
        Product p = new Product();
        p.setId(1L);
        p.setName("iPhone 15");
        p.setDescription("Latest iPhone");
        p.setBrand("Apple");
        p.setPrice(BigDecimal.valueOf(79999));
        p.setStockQuantity(10);
        p.setImageUrl("https://example.com/iphone15.jpg");
        return p;
    }

    @Test
    void createProduct_shouldSaveAndReturnResponse() {
        ProductRequest req = buildRequest();
        Product saved = buildEntity();

        given(productRepository.save(any(Product.class))).willReturn(saved);

        ProductResponse resp = productService.createProduct(req);

        assertThat(resp.getId()).isEqualTo(1L);
        assertThat(resp.getName()).isEqualTo("iPhone 15");
        verify(productRepository).save(any(Product.class));
    }

    @Test
    void getProductById_shouldReturn_whenFound() {
        Product product = buildEntity();
        given(productRepository.findById(1L)).willReturn(Optional.of(product));

        ProductResponse resp = productService.getProductById(1L);

        assertThat(resp.getId()).isEqualTo(1L);
        assertThat(resp.getBrand()).isEqualTo("Apple");
        verify(productRepository).findById(1L);
    }

    @Test
    void getProductById_shouldThrow_whenNotFound() {
        given(productRepository.findById(1L)).willReturn(Optional.empty());

        assertThrows(IllegalArgumentException.class,
                () -> productService.getProductById(1L));

        verify(productRepository).findById(1L);
    }

    @Test
    void getAllProducts_shouldReturnList() {
        Product p1 = buildEntity();
        Product p2 = buildEntity();
        p2.setId(2L);
        p2.setName("Galaxy S24");
        p2.setBrand("Samsung");

        given(productRepository.findAll()).willReturn(List.of(p1, p2));

        List<ProductResponse> list = productService.getAllProducts();

        assertThat(list).hasSize(2);
        verify(productRepository).findAll();
    }

    @Test
    void deleteProduct_shouldDelete_whenExists() {
        given(productRepository.existsById(1L)).willReturn(true);

        productService.deleteProduct(1L);

        verify(productRepository).existsById(1L);
        verify(productRepository).deleteById(1L);
    }

    @Test
    void deleteProduct_shouldThrow_whenNotExists() {
        given(productRepository.existsById(1L)).willReturn(false);

        assertThrows(IllegalArgumentException.class,
                () -> productService.deleteProduct(1L));

        verify(productRepository).existsById(1L);
        verify(productRepository, never()).deleteById(anyLong());
    }
}
