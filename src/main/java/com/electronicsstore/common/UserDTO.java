package com.electronicsstore.common;

import java.io.Serializable;

public class UserDTO implements Serializable {
    private static final long serialVersionUID = 1L;
    
    private Long id;
    private String username;
    private String email;
    private String userType; // "CLIENT", "SELLER", "ADMIN"
    private String createdAt;
    
    public UserDTO() {}
    
    public UserDTO(Long id, String username, String email, String userType, String createdAt) {
        this.id = id;
        this.username = username;
        this.email = email;
        this.userType = userType;
        this.createdAt = createdAt;
    }
    
    public Long getId() { 
        return id; 
    }

    public void setId(Long id) { 
        this.id = id; 
    }
    
    public String getUsername() { 
        return username; 
    }

    public void setUsername(String username) { 
        this.username = username; 
    }
    
    public String getEmail() { 
        return email; 
    }

    public void setEmail(String email) { 
        this.email = email; 
    }
    
    public String getUserType() { 
        return userType; 
    }

    public void setUserType(String userType) { 
        this.userType = userType; 
    }
    
    public String getCreatedAt() { 
        return createdAt; 
    }

    public void setCreatedAt(String createdAt) { 
        this.createdAt = createdAt; 
    }
}
