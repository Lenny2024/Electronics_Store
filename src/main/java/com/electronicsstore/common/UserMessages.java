package com.electronicsstore.common;

import java.util.List;

public class UserMessages {
    
    public static class GetAllUsersRequest extends Message {
        private static final long serialVersionUID = 1L;
        
        public GetAllUsersRequest(String sessionId) {
            super(MessageType.GET_ALL_USERS_REQUEST);
            setSessionId(sessionId);
        }
    }
    
    public static class GetAllUsersResponse extends Message {
        private static final long serialVersionUID = 1L;
        
        private boolean success;
        private List<UserDTO> users;
        private String errorMessage;
        
        public GetAllUsersResponse(List<UserDTO> users) {
            super(MessageType.GET_ALL_USERS_RESPONSE);
            this.success = true;
            this.users = users;
        }
        
        public GetAllUsersResponse(String errorMessage) {
            super(MessageType.GET_ALL_USERS_RESPONSE);
            this.success = false;
            this.errorMessage = errorMessage;
        }
        
        public boolean isSuccess() { 
            return success; 
        }

        public List<UserDTO> getUsers() { 
            return users; 
        }

        public String getErrorMessage() { 
            return errorMessage; 
        }
    }
    
    public static class GetAllClientsRequest extends Message {
        private static final long serialVersionUID = 1L;
        
        public GetAllClientsRequest(String sessionId) {
            super(MessageType.GET_ALL_CLIENTS_REQUEST);
            setSessionId(sessionId);
        }
    }
    
    public static class GetAllClientsResponse extends Message {
        private static final long serialVersionUID = 1L;
        
        private boolean success;
        private List<UserDTO> clients;
        private String errorMessage;
        
        public GetAllClientsResponse(List<UserDTO> clients) {
            super(MessageType.GET_ALL_CLIENTS_RESPONSE);
            this.success = true;
            this.clients = clients;
        }
        
        public GetAllClientsResponse(String errorMessage) {
            super(MessageType.GET_ALL_CLIENTS_RESPONSE);
            this.success = false;
            this.errorMessage = errorMessage;
        }
        
        public boolean isSuccess() { 
            return success; 
        }

        public List<UserDTO> getClients() { 
            return clients;
        }

        public String getErrorMessage() { 
            return errorMessage; 
        }
    }
    
    public static class GetAllSellersRequest extends Message {
        private static final long serialVersionUID = 1L;
        
        public GetAllSellersRequest(String sessionId) {
            super(MessageType.GET_ALL_SELLERS_REQUEST);
            setSessionId(sessionId);
        }
    }
    
    public static class GetAllSellersResponse extends Message {
        private static final long serialVersionUID = 1L;
        
        private boolean success;
        private List<UserDTO> sellers;
        private String errorMessage;
        
        public GetAllSellersResponse(List<UserDTO> sellers) {
            super(MessageType.GET_ALL_SELLERS_RESPONSE);
            this.success = true;
            this.sellers = sellers;
        }
        
        public GetAllSellersResponse(String errorMessage) {
            super(MessageType.GET_ALL_SELLERS_RESPONSE);
            this.success = false;
            this.errorMessage = errorMessage;
        }
        
        public boolean isSuccess() { 
            return success; 
        }

        public List<UserDTO> getSellers() { 
            return sellers; 
        }

        public String getErrorMessage() { 
            return errorMessage; 
        }
    }
    
    public static class CreateSellerRequest extends Message {
        private static final long serialVersionUID = 1L;
        
        private String username;
        private String email;
        private String password;
        
        public CreateSellerRequest(String sessionId, String username, String email, String password) {
            super(MessageType.CREATE_SELLER_REQUEST);
            setSessionId(sessionId);
            this.username = username;
            this.email = email;
            this.password = password;
        }
        
        public String getUsername() { 
            return username; 
        }

        public String getEmail() { 
            return email; 
        }

        public String getPassword() { 
            return password; 
        }
    }
    
    public static class CreateSellerResponse extends Message {
        private static final long serialVersionUID = 1L;
        
        private boolean success;
        private UserDTO seller;
        private String message;
        
        public CreateSellerResponse(UserDTO seller, String message) {
            super(MessageType.CREATE_SELLER_RESPONSE);
            this.success = true;
            this.seller = seller;
            this.message = message;
        }
        
        public CreateSellerResponse(String errorMessage) {
            super(MessageType.CREATE_SELLER_RESPONSE);
            this.success = false;
            this.message = errorMessage;
        }
        
        public boolean isSuccess() { 
            return success; 
        }

        public UserDTO getSeller() { 
            return seller; 
        }

        public String getMessage() { 
            return message; 
        }
    }
    
    public static class DeleteUserRequest extends Message {
        private static final long serialVersionUID = 1L;
        
        private Long userId;
        
        public DeleteUserRequest(String sessionId, Long userId) {
            super(MessageType.DELETE_USER_REQUEST);
            setSessionId(sessionId);
            this.userId = userId;
        }
        
        public Long getUserId() { 
            return userId;
        }

    }
    
    public static class DeleteUserResponse extends Message {
        private static final long serialVersionUID = 1L;
        
        private boolean success;
        private String message;
        
        public DeleteUserResponse(boolean success, String message) {
            super(MessageType.DELETE_USER_RESPONSE);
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
