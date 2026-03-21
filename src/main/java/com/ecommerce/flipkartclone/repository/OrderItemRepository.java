package com.ecommerce.flipkartclone.repository;

import com.ecommerce.flipkartclone.entity.OrderItem;
import org.springframework.data.jpa.repository.JpaRepository;

public interface OrderItemRepository extends JpaRepository<OrderItem, Long> { }

