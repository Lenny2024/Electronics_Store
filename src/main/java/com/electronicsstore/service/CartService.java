package com.electronicsstore.service;

import com.electronicsstore.model.CartItem;
import com.electronicsstore.model.Product;
import com.electronicsstore.model.User;
import com.electronicsstore.repository.CartItemRepository;
import com.electronicsstore.repository.ProductRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class CartService {
    @Autowired
    private CartItemRepository cartItemRepository;
    
    @Autowired
    private ProductRepository productRepository;

    public List<CartItem> getCartItems(String sessionId, Long userId) {
        if (userId != null) {
            return cartItemRepository.findByUserId(userId);
        }
        return cartItemRepository.findBySessionId(sessionId);
    }

    public CartItem addToCart(String sessionId, Long userId, Long productId, Integer quantity) {
        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new RuntimeException("Product not found"));
        
        // Check existing quantity in cart
        Integer existingQuantity = 0;
        if (userId != null) {
            Optional<CartItem> existing = cartItemRepository.findByUserIdAndProductId(userId, productId);
            if (existing.isPresent()) {
                existingQuantity = existing.get().getQuantity();
            }
        } else {
            Optional<CartItem> existing = cartItemRepository.findBySessionIdAndProductId(sessionId, productId);
            if (existing.isPresent()) {
                existingQuantity = existing.get().getQuantity();
            }
        }
        
        // Check if total quantity (existing + new) exceeds stock
        Integer totalQuantity = existingQuantity + quantity;
        if (product.getStockQuantity() < totalQuantity) {
            throw new RuntimeException("Insufficient stock. Available: " + product.getStockQuantity() + ", Requested: " + totalQuantity);
        }

        CartItem cartItem;
        if (userId != null) {
            Optional<CartItem> existing = cartItemRepository.findByUserIdAndProductId(userId, productId);
            cartItem = existing.orElse(new CartItem());
            User user = new User();
            user.setId(userId);
            cartItem.setUser(user);
        } else {
            Optional<CartItem> existing = cartItemRepository.findBySessionIdAndProductId(sessionId, productId);
            cartItem = existing.orElse(new CartItem());
            cartItem.setSessionId(sessionId);
        }
        
        cartItem.setProduct(product);
        cartItem.setQuantity(totalQuantity);
        cartItem.setCreatedAt(java.time.LocalDateTime.now());
        
        return cartItemRepository.save(cartItem);
    }

    public void updateCartItemQuantity(Long cartItemId, Integer quantity) {
        CartItem cartItem = cartItemRepository.findById(cartItemId)
                .orElseThrow(() -> new RuntimeException("Cart item not found"));
        
        if (quantity <= 0) {
            cartItemRepository.delete(cartItem);
        } else {
            if (cartItem.getProduct().getStockQuantity() < quantity) {
                throw new RuntimeException("Insufficient stock");
            }
            cartItem.setQuantity(quantity);
            cartItemRepository.save(cartItem);
        }
    }

    public void removeFromCart(Long cartItemId) {
        cartItemRepository.deleteById(cartItemId);
    }

    public void clearCart(String sessionId, Long userId) {
        if (userId != null) {
            cartItemRepository.deleteByUserId(userId);
        } else {
            cartItemRepository.deleteBySessionId(sessionId);
        }
    }
}
