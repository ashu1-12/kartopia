package com.ecommerce.flipkartclone.serviceImpl;

import com.ecommerce.flipkartclone.dto.OrderResponse;
import com.ecommerce.flipkartclone.entity.*;
import com.ecommerce.flipkartclone.repository.CartRepository;
import com.ecommerce.flipkartclone.repository.OrderRepository;
import com.ecommerce.flipkartclone.repository.ProductRepository;
import com.ecommerce.flipkartclone.repository.UserRepository;
import com.fasterxml.jackson.core.JsonProcessingException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.*;

public class OrderServiceImplTest {

    private UserRepository userRepository;
    private CartRepository cartRepository;
    private ProductRepository productRepository;
    private OrderRepository orderRepository;
    private OrderServiceImpl orderService;

    @BeforeEach
    void setUp() {
        userRepository = mock(UserRepository.class);
        cartRepository = mock(CartRepository.class);
        productRepository = mock(ProductRepository.class);
        orderRepository = mock(OrderRepository.class);
        orderService = new OrderServiceImpl(userRepository, cartRepository, productRepository, orderRepository);
    }

    private User buildUser() {
        User u = new User();
        u.setId(1L);
        u.setName("Ashish");
        u.setEmail("ashish@example.com");
        u.setMobile("9876543210");
        return u;
    }

    private Product buildProduct() {
        Product p = new Product();
        p.setId(10L);
        p.setName("iPhone 15");
        p.setBrand("Apple");
        p.setPrice(BigDecimal.valueOf(1000)); // simple
        p.setStockQuantity(10);
        return p;
    }

    @Test
    void placeOrderFromCart_shouldCreateOrder_andClearCart() throws JsonProcessingException {
        User user = buildUser();
        Product product = buildProduct();

        Cart cart = new Cart();
        cart.setId(100L);
        cart.setUser(user);
        CartItem cartItem = new CartItem();
        cartItem.setId(200L);
        cartItem.setCart(cart);
        cartItem.setProduct(product);
        cartItem.setQuantity(2);
        cart.getItems().add(cartItem);

        given(userRepository.findById(1L)).willReturn(Optional.of(user));
        given(cartRepository.findByUser(user)).willReturn(Optional.of(cart));
        // productRepository.save(product) after stock reduction
        given(productRepository.save(product)).willReturn(product);

        Order savedOrder = new Order();
        savedOrder.setId(300L);
        savedOrder.setUser(user);
        savedOrder.setTotalAmount(BigDecimal.valueOf(2000));
        savedOrder.setStatus("CREATED");
        OrderItem orderItem = new OrderItem();
        orderItem.setId(400L);
        orderItem.setOrder(savedOrder);
        orderItem.setProduct(product);
        orderItem.setQuantity(2);
        orderItem.setPriceAtPurchase(BigDecimal.valueOf(1000));
        orderItem.setLineTotal(BigDecimal.valueOf(2000));
        savedOrder.getItems().add(orderItem);

        given(orderRepository.save(any(Order.class))).willReturn(savedOrder);

        OrderResponse resp = orderService.placeOrderFromCart(1L);

        assertThat(resp.getId()).isEqualTo(300L);
        assertThat(resp.getItems()).hasSize(1);
        assertThat(resp.getTotalAmount()).isEqualTo(BigDecimal.valueOf(2000));

        verify(productRepository).save(product);
        verify(orderRepository).save(any(Order.class));
        verify(cartRepository).save(cart);
    }

    @Test
    void placeOrderFromCart_shouldThrow_whenCartEmpty() {
        User user = buildUser();
        Cart cart = new Cart();
        cart.setId(100L);
        cart.setUser(user);

        given(userRepository.findById(1L)).willReturn(Optional.of(user));
        given(cartRepository.findByUser(user)).willReturn(Optional.of(cart));

        assertThrows(IllegalArgumentException.class,
                () -> orderService.placeOrderFromCart(1L));

        verify(orderRepository, never()).save(any(Order.class));
    }
}
