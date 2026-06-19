package com.prms.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;

import com.prms.dto.RegisterRequest;
import com.prms.service.AuthService;

@Controller
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @GetMapping("/")
    public String home() {
        return "redirect:/auth/login";
    }

    @GetMapping("/auth/login")
    public String loginPage() {
        return "login";
    }

    @GetMapping("/auth/register")
    public String registerPage() {
        return "register";
    }

    @PostMapping("/auth/register")
    public String register(
            @ModelAttribute RegisterRequest request) {

        authService.registerAdmin(request);

        return "redirect:/auth/login?registered";
    }

    @GetMapping("/auth/forgot-password")
    public String forgotPasswordPage() {
        return "forgot-password";
    }

    @PostMapping("/auth/forgot-password")
    public String forgotPassword() {

        return "redirect:/auth/login?reset-requested";
    }

    @GetMapping("/auth/reset-password")
    public String resetPasswordPage() {
        return "reset-password";
    }

    @PostMapping("/auth/reset-password")
    public String resetPassword() {

        return "redirect:/auth/login?reset-success";
    }
}