package com.ecommerce.flipkartclone.serviceImpl;

import com.ecommerce.flipkartclone.dto.ProductRequest;
import com.ecommerce.flipkartclone.dto.ProductResponse;
import com.ecommerce.flipkartclone.entity.Product;
import com.ecommerce.flipkartclone.mapper.ProductMapper;
import com.ecommerce.flipkartclone.repository.ProductRepository;
import com.ecommerce.flipkartclone.service.ProductService;
import jakarta.transaction.Transactional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Stream;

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
    public Page<ProductResponse> getAllProducts(int page, int size, String sortBy) {
        Pageable pageable = PageRequest.of(page, size, Sort.by(sortBy).ascending());
        return productRepository.findAll(pageable)
                .map(ProductMapper::toResponse);
    }

    @Override
    public List<ProductResponse> searchProducts(String nameOrBrand) {
        if (nameOrBrand == null || nameOrBrand.isBlank()) {
            return productRepository.findAll()          // no pagination for search
                    .stream()
                    .map(ProductMapper::toResponse)
                    .toList();
        }

        String term = nameOrBrand.trim();

        List<Product> byName  = productRepository.findByNameContainingIgnoreCase(term);
        List<Product> byBrand = productRepository.findByBrandContainingIgnoreCase(term);

        return Stream.concat(byName.stream(), byBrand.stream())
                .distinct()
                .map(ProductMapper::toResponse)
                .toList();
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

