package com.ecommerce.flipkartclone.service;

import com.ecommerce.flipkartclone.dto.CartItemRequest;
import com.ecommerce.flipkartclone.dto.CartResponse;

public interface CartService {

    CartResponse getCartForUser(Long userId);

    CartResponse addItemToCart(Long userId, CartItemRequest request);

    CartResponse updateCartItem(Long userId, Long cartItemId, CartItemRequest request);

    CartResponse removeItemFromCart(Long userId, Long cartItemId);

    CartResponse clearCart(Long userId);
}
