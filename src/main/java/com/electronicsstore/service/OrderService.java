package com.electronicsstore.service;

import com.electronicsstore.model.*;
import com.electronicsstore.repository.CartItemRepository;
import com.electronicsstore.repository.OrderRepository;
import com.electronicsstore.repository.ProductRepository;
import com.electronicsstore.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class OrderService {
    @Autowired
    private OrderRepository orderRepository;
    
    @Autowired
    private CartItemRepository cartItemRepository;
    
    @Autowired
    private ProductRepository productRepository;
    
    @Autowired
    private UserRepository userRepository;

    @Transactional
    public Order placeOrder(Long userId, String sessionId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));
        
        List<CartItem> cartItems = cartItemRepository.findByUserId(userId);
        if (cartItems.isEmpty() && sessionId != null) {
            cartItems = cartItemRepository.findBySessionId(sessionId);
        }
        
        if (cartItems.isEmpty()) {
            throw new RuntimeException("Cart is empty");
        }

        Order order = new Order();
        order.setUser(user);
        order.setOrderDate(LocalDateTime.now());
        order.setStatus(Order.OrderStatus.PENDING);
        
        BigDecimal totalAmount = BigDecimal.ZERO;
        List<OrderItem> orderItemsList = new java.util.ArrayList<>();
        
        System.out.println("Placing order with " + cartItems.size() + " cart items");
        
        // Create order items and calculate total in one loop
        for (CartItem cartItem : cartItems) {
            Product product = cartItem.getProduct();
            if (product.getStockQuantity() < cartItem.getQuantity()) {
                throw new RuntimeException("Insufficient stock for product: " + product.getName());
            }
            
            // Create order item
            OrderItem orderItem = new OrderItem();
            orderItem.setOrder(order);
            orderItem.setProduct(product);
            orderItem.setQuantity(cartItem.getQuantity());
            orderItem.setPrice(product.getPrice());
            orderItemsList.add(orderItem);
            
            // Calculate total
            totalAmount = totalAmount.add(product.getPrice().multiply(BigDecimal.valueOf(cartItem.getQuantity())));
            
            // Update stock
            product.setStockQuantity(product.getStockQuantity() - cartItem.getQuantity());
            productRepository.save(product);
        }
        
        order.setTotalAmount(totalAmount);
        order.setOrderItems(orderItemsList);
        
        // Save order - cascade should save orderItems automatically
        order = orderRepository.save(order);
        
        System.out.println("Order saved with ID: " + order.getId());
        
        // Force flush to ensure orderItems are persisted
        orderRepository.flush();
        
        // Verify orderItems were saved
        if (order.getOrderItems() != null) {
            System.out.println("OrderItems count: " + order.getOrderItems().size());
            order.getOrderItems().forEach(item -> {
                System.out.println("  - OrderItem ID=" + item.getId() + ", Product ID=" + item.getProduct().getId() + ", Quantity=" + item.getQuantity());
            });
        } else {
            System.out.println("WARNING: OrderItems list is null after save!");
        }
        
        // Clear cart
        if (userId != null) {
            cartItemRepository.deleteByUserId(userId);
        } else if (sessionId != null) {
            cartItemRepository.deleteBySessionId(sessionId);
        }
        
        return order;
    }

    public List<Order> getUserOrders(Long userId) {
        return orderRepository.findByUserIdWithItems(userId);
    }

    public Order cancelOrder(Long orderId, Long userId) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new RuntimeException("Order not found"));
        
        if (!order.getUser().getId().equals(userId)) {
            throw new RuntimeException("You can only cancel your own orders");
        }
        
        if (order.getStatus() != Order.OrderStatus.PENDING) {
            throw new RuntimeException("Only pending orders can be cancelled");
        }
        
        // Restore stock
        for (OrderItem item : order.getOrderItems()) {
            Product product = item.getProduct();
            product.setStockQuantity(product.getStockQuantity() + item.getQuantity());
            productRepository.save(product);
        }
        
        order.setStatus(Order.OrderStatus.CANCELLED);
        return orderRepository.save(order);
    }

    public List<Order> getSellerOrders(Long sellerId) {
        return orderRepository.findBySellerIdWithItems(sellerId);
    }

    public List<Order> getAllOrders() {
        return orderRepository.findAllWithItems();
    }

    public Order updateOrderStatus(Long orderId, Order.OrderStatus newStatus) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new RuntimeException("Order not found"));
        
        order.setStatus(newStatus);
        return orderRepository.save(order);
    }
}
