package com.electronicsstore.common;

import java.io.Serializable;
import java.math.BigDecimal;

public class CartItemDTO implements Serializable {
    private static final long serialVersionUID = 1L;
    
    private Long id;
    private Long productId;
    private String productName;
    private BigDecimal productPrice;
    private String productImageUrl;
    private Integer quantity;
    private BigDecimal subtotal;
    
    public CartItemDTO() {}
    
    public Long getId() { 
        return id; 
    }

    public void setId(Long id) { 
        this.id = id; 
    }
    
    public Long getProductId() { 
        return productId; 
    }

    public void setProductId(Long productId) { 
        this.productId = productId; 
    }
    
    public String getProductName() { 
        return productName; 
    }

    public void setProductName(String productName) { 
        this.productName = productName; 
    }
    
    public BigDecimal getProductPrice() { 
        return productPrice; 
    }

    public void setProductPrice(BigDecimal productPrice) { 
        this.productPrice = productPrice; 
    }
    
    public String getProductImageUrl() { 
        return productImageUrl; 
    }

    public void setProductImageUrl(String productImageUrl) { 
        this.productImageUrl = productImageUrl; 
    }
    
    public Integer getQuantity() { 
        return quantity; 
    }

    public void setQuantity(Integer quantity) { 
        this.quantity = quantity; 
    }
    
    public BigDecimal getSubtotal() { 
        return subtotal; 
    }

    public void setSubtotal(BigDecimal subtotal) { 
        this.subtotal = subtotal; 
    }
}
