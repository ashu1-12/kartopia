package com.ecommerce.flipkartclone.serviceImpl;

import com.ecommerce.flipkartclone.dto.CartItemRequest;
import com.ecommerce.flipkartclone.dto.CartItemResponse;
import com.ecommerce.flipkartclone.dto.CartResponse;
import com.ecommerce.flipkartclone.entity.Cart;
import com.ecommerce.flipkartclone.entity.CartItem;
import com.ecommerce.flipkartclone.entity.Product;
import com.ecommerce.flipkartclone.entity.User;
import com.ecommerce.flipkartclone.repository.CartItemRepository;
import com.ecommerce.flipkartclone.repository.CartRepository;
import com.ecommerce.flipkartclone.repository.ProductRepository;
import com.ecommerce.flipkartclone.repository.UserRepository;
import com.ecommerce.flipkartclone.service.CartService;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;

@Service
public class CartServiceImpl implements CartService {

    private final UserRepository userRepository;
    private final ProductRepository productRepository;
    private final CartRepository cartRepository;
    private final CartItemRepository cartItemRepository;

    public CartServiceImpl(UserRepository userRepository,
                           ProductRepository productRepository,
                           CartRepository cartRepository,
                           CartItemRepository cartItemRepository) {
        this.userRepository = userRepository;
        this.productRepository = productRepository;
        this.cartRepository = cartRepository;
        this.cartItemRepository = cartItemRepository;
    }

    @Override
    public CartResponse getCartForUser(Long userId) {
        User user = getUser(userId);
        Cart cart = cartRepository.findByUser(user)
                .orElseGet(() -> createEmptyCart(user));
        return mapToResponse(cart);
    }

    @Override
    @Transactional
    public CartResponse addItemToCart(Long userId, CartItemRequest request) {
        User user = getUser(userId);
        Product product = getProduct(request.getProductId());

        Cart cart = cartRepository.findByUser(user)
                .orElseGet(() -> createEmptyCart(user));

        // check if item already exists
        CartItem existing = cart.getItems().stream()
                .filter(ci -> ci.getProduct().getId().equals(product.getId()))
                .findFirst()
                .orElse(null);

        if (existing != null) {
            existing.setQuantity(existing.getQuantity() + request.getQuantity());
        } else {
            CartItem item = new CartItem();
            item.setCart(cart);
            item.setProduct(product);
            item.setQuantity(request.getQuantity());
            cart.getItems().add(item);
        }

        Cart savedCart = cartRepository.save(cart);
        return mapToResponse(savedCart);
    }

    @Override
    @Transactional
    public CartResponse updateCartItem(Long userId, Long cartItemId, CartItemRequest request) {
        User user = getUser(userId);
        Cart cart = cartRepository.findByUser(user)
                .orElseThrow(() -> new IllegalArgumentException("Cart not found for user " + userId));

        CartItem item = cart.getItems().stream()
                .filter(ci -> ci.getId().equals(cartItemId))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Cart item not found: " + cartItemId));

        item.setQuantity(request.getQuantity());

        Cart savedCart = cartRepository.save(cart);
        return mapToResponse(savedCart);
    }

    @Override
    @Transactional
    public CartResponse removeItemFromCart(Long userId, Long cartItemId) {
        User user = getUser(userId);
        Cart cart = cartRepository.findByUser(user)
                .orElseThrow(() -> new IllegalArgumentException("Cart not found for user " + userId));

        cart.getItems().removeIf(ci -> ci.getId().equals(cartItemId));

        Cart savedCart = cartRepository.save(cart);
        return mapToResponse(savedCart);
    }

    @Override
    @Transactional
    public CartResponse clearCart(Long userId) {
        User user = getUser(userId);
        Cart cart = cartRepository.findByUser(user)
                .orElseThrow(() -> new IllegalArgumentException("Cart not found for user " + userId));

        cart.getItems().clear();
        Cart savedCart = cartRepository.save(cart);
        return mapToResponse(savedCart);
    }

    private User getUser(Long userId) {
        return userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("User not found " + userId));
    }

    private Product getProduct(Long productId) {
        return productRepository.findById(productId)
                .orElseThrow(() -> new IllegalArgumentException("Product not found " + productId));
    }

    private Cart createEmptyCart(User user) {
        Cart cart = new Cart();
        cart.setUser(user);
        return cartRepository.save(cart);
    }

    private CartResponse mapToResponse(Cart cart) {
        CartResponse response = new CartResponse();
        response.setCartId(cart.getId());
        response.setUserId(cart.getUser().getId());

        BigDecimal total = BigDecimal.ZERO;

        List<CartItemResponse> itemResponses = cart.getItems().stream().map(ci -> {
            CartItemResponse cir = new CartItemResponse();
            cir.setId(ci.getId());
            cir.setProductId(ci.getProduct().getId());
            cir.setProductName(ci.getProduct().getName());
            cir.setPrice(ci.getProduct().getPrice());
            cir.setQuantity(ci.getQuantity());
            BigDecimal lineTotal = ci.getProduct().getPrice()
                    .multiply(BigDecimal.valueOf(ci.getQuantity()));
            cir.setLineTotal(lineTotal);
            return cir;
        }).toList();

        for (CartItemResponse cir : itemResponses) {
            total = total.add(cir.getLineTotal());
        }

        response.setItems(itemResponses);
        response.setTotalAmount(total);
        return response;
    }
}
