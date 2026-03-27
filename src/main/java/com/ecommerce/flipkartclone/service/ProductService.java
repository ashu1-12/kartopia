package com.ecommerce.flipkartclone.service;

import com.ecommerce.flipkartclone.dto.ProductRequest;
import com.ecommerce.flipkartclone.dto.ProductResponse;
import org.springframework.data.domain.Page;

import java.util.List;

public interface ProductService {

    ProductResponse createProduct(ProductRequest request);

    ProductResponse getProductById(Long id);

    Page<ProductResponse> getAllProducts(int page, int size, String sortBy);

    List<ProductResponse> searchProducts(String nameOrBrand);

    ProductResponse updateProduct(Long id, ProductRequest request);

    void deleteProduct(Long id);
}
