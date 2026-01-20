package com.electronicsstore.common;

import java.util.List;

public class CartMessages {
    
    public static class GetCartRequest extends Message {
        private static final long serialVersionUID = 1L;
        
        private String guestId; 
        
        public GetCartRequest(String sessionId, String guestId) {
            super(MessageType.GET_CART_REQUEST);
            setSessionId(sessionId);
            this.guestId = guestId;
        }
        
        public String getGuestId() { 
            return guestId; 
        }
    }
    
    public static class GetCartResponse extends Message {
        private static final long serialVersionUID = 1L;
        
        private List<CartItemDTO> items;
        
        public GetCartResponse(List<CartItemDTO> items) {
            super(MessageType.GET_CART_RESPONSE);
            this.items = items;
        }
        
        public List<CartItemDTO> getItems() { 
            return items; 
        }
    }
    
    public static class AddToCartRequest extends Message {
        private static final long serialVersionUID = 1L;
        
        private Long productId;
        private Integer quantity;
        private String guestId;
        
        public AddToCartRequest(String sessionId, String guestId, Long productId, Integer quantity) {
            super(MessageType.ADD_TO_CART_REQUEST);
            setSessionId(sessionId);
            this.guestId = guestId;
            this.productId = productId;
            this.quantity = quantity;
        }
        
        public Long getProductId() { 
            return productId;
        }

        public Integer getQuantity() { 
            return quantity; 
        }

        public String getGuestId() { 
            return guestId; 
        }
    }
    
    public static class AddToCartResponse extends Message {
        private static final long serialVersionUID = 1L;
        
        private boolean success;
        private CartItemDTO cartItem;
        private String message;
        
        public AddToCartResponse(CartItemDTO cartItem, String message) {
            super(MessageType.ADD_TO_CART_RESPONSE);
            this.success = true;
            this.cartItem = cartItem;
            this.message = message;
        }
        
        public AddToCartResponse(String errorMessage) {
            super(MessageType.ADD_TO_CART_RESPONSE);
            this.success = false;
            this.message = errorMessage;
        }
        
        public boolean isSuccess() { 
            return success; 
        }

        public CartItemDTO getCartItem() { 
            return cartItem; 
        }

        public String getMessage() { 
            return message; 
        }
    }
    
    public static class UpdateCartItemRequest extends Message {
        private static final long serialVersionUID = 1L;
        
        private Long cartItemId;
        private Integer quantity;
        private String guestId;
        
        public UpdateCartItemRequest(String sessionId, String guestId, Long cartItemId, Integer quantity) {
            super(MessageType.UPDATE_CART_ITEM_REQUEST);
            setSessionId(sessionId);
            this.guestId = guestId;
            this.cartItemId = cartItemId;
            this.quantity = quantity;
        }
        
        public Long getCartItemId() { 
            return cartItemId; 
        }

        public Integer getQuantity() { 
            return quantity; 
        }

        public String getGuestId() { 
            return guestId; 
        }
    }
    
    public static class UpdateCartItemResponse extends Message {
        private static final long serialVersionUID = 1L;
        
        private boolean success;
        private CartItemDTO cartItem;
        private String message;
        
        public UpdateCartItemResponse(CartItemDTO cartItem) {
            super(MessageType.UPDATE_CART_ITEM_RESPONSE);
            this.success = true;
            this.cartItem = cartItem;
            this.message = "Cart updated successfully";
        }
        
        public UpdateCartItemResponse(String errorMessage) {
            super(MessageType.UPDATE_CART_ITEM_RESPONSE);
            this.success = false;
            this.message = errorMessage;
        }
        
        public boolean isSuccess() { 
            return success; 
        }

        public CartItemDTO getCartItem() { 
            return cartItem; 
        }

        public String getMessage() { 
            return message; 
        }
    }
    
    public static class RemoveFromCartRequest extends Message {
        private static final long serialVersionUID = 1L;
        
        private Long cartItemId;
        private String guestId;
        
        public RemoveFromCartRequest(String sessionId, String guestId, Long cartItemId) {
            super(MessageType.REMOVE_FROM_CART_REQUEST);
            setSessionId(sessionId);
            this.guestId = guestId;
            this.cartItemId = cartItemId;
        }
        
        public Long getCartItemId() { 
            return cartItemId; 
        }

        public String getGuestId() { 
            return guestId; 
        }
    }
    
    public static class RemoveFromCartResponse extends Message {
        private static final long serialVersionUID = 1L;
        
        private boolean success;
        private String message;
        
        public RemoveFromCartResponse(boolean success, String message) {
            super(MessageType.REMOVE_FROM_CART_RESPONSE);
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
}
