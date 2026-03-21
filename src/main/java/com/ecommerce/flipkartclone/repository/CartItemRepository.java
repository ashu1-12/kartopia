package com.ecommerce.flipkartclone.repository;

import com.ecommerce.flipkartclone.entity.CartItem;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CartItemRepository extends JpaRepository<CartItem, Long>{
}
