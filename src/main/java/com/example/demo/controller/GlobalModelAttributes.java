package com.example.demo.controller;

import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;

import com.example.demo.entity.User;
import com.example.demo.model.CustomUserDetails;

@ControllerAdvice
public class GlobalModelAttributes {

    @ModelAttribute("loginUser")
    public User addLoginUser(
            @AuthenticationPrincipal CustomUserDetails userDetails) {

        if (userDetails == null) {
            return null;
        }

        return userDetails.getUser();
    }
}
