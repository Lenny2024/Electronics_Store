package com.electronicsstore.service;

import com.electronicsstore.model.Product;
import com.electronicsstore.model.User;
import com.electronicsstore.repository.CartItemRepository;
import com.electronicsstore.repository.CategoryRepository;
import com.electronicsstore.repository.OrderItemRepository;
import com.electronicsstore.repository.ProductRepository;
import com.electronicsstore.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

@Service
public class ProductService {
    @Autowired
    private ProductRepository productRepository;
    
    @Autowired
    private CategoryRepository categoryRepository;
    
    @Autowired
    private UserRepository userRepository;
    
    @Autowired
    private CartItemRepository cartItemRepository;
    
    @Autowired
    private OrderItemRepository orderItemRepository;

    public List<Product> getAllProducts() {
        return productRepository.findAll();
    }

    public List<Product> getProductsSortedByPrice(boolean ascending) {
        return ascending ? 
            productRepository.findAllOrderByPriceAsc() : 
            productRepository.findAllOrderByPriceDesc();
    }

    public Product getProductById(Long id) {
        return productRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Product not found"));
    }

    public Product addProduct(Long sellerId, String name, String description, 
                             BigDecimal price, Integer stockQuantity, Long categoryId, String imageUrl) {
        User seller = userRepository.findById(sellerId)
                .orElseThrow(() -> new RuntimeException("Seller not found"));
        
        if (seller.getUserType() != User.UserType.SELLER) {
            throw new RuntimeException("User is not a seller");
        }

        Product product = new Product();
        product.setName(name);
        product.setDescription(description);
        product.setPrice(price);
        product.setStockQuantity(stockQuantity);
        product.setCategory(categoryRepository.findById(categoryId)
                .orElseThrow(() -> new RuntimeException("Category not found")));
        product.setSeller(seller);
        product.setImageUrl(imageUrl);
        product.setCreatedAt(java.time.LocalDateTime.now());
        product.setUpdatedAt(java.time.LocalDateTime.now());
        
        return productRepository.save(product);
    }

    @Transactional
    public void removeProduct(Long productId, Long sellerId) {
        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new RuntimeException("Product not found"));
        
        if (!product.getSeller().getId().equals(sellerId)) {
            throw new RuntimeException("You can only remove your own products");
        }
        
        // Check if product is in any orders
        List<com.electronicsstore.model.OrderItem> orderItems = orderItemRepository.findByProductId(productId);
        if (!orderItems.isEmpty()) {
            throw new RuntimeException("Cannot delete product: It is part of " + orderItems.size() + 
                " order(s). Products that have been ordered cannot be deleted to maintain order history.");
        }
        
        // Delete all cart items that reference this product first
        // This prevents foreign key constraint violations
        cartItemRepository.deleteByProductId(productId);
        
        // Now safe to delete the product (no orders reference it)
        productRepository.delete(product);
    }

    public List<Product> getProductsBySeller(Long sellerId) {
        return productRepository.findBySellerId(sellerId);
    }

    public List<Product> getProductsByCategory(Long categoryId) {
        return productRepository.findByCategoryId(categoryId);
    }
}
