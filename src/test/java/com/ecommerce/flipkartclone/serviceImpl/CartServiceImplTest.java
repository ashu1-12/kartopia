package com.ecommerce.flipkartclone.serviceImpl;

import com.ecommerce.flipkartclone.dto.CartItemRequest;
import com.ecommerce.flipkartclone.dto.CartResponse;
import com.ecommerce.flipkartclone.entity.Cart;
import com.ecommerce.flipkartclone.entity.CartItem;
import com.ecommerce.flipkartclone.entity.Product;
import com.ecommerce.flipkartclone.entity.User;
import com.ecommerce.flipkartclone.repository.CartItemRepository;
import com.ecommerce.flipkartclone.repository.CartRepository;
import com.ecommerce.flipkartclone.repository.ProductRepository;
import com.ecommerce.flipkartclone.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;

public class CartServiceImplTest {

    private UserRepository userRepository;
    private ProductRepository productRepository;
    private CartRepository cartRepository;
    private CartItemRepository cartItemRepository;
    private CartServiceImpl cartService;

    @BeforeEach
    void setUp() {
        userRepository = mock(UserRepository.class);
        productRepository = mock(ProductRepository.class);
        cartRepository = mock(CartRepository.class);
        cartItemRepository = mock(CartItemRepository.class);
        cartService = new CartServiceImpl(userRepository, productRepository, cartRepository, cartItemRepository);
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
        p.setPrice(BigDecimal.valueOf(79999));
        p.setStockQuantity(10);
        return p;
    }

    @Test
    void addItemToCart_shouldCreateCartAndAddItem_whenCartNotExists() {
        User user = buildUser();
        Product product = buildProduct();
        given(userRepository.findById(1L)).willReturn(Optional.of(user));
        given(productRepository.findById(10L)).willReturn(Optional.of(product));
        given(cartRepository.findByUser(user)).willReturn(Optional.empty());
        // when saving new cart, just return a cart with one item
        Cart newCart = new Cart();
        newCart.setId(100L);
        newCart.setUser(user);
        CartItem item = new CartItem();
        item.setId(200L);
        item.setCart(newCart);
        item.setProduct(product);
        item.setQuantity(2);
        newCart.getItems().add(item);

        given(cartRepository.save(any(Cart.class))).willReturn(newCart);

        CartItemRequest req = new CartItemRequest();
        req.setProductId(10L);
        req.setQuantity(2);

        CartResponse resp = cartService.addItemToCart(1L, req);

        assertThat(resp.getCartId()).isEqualTo(100L);
        assertThat(resp.getItems()).hasSize(1);
        assertThat(resp.getItems().get(0).getProductId()).isEqualTo(10L);
        verify(cartRepository).save(any(Cart.class));
    }

    @Test
    void getCartForUser_shouldThrow_whenUserNotFound() {
        given(userRepository.findById(1L)).willReturn(Optional.empty());

        assertThrows(IllegalArgumentException.class,
                () -> cartService.getCartForUser(1L));

        verify(userRepository).findById(1L);
    }
}
