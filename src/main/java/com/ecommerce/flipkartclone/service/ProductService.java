package com.ecommerce.flipkartclone.service;

import com.ecommerce.flipkartclone.dto.ProductRequest;
import com.ecommerce.flipkartclone.dto.ProductResponse;

import java.util.List;

public interface ProductService {

    ProductResponse createProduct(ProductRequest request);

    ProductResponse getProductById(Long id);

    List<ProductResponse> getAllProducts();

    List<ProductResponse> searchProducts(String nameOrBrand);

    ProductResponse updateProduct(Long id, ProductRequest request);

    void deleteProduct(Long id);
}
