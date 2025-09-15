package com.bikerental.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

/**
 * Web controller for authentication pages (Thymeleaf).
 */
@Controller
@RequestMapping("/auth")
public class WebAuthController {

    /**
     * Login page
     */
    @GetMapping("/login")
    public String login(@RequestParam(value = "error", required = false) String error,
                       @RequestParam(value = "logout", required = false) String logout,
                       @RequestParam(value = "unauthorized", required = false) String unauthorized,
                       Model model) {
        
        if (error != null) {
            model.addAttribute("error", "Invalid credentials. Please try again.");
        }
        
        if (logout != null) {
            model.addAttribute("message", "You have been logged out successfully.");
        }
        
        if (unauthorized != null) {
            model.addAttribute("warning", "Please log in to access this page.");
        }
        
        model.addAttribute("pageTitle", "Login");
        return "auth/login";
    }

    /**
     * Registration page
     */
    @GetMapping("/register")
    public String register(Model model) {
        model.addAttribute("pageTitle", "Register");
        return "auth/register";
    }

    /**
     * Forgot password page
     */
    @GetMapping("/forgot-password")
    public String forgotPassword(Model model) {
        model.addAttribute("pageTitle", "Forgot Password");
        return "auth/forgot-password";
    }

    /**
     * Reset password page
     */
    @GetMapping("/reset-password")
    public String resetPassword(@RequestParam(value = "token", required = false) String token,
                               Model model) {
        model.addAttribute("pageTitle", "Reset Password");
        model.addAttribute("token", token);
        return "auth/reset-password";
    }
}
