package com.electronicsstore.common;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.List;

public class OrderDTO implements Serializable {
    private static final long serialVersionUID = 1L;
    
    private Long id;
    private Long userId;
    private String username;
    private BigDecimal totalAmount;
    private String status; // "PENDING", "CONFIRMED", "DELIVERED", "CANCELLED"
    private String shippingAddress;
    private String createdAt;
    private List<OrderItemDTO> items;
    
    public OrderDTO() {}
    
    public Long getId() { 
        return id; 
    }

    public void setId(Long id) { 
        this.id = id; 
    }
    
    public Long getUserId() { 
        return userId; 
    }

    public void setUserId(Long userId) { 
        this.userId = userId; 
    }
    
    public String getUsername() { 
        return username; 
    }

    public void setUsername(String username) { 
        this.username = username; 
    }
    
    public BigDecimal getTotalAmount() { 
        return totalAmount; 
    }

    public void setTotalAmount(BigDecimal totalAmount) { 
        this.totalAmount = totalAmount; 
    }
    
    public String getStatus() { 
        return status; 
    }

    public void setStatus(String status) { 
        this.status = status;
    }
    
    public String getShippingAddress() { 
        return shippingAddress; 
    }

    public void setShippingAddress(String shippingAddress) { 
        this.shippingAddress = shippingAddress; 
    }
    
    public String getCreatedAt() { 
        return createdAt; 
    }

    public void setCreatedAt(String createdAt) { 
        this.createdAt = createdAt; 
    }
    
    public List<OrderItemDTO> getItems() { 
        return items; 
    }

    public void setItems(List<OrderItemDTO> items) { 
        this.items = items; 
    }
}
