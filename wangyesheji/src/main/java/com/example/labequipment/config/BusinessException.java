package com.example.labequipment.config;

/**
 * 业务自定义异常类
 */
public class BusinessException extends RuntimeException {

    private final String redirectUrl;

    public BusinessException(String message) {
        super(message);
        this.redirectUrl = null;
    }

    public BusinessException(String message, String redirectUrl) {
        super(message);
        this.redirectUrl = redirectUrl;
    }

    public String getRedirectUrl() {
        return redirectUrl;
    }
}
