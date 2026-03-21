package com.ecommerce.flipkartclone.repository;

import com.ecommerce.flipkartclone.entity.Product;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ProductRepository extends JpaRepository<Product, Long> {

    List<Product> findByBrandContainingIgnoreCase(String brand);

    List<Product> findByNameContainingIgnoreCase(String name);
}