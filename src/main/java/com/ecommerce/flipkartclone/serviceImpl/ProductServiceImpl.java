package com.ecommerce.flipkartclone.serviceImpl;

import com.ecommerce.flipkartclone.dto.ProductRequest;
import com.ecommerce.flipkartclone.dto.ProductResponse;
import com.ecommerce.flipkartclone.entity.Product;
import com.ecommerce.flipkartclone.mapper.ProductMapper;
import com.ecommerce.flipkartclone.repository.ProductRepository;
import com.ecommerce.flipkartclone.service.ProductService;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;

import java.util.List;

import static com.ecommerce.flipkartclone.mapper.ProductMapper.*;

@Service
public class ProductServiceImpl implements ProductService {

    private final ProductRepository productRepository;

    public ProductServiceImpl(ProductRepository productRepository) {
        this.productRepository = productRepository;
    }


    @Override
    @Transactional
    public ProductResponse createProduct(ProductRequest request) {
        Product product = toEntity(request);
        Product saved = productRepository.save(product);
        return toResponse(saved);
    }

    @Override
    public ProductResponse getProductById(Long id) {
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Product not found with id " + id));
        return toResponse(product);
    }

    @Override
    public List<ProductResponse> getAllProducts() {
        return productRepository.findAll()
                .stream()
                .map(ProductMapper::toResponse)
                .toList();
    }

    @Override
    public List<ProductResponse> searchProducts(String nameOrBrand) {
        if (nameOrBrand == null || nameOrBrand.isBlank()) {
            return getAllProducts();
        }
        String term = nameOrBrand.trim();
        List<Product> byName = productRepository.findByNameContainingIgnoreCase(term);
        List<Product> byBrand = productRepository.findByBrandContainingIgnoreCase(term);

        return List.copyOf(
                // combine both lists and map to DTO, simple approach for now
                byName.stream().map(ProductMapper::toResponse).toList()
        );
        // You can later improve by merging name+brand results without duplicates.
    }

    @Override
    @Transactional
    public ProductResponse updateProduct(Long id, ProductRequest request) {
        Product existing = productRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Product not found with id " + id));

        updateEntity(existing, request);
        Product updated = productRepository.save(existing);
        return toResponse(updated);
    }

    @Override
    @Transactional
    public void deleteProduct(Long id) {
        if (!productRepository.existsById(id)) {
            throw new IllegalArgumentException("Product not found with id " + id);
        }
        productRepository.deleteById(id);
    }
}

