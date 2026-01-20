package com.electronicsstore.repository;

import com.electronicsstore.model.Order;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface OrderRepository extends JpaRepository<Order, Long> {
    
    @Query("SELECT DISTINCT o FROM Order o " +
           "LEFT JOIN FETCH o.orderItems oi " +
           "LEFT JOIN FETCH oi.product p " +
           "LEFT JOIN FETCH p.seller " +
           "LEFT JOIN FETCH o.user " +
           "WHERE o.user.id = :userId " +
           "ORDER BY o.orderDate DESC")
    List<Order> findByUserIdWithItems(Long userId);
    
    @Query("SELECT DISTINCT o FROM Order o " +
           "LEFT JOIN FETCH o.orderItems oi " +
           "LEFT JOIN FETCH oi.product p " +
           "LEFT JOIN FETCH p.seller " +
           "LEFT JOIN FETCH o.user " +
           "WHERE p.seller.id = :sellerId " +
           "ORDER BY o.orderDate DESC")
    List<Order> findBySellerIdWithItems(Long sellerId);
    
    @Query("SELECT DISTINCT o FROM Order o " +
           "LEFT JOIN FETCH o.orderItems oi " +
           "LEFT JOIN FETCH oi.product p " +
           "LEFT JOIN FETCH p.seller " +
           "LEFT JOIN FETCH o.user " +
           "ORDER BY o.orderDate DESC")
    List<Order> findAllWithItems();
}
