package com.electronicsstore.common;

public class ErrorResponse extends Message {
    private static final long serialVersionUID = 1L;
    
    private String errorMessage;
    private String errorCode;
    
    public ErrorResponse(String errorMessage) {
        super(MessageType.ERROR_RESPONSE);
        this.errorMessage = errorMessage;
    }
    
    public ErrorResponse(String errorMessage, String errorCode) {
        super(MessageType.ERROR_RESPONSE);
        this.errorMessage = errorMessage;
        this.errorCode = errorCode;
    }
    
    public String getErrorMessage() {
        return errorMessage;
    }
    
    public String getErrorCode() {
        return errorCode;
    }
}
