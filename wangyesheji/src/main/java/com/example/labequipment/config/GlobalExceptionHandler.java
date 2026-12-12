package com.example.labequipment.config;

import com.example.labequipment.dto.OperationFeedbackDTO;
import jakarta.servlet.http.HttpServletRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ui.Model;
import org.springframework.validation.BindException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/**
 * 全局异常处理切面
 */
@ControllerAdvice
public class GlobalExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    @ExceptionHandler(BusinessException.class)
    public String handleBusinessException(BusinessException ex, HttpServletRequest request, RedirectAttributes redirectAttributes, Model model) {
        log.warn("业务规则校验拦截: {}", ex.getMessage());
        String targetUrl = ex.getRedirectUrl() != null ? ex.getRedirectUrl() : request.getHeader("Referer");
        if (targetUrl == null || targetUrl.isEmpty()) {
            targetUrl = "/";
        }
        OperationFeedbackDTO feedback = OperationFeedbackDTO.error("业务操作失败", ex.getMessage(), targetUrl);
        model.addAttribute("feedback", feedback);
        return "transition/feedback";
    }

    @ExceptionHandler({MethodArgumentNotValidException.class, BindException.class})
    public String handleValidationException(Exception ex, HttpServletRequest request, Model model) {
        String errorMsg = "参数填写不规范，请检查必填项";
        if (ex instanceof MethodArgumentNotValidException mane && mane.getBindingResult().getFieldError() != null) {
            errorMsg = mane.getBindingResult().getFieldError().getDefaultMessage();
        } else if (ex instanceof BindException be && be.getBindingResult().getFieldError() != null) {
            errorMsg = be.getBindingResult().getFieldError().getDefaultMessage();
        }
        log.warn("表单参数校验失败: {}", errorMsg);
        String referer = request.getHeader("Referer");
        OperationFeedbackDTO feedback = OperationFeedbackDTO.error("表单校验未通过", errorMsg, referer != null ? referer : "/");
        model.addAttribute("feedback", feedback);
        return "transition/feedback";
    }

    @ExceptionHandler(Exception.class)
    public String handleGeneralException(Exception ex, HttpServletRequest request, Model model) {
        log.error("系统运行发生未捕获异常", ex);
        model.addAttribute("errorMessage", ex.getMessage() != null ? ex.getMessage() : "服务器内部发生未知错误");
        model.addAttribute("url", request.getRequestURI());
        return "error/500";
    }
}
