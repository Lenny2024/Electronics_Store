package com.electronicsstore.common;

import java.util.List;

public class OrderMessages {
    public static class PlaceOrderRequest extends Message {
        private static final long serialVersionUID = 1L;
        
        private String shippingAddress;
        private String guestId;
        
        public PlaceOrderRequest(String sessionId, String guestId, String shippingAddress) {
            super(MessageType.PLACE_ORDER_REQUEST);
            setSessionId(sessionId);
            this.guestId = guestId;
            this.shippingAddress = shippingAddress;
        }
        
        public String getShippingAddress() { 
            return shippingAddress; 
        }

        public String getGuestId() { 
            return guestId; 
        }
    }
    
    public static class PlaceOrderResponse extends Message {
        private static final long serialVersionUID = 1L;
        
        private boolean success;
        private OrderDTO order;
        private String message;
        
        public PlaceOrderResponse(OrderDTO order, String message) {
            super(MessageType.PLACE_ORDER_RESPONSE);
            this.success = true;
            this.order = order;
            this.message = message;
        }
        
        public PlaceOrderResponse(String errorMessage) {
            super(MessageType.PLACE_ORDER_RESPONSE);
            this.success = false;
            this.message = errorMessage;
        }
        
        public boolean isSuccess() { 
            return success; 
        }

        public OrderDTO getOrder() { 
            return order; 
        }

        public String getMessage() { 
            return message; 
        }
    }
    
    public static class GetMyOrdersRequest extends Message {
        private static final long serialVersionUID = 1L;
        
        public GetMyOrdersRequest(String sessionId) {
            super(MessageType.GET_MY_ORDERS_REQUEST);
            setSessionId(sessionId);
        }
    }
    
    public static class GetMyOrdersResponse extends Message {
        private static final long serialVersionUID = 1L;
        
        private boolean success;
        private List<OrderDTO> orders;
        private String errorMessage;
        
        public GetMyOrdersResponse(List<OrderDTO> orders) {
            super(MessageType.GET_MY_ORDERS_RESPONSE);
            this.success = true;
            this.orders = orders;
        }
        
        public GetMyOrdersResponse(String errorMessage) {
            super(MessageType.GET_MY_ORDERS_RESPONSE);
            this.success = false;
            this.errorMessage = errorMessage;
        }
        
        public boolean isSuccess() { 
            return success; 
        }

        public List<OrderDTO> getOrders() { 
            return orders; 
        }

        public String getErrorMessage() { 
            return errorMessage; 
        }
    }
    
    public static class CancelOrderRequest extends Message {
        private static final long serialVersionUID = 1L;
        
        private Long orderId;
        
        public CancelOrderRequest(String sessionId, Long orderId) {
            super(MessageType.CANCEL_ORDER_REQUEST);
            setSessionId(sessionId);
            this.orderId = orderId;
        }
        
        public Long getOrderId() { 
            return orderId; 
        }
    }
    
    public static class CancelOrderResponse extends Message {
        private static final long serialVersionUID = 1L;
        
        private boolean success;
        private String message;
        
        public CancelOrderResponse(boolean success, String message) {
            super(MessageType.CANCEL_ORDER_RESPONSE);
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
    
    public static class GetSellerOrdersRequest extends Message {
        private static final long serialVersionUID = 1L;
        
        public GetSellerOrdersRequest(String sessionId) {
            super(MessageType.GET_SELLER_ORDERS_REQUEST);
            setSessionId(sessionId);
        }
    }
    
    public static class GetSellerOrdersResponse extends Message {
        private static final long serialVersionUID = 1L;
        
        private boolean success;
        private List<OrderDTO> orders;
        private String errorMessage;
        
        public GetSellerOrdersResponse(List<OrderDTO> orders) {
            super(MessageType.GET_SELLER_ORDERS_RESPONSE);
            this.success = true;
            this.orders = orders;
        }
        
        public GetSellerOrdersResponse(String errorMessage) {
            super(MessageType.GET_SELLER_ORDERS_RESPONSE);
            this.success = false;
            this.errorMessage = errorMessage;
        }
        
        public boolean isSuccess() { 
            return success; 
        }

        public List<OrderDTO> getOrders() { 
            return orders; 
        }

        public String getErrorMessage() { 
            return errorMessage; 
        }
    }
    
    public static class GetAllOrdersRequest extends Message {
        private static final long serialVersionUID = 1L;
        
        public GetAllOrdersRequest(String sessionId) {
            super(MessageType.GET_ALL_ORDERS_REQUEST);
            setSessionId(sessionId);
        }
    }
    
    public static class GetAllOrdersResponse extends Message {
        private static final long serialVersionUID = 1L;
        
        private boolean success;
        private List<OrderDTO> orders;
        private String errorMessage;
        
        public GetAllOrdersResponse(List<OrderDTO> orders) {
            super(MessageType.GET_ALL_ORDERS_RESPONSE);
            this.success = true;
            this.orders = orders;
        }
        
        public GetAllOrdersResponse(String errorMessage) {
            super(MessageType.GET_ALL_ORDERS_RESPONSE);
            this.success = false;
            this.errorMessage = errorMessage;
        }
        
        public boolean isSuccess() { 
            return success; 
        }

        public List<OrderDTO> getOrders() { 
            return orders; 
        }

        public String getErrorMessage() {
            return errorMessage; 
        }
    }
    
    public static class UpdateOrderStatusRequest extends Message {
        private static final long serialVersionUID = 1L;
        
        private Long orderId;
        private String newStatus;
        
        public UpdateOrderStatusRequest(String sessionId, Long orderId, String newStatus) {
            super(MessageType.UPDATE_ORDER_STATUS_REQUEST);
            setSessionId(sessionId);
            this.orderId = orderId;
            this.newStatus = newStatus;
        }
        
        public Long getOrderId() { 
            return orderId; 
        }

        public String getNewStatus() { 
            return newStatus; 
        }
    }
    
    public static class UpdateOrderStatusResponse extends Message {
        private static final long serialVersionUID = 1L;
        
        private boolean success;
        private String message;
        private OrderDTO order;
        
        public UpdateOrderStatusResponse(boolean success, String message, OrderDTO order) {
            super(MessageType.UPDATE_ORDER_STATUS_RESPONSE);
            this.success = success;
            this.message = message;
            this.order = order;
        }
        
        public UpdateOrderStatusResponse(String errorMessage) {
            super(MessageType.UPDATE_ORDER_STATUS_RESPONSE);
            this.success = false;
            this.message = errorMessage;
        }
        
        public boolean isSuccess() { 
            return success; 
        }

        public String getMessage() { 
            return message; 
        }

        public OrderDTO getOrder() { 
            return order; 
        }
    }
}
