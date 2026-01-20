package com.electronicsstore.common;


public class AuthMessages {
    
    public static class LoginRequest extends Message {
        private static final long serialVersionUID = 1L;
        
        private String username;
        private String password;
        
        public LoginRequest(String username, String password) {
            super(MessageType.LOGIN_REQUEST);
            this.username = username;
            this.password = password;
        }
        
        public String getUsername() { 
            return username; 
        }

        public String getPassword() { 
            return password; 
        }
    }
    
    public static class LoginResponse extends Message {
        private static final long serialVersionUID = 1L;
        
        private boolean success;
        private String sessionId;
        private UserDTO user;
        private String errorMessage;
        
        public LoginResponse(boolean success, String sessionId, UserDTO user) {
            super(MessageType.LOGIN_RESPONSE);
            this.success = success;
            this.sessionId = sessionId;
            this.user = user;
        }
        
        public LoginResponse(String errorMessage) {
            super(MessageType.LOGIN_RESPONSE);
            this.success = false;
            this.errorMessage = errorMessage;
        }
        
        public boolean isSuccess() { 
            return success; 
        }

        public String getSessionId() { 
            return sessionId; 
        }

        public UserDTO getUser() { 
            return user; 
        }

        public String getErrorMessage() { 
            return errorMessage; 
        }
    }
    
    public static class RegisterRequest extends Message {
        private static final long serialVersionUID = 1L;
        
        private String username;
        private String email;
        private String password;
        
        public RegisterRequest(String username, String email, String password) {
            super(MessageType.REGISTER_REQUEST);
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
    
    public static class RegisterResponse extends Message {
        private static final long serialVersionUID = 1L;
        
        private boolean success;
        private String sessionId;
        private UserDTO user;
        private String errorMessage;
        
        public RegisterResponse(boolean success, String sessionId, UserDTO user) {
            super(MessageType.REGISTER_RESPONSE);
            this.success = success;
            this.sessionId = sessionId;
            this.user = user;
        }
        
        public RegisterResponse(String errorMessage) {
            super(MessageType.REGISTER_RESPONSE);
            this.success = false;
            this.errorMessage = errorMessage;
        }
        
        public boolean isSuccess() { 
            return success; 
        }

        public String getSessionId() { 
            return sessionId; 
        }

        public UserDTO getUser() { 
            return user; 
        }

        public String getErrorMessage() { 
            return errorMessage; 
        }
    }
    
    public static class LogoutRequest extends Message {
        private static final long serialVersionUID = 1L;
        
        public LogoutRequest(String sessionId) {
            super(MessageType.LOGOUT_REQUEST);
            setSessionId(sessionId);
        }
    }
    
    public static class LogoutResponse extends Message {
        private static final long serialVersionUID = 1L;
        
        private boolean success;
        
        public LogoutResponse(boolean success) {
            super(MessageType.LOGOUT_RESPONSE);
            this.success = success;
        }
        
        public boolean isSuccess() { 
            return success; 
        }
    }
    
    public static class GetCurrentUserRequest extends Message {
        private static final long serialVersionUID = 1L;
        
        public GetCurrentUserRequest(String sessionId) {
            super(MessageType.GET_CURRENT_USER_REQUEST);
            setSessionId(sessionId);
        }
    }
    
    public static class GetCurrentUserResponse extends Message {
        private static final long serialVersionUID = 1L;
        
        private boolean authenticated;
        private UserDTO user;
        
        public GetCurrentUserResponse(boolean authenticated, UserDTO user) {
            super(MessageType.GET_CURRENT_USER_RESPONSE);
            this.authenticated = authenticated;
            this.user = user;
        }
        
        public boolean isAuthenticated() { 
            return authenticated; 
        }
        
        public UserDTO getUser() { 
            return user; 
        }
    }
}
