package com.electronicsstore.common;

import java.io.Serializable;

public abstract class Message implements Serializable {
    private static final long serialVersionUID = 1L;
    
    public enum MessageType {
        LOGIN_REQUEST,
        LOGIN_RESPONSE,
        REGISTER_REQUEST,
        REGISTER_RESPONSE,
        LOGOUT_REQUEST,
        LOGOUT_RESPONSE,
        GET_CURRENT_USER_REQUEST,
        GET_CURRENT_USER_RESPONSE,
        
        GET_ALL_PRODUCTS_REQUEST,
        GET_ALL_PRODUCTS_RESPONSE,
        GET_PRODUCT_REQUEST,
        GET_PRODUCT_RESPONSE,
        ADD_PRODUCT_REQUEST,
        ADD_PRODUCT_RESPONSE,
        REMOVE_PRODUCT_REQUEST,
        REMOVE_PRODUCT_RESPONSE,
        GET_SELLER_PRODUCTS_REQUEST,
        GET_SELLER_PRODUCTS_RESPONSE,
        
        GET_ALL_CATEGORIES_REQUEST,
        GET_ALL_CATEGORIES_RESPONSE,
        ADD_CATEGORY_REQUEST,
        ADD_CATEGORY_RESPONSE,
        DELETE_CATEGORY_REQUEST,
        DELETE_CATEGORY_RESPONSE,
        
        GET_CART_REQUEST,
        GET_CART_RESPONSE,
        ADD_TO_CART_REQUEST,
        ADD_TO_CART_RESPONSE,
        UPDATE_CART_ITEM_REQUEST,
        UPDATE_CART_ITEM_RESPONSE,
        REMOVE_FROM_CART_REQUEST,
        REMOVE_FROM_CART_RESPONSE,
        
        PLACE_ORDER_REQUEST,
        PLACE_ORDER_RESPONSE,
        GET_MY_ORDERS_REQUEST,
        GET_MY_ORDERS_RESPONSE,
        CANCEL_ORDER_REQUEST,
        CANCEL_ORDER_RESPONSE,
        GET_SELLER_ORDERS_REQUEST,
        GET_SELLER_ORDERS_RESPONSE,
        GET_ALL_ORDERS_REQUEST,
        GET_ALL_ORDERS_RESPONSE,
        UPDATE_ORDER_STATUS_REQUEST,
        UPDATE_ORDER_STATUS_RESPONSE,
        
        GET_ALL_USERS_REQUEST,
        GET_ALL_USERS_RESPONSE,
        GET_ALL_CLIENTS_REQUEST,
        GET_ALL_CLIENTS_RESPONSE,
        GET_ALL_SELLERS_REQUEST,
        GET_ALL_SELLERS_RESPONSE,
        CREATE_SELLER_REQUEST,
        CREATE_SELLER_RESPONSE,
        DELETE_USER_REQUEST,
        DELETE_USER_RESPONSE,
        
        ERROR_RESPONSE
    }
    
    protected MessageType type;
    protected String sessionId;
    
    public Message(MessageType type) {
        this.type = type;
    }
    
    public MessageType getType() {
        return type;
    }
    
    public String getSessionId() {
        return sessionId;
    }
    
    public void setSessionId(String sessionId) {
        this.sessionId = sessionId;
    }
}
