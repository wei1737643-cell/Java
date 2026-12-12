package com.example.labequipment.dto;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * 操作反馈中转页数据模型
 */
public class OperationFeedbackDTO implements Serializable {

    private boolean success;
    private String title;
    private String message;
    private String itemName;
    private String serialNo;
    private String opTime;
    private String redirectUrl;
    private int countdownSeconds = 3;
    private String buttonText = "立即返回";

    public OperationFeedbackDTO() {
        this.opTime = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
    }

    public static OperationFeedbackDTO success(String title, String message, String itemName, String redirectUrl) {
        OperationFeedbackDTO dto = new OperationFeedbackDTO();
        dto.setSuccess(true);
        dto.setTitle(title);
        dto.setMessage(message);
        dto.setItemName(itemName);
        dto.setRedirectUrl(redirectUrl);
        dto.setSerialNo("OP" + System.currentTimeMillis());
        return dto;
    }

    public static OperationFeedbackDTO error(String title, String message, String redirectUrl) {
        OperationFeedbackDTO dto = new OperationFeedbackDTO();
        dto.setSuccess(false);
        dto.setTitle(title);
        dto.setMessage(message);
        dto.setItemName("—");
        dto.setRedirectUrl(redirectUrl);
        dto.setSerialNo("ERR" + System.currentTimeMillis());
        dto.setButtonText("返回重试");
        return dto;
    }

    public boolean isSuccess() {
        return success;
    }

    public void setSuccess(boolean success) {
        this.success = success;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public String getItemName() {
        return itemName;
    }

    public void setItemName(String itemName) {
        this.itemName = itemName;
    }

    public String getSerialNo() {
        return serialNo;
    }

    public void setSerialNo(String serialNo) {
        this.serialNo = serialNo;
    }

    public String getOpTime() {
        return opTime;
    }

    public void setOpTime(String opTime) {
        this.opTime = opTime;
    }

    public String getRedirectUrl() {
        return redirectUrl;
    }

    public void setRedirectUrl(String redirectUrl) {
        this.redirectUrl = redirectUrl;
    }

    public int getCountdownSeconds() {
        return countdownSeconds;
    }

    public void setCountdownSeconds(int countdownSeconds) {
        this.countdownSeconds = countdownSeconds;
    }

    public String getButtonText() {
        return buttonText;
    }

    public void setButtonText(String buttonText) {
        this.buttonText = buttonText;
    }
}
