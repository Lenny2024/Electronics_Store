package com.electronicsstore.common;

import java.math.BigDecimal;
import java.util.List;

public class ProductMessages {
    public static class GetAllProductsRequest extends Message {
        private static final long serialVersionUID = 1L;
        
        private String sort;
        private Long categoryId;
        
        public GetAllProductsRequest() {
            super(MessageType.GET_ALL_PRODUCTS_REQUEST);
        }
        
        public GetAllProductsRequest(String sort, Long categoryId) {
            super(MessageType.GET_ALL_PRODUCTS_REQUEST);
            this.sort = sort;
            this.categoryId = categoryId;
        }
        
        public String getSort() { 
            return sort; 
        }

        public void setSort(String sort) { 
            this.sort = sort; 
        }
        
        public Long getCategoryId() { 
            return categoryId; 
        }

        public void setCategoryId(Long categoryId) { 
            this.categoryId = categoryId; 
        }
    }
    
    public static class GetAllProductsResponse extends Message {
        private static final long serialVersionUID = 1L;
        
        private List<ProductDTO> products;
        
        public GetAllProductsResponse(List<ProductDTO> products) {
            super(MessageType.GET_ALL_PRODUCTS_RESPONSE);
            this.products = products;
        }
        
        public List<ProductDTO> getProducts() { 
            return products; 
        }
    }
    
    public static class GetProductRequest extends Message {
        private static final long serialVersionUID = 1L;
        
        private Long productId;
        
        public GetProductRequest(Long productId) {
            super(MessageType.GET_PRODUCT_REQUEST);
            this.productId = productId;
        }
        
        public Long getProductId() { 
            return productId; 
        }
    }
    
    public static class GetProductResponse extends Message {
        private static final long serialVersionUID = 1L;
        
        private ProductDTO product;
        private boolean found;
        
        public GetProductResponse(ProductDTO product) {
            super(MessageType.GET_PRODUCT_RESPONSE);
            this.product = product;
            this.found = product != null;
        }
        
        public ProductDTO getProduct() { 
            return product; 
        }

        public boolean isFound() { 
            return found; 
        }
    }
    
    public static class AddProductRequest extends Message {
        private static final long serialVersionUID = 1L;
        
        private String name;
        private String description;
        private BigDecimal price;
        private Integer stockQuantity;
        private Long categoryId;
        private String imageUrl;
        
        public AddProductRequest(String sessionId, String name, String description, BigDecimal price, Integer stockQuantity, Long categoryId, String imageUrl) {
            super(MessageType.ADD_PRODUCT_REQUEST);
            setSessionId(sessionId);
            this.name = name;
            this.description = description;
            this.price = price;
            this.stockQuantity = stockQuantity;
            this.categoryId = categoryId;
            this.imageUrl = imageUrl;
        }
        
        public String getName() { 
            return name; 
        }

        public String getDescription() { 
            return description; 
        }

        public BigDecimal getPrice() { 
            return price; 
        }

        public Integer getStockQuantity() { 
            return stockQuantity; 
        }

        public Long getCategoryId() { 
            return categoryId; 
        }

        public String getImageUrl() { 
            return imageUrl; 
        }
    }
    
    public static class AddProductResponse extends Message {
        private static final long serialVersionUID = 1L;
        
        private boolean success;
        private ProductDTO product;
        private String errorMessage;
        
        public AddProductResponse(ProductDTO product) {
            super(MessageType.ADD_PRODUCT_RESPONSE);
            this.success = true;
            this.product = product;
        }
        
        public AddProductResponse(String errorMessage) {
            super(MessageType.ADD_PRODUCT_RESPONSE);
            this.success = false;
            this.errorMessage = errorMessage;
        }
        
        public boolean isSuccess() { 
            return success; 
        }

        public ProductDTO getProduct() { 
            return product; 
        }

        public String getErrorMessage() { 
            return errorMessage; 
        }
    }
    
    public static class RemoveProductRequest extends Message {
        private static final long serialVersionUID = 1L;
        
        private Long productId;
        
        public RemoveProductRequest(String sessionId, Long productId) {
            super(MessageType.REMOVE_PRODUCT_REQUEST);
            setSessionId(sessionId);
            this.productId = productId;
        }
        
        public Long getProductId() { 
            return productId; 
        }
    }
    
    public static class RemoveProductResponse extends Message {
        private static final long serialVersionUID = 1L;
        
        private boolean success;
        private String message;
        
        public RemoveProductResponse(boolean success, String message) {
            super(MessageType.REMOVE_PRODUCT_RESPONSE);
            this.success = success;
            this.message = message;
        }
        
        public boolean isSuccess() { 
            return success; 
        }

        public String getMessage() { 
            return message; 
        }
    }
    
    public static class GetSellerProductsRequest extends Message {
        private static final long serialVersionUID = 1L;
        
        public GetSellerProductsRequest(String sessionId) {
            super(MessageType.GET_SELLER_PRODUCTS_REQUEST);
            setSessionId(sessionId);
        }
    }
    
    public static class GetSellerProductsResponse extends Message {
        private static final long serialVersionUID = 1L;
        
        private boolean success;
        private List<ProductDTO> products;
        private String errorMessage;
        
        public GetSellerProductsResponse(List<ProductDTO> products) {
            super(MessageType.GET_SELLER_PRODUCTS_RESPONSE);
            this.success = true;
            this.products = products;
        }
        
        public GetSellerProductsResponse(String errorMessage) {
            super(MessageType.GET_SELLER_PRODUCTS_RESPONSE);
            this.success = false;
            this.errorMessage = errorMessage;
        }
        
        public boolean isSuccess() { 
            return success; 
        }

        public List<ProductDTO> getProducts() { 
            return products; 
        }

        public String getErrorMessage() { 
            return errorMessage; 
        }
    }
}
