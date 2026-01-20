package com.electronicsstore.common;

import java.util.List;


public class CategoryMessages {
    
    public static class GetAllCategoriesRequest extends Message {
        private static final long serialVersionUID = 1L;
        
        public GetAllCategoriesRequest() {
            super(MessageType.GET_ALL_CATEGORIES_REQUEST);
        }
    }
    
    public static class GetAllCategoriesResponse extends Message {
        private static final long serialVersionUID = 1L;
        
        private List<CategoryDTO> categories;
        
        public GetAllCategoriesResponse(List<CategoryDTO> categories) {
            super(MessageType.GET_ALL_CATEGORIES_RESPONSE);
            this.categories = categories;
        }
        
        public List<CategoryDTO> getCategories() { 
            return categories; 
        }
    }
    
    public static class AddCategoryRequest extends Message {
        private static final long serialVersionUID = 1L;
        
        private String name;
        private String description;
        
        public AddCategoryRequest(String sessionId, String name, String description) {
            super(MessageType.ADD_CATEGORY_REQUEST);
            setSessionId(sessionId);
            this.name = name;
            this.description = description;
        }
        
        public String getName() { 
            return name; 
        }

        public String getDescription() { 
            return description; 
        }
    }
    
    public static class AddCategoryResponse extends Message {
        private static final long serialVersionUID = 1L;
        
        private boolean success;
        private CategoryDTO category;
        private String errorMessage;
        
        public AddCategoryResponse(CategoryDTO category) {
            super(MessageType.ADD_CATEGORY_RESPONSE);
            this.success = true;
            this.category = category;
        }
        
        public AddCategoryResponse(String errorMessage) {
            super(MessageType.ADD_CATEGORY_RESPONSE);
            this.success = false;
            this.errorMessage = errorMessage;
        }
        
        public boolean isSuccess() { 
            return success; 
        }

        public CategoryDTO getCategory() { 
            return category; 
        }

        public String getErrorMessage() { 
            return errorMessage; 
        }
    }
    
    public static class DeleteCategoryRequest extends Message {
        private static final long serialVersionUID = 1L;
        
        private Long categoryId;
        
        public DeleteCategoryRequest(String sessionId, Long categoryId) {
            super(MessageType.DELETE_CATEGORY_REQUEST);
            setSessionId(sessionId);
            this.categoryId = categoryId;
        }
        
        public Long getCategoryId() { 
            return categoryId; 
        }
    }
    
    public static class DeleteCategoryResponse extends Message {
        private static final long serialVersionUID = 1L;
        
        private boolean success;
        private String message;
        
        public DeleteCategoryResponse(boolean success, String message) {
            super(MessageType.DELETE_CATEGORY_RESPONSE);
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
