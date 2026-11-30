package com.hoanganh.baitap3.config;

import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;

import jakarta.servlet.http.HttpServletRequest;

/**
 * Cung cấp thuộc tính dùng chung cho mọi view Thymeleaf
 * (Thymeleaf 3.1 đã bỏ #request nên cần truyền URI hiện tại qua model).
 */
@ControllerAdvice
public class GlobalViewAttributes {

    @ModelAttribute("currentUri")
    public String currentUri(HttpServletRequest request) {
        return request.getRequestURI();
    }
}
