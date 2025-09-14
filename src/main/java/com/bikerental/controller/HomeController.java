package com.bikerental.controller;

import com.bikerental.model.Bike;
import com.bikerental.service.BikeService;
import com.bikerental.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Controller for handling main website pages.
 */
@Controller
public class HomeController {

    @Autowired
    private BikeService bikeService;

    @Autowired
    private UserService userService;

    /**
     * Home page
     */
    @GetMapping({"/", "/home"})
    public String home(Model model) {
        // Get some statistics for the home page
        Map<String, Object> stats = new HashMap<>();
        
        try {
            BikeService.BikeStatistics bikeStats = bikeService.getBikeStatistics();
            UserService.UserStatistics userStats = userService.getUserStatistics();
            
            stats.put("totalBikes", bikeStats.getTotalBikes());
            stats.put("availableBikes", bikeStats.getAvailableBikes());
            stats.put("totalUsers", userStats.getTotalUsers());
            stats.put("verifiedUsers", userStats.getVerifiedUsers());
        } catch (Exception e) {
            // Handle gracefully if services aren't available yet
            stats.put("totalBikes", "100+");
            stats.put("availableBikes", "80+");
            stats.put("totalUsers", "1000+");
            stats.put("verifiedUsers", "950+");
        }

        model.addAttribute("stats", stats);

        // Get popular bikes (limit to 3 for home page)
        try {
            Pageable pageable = PageRequest.of(0, 3);
            List<Bike> popularBikes = bikeService.getAvailableBikes(pageable).getContent();
            model.addAttribute("popularBikes", popularBikes);
        } catch (Exception e) {
            // Handle gracefully if bikes aren't available yet
            model.addAttribute("popularBikes", List.of());
        }

        model.addAttribute("pageTitle", "Home");
        return "index";
    }

    /**
     * About page
     */
    @GetMapping("/about")
    public String about(Model model) {
        model.addAttribute("pageTitle", "About Us");
        return "about";
    }

    /**
     * Contact page
     */
    @GetMapping("/contact")
    public String contact(Model model) {
        model.addAttribute("pageTitle", "Contact Us");
        return "contact";
    }

    /**
     * Pricing page
     */
    @GetMapping("/pricing")
    public String pricing(Model model) {
        model.addAttribute("pageTitle", "Pricing");
        return "pricing";
    }

    /**
     * Terms of service page
     */
    @GetMapping("/terms")
    public String terms(Model model) {
        model.addAttribute("pageTitle", "Terms of Service");
        return "terms";
    }

    /**
     * Privacy policy page
     */
    @GetMapping("/privacy")
    public String privacy(Model model) {
        model.addAttribute("pageTitle", "Privacy Policy");
        return "privacy";
    }

    /**
     * Error page
     */
    @GetMapping("/error")
    public String error(Model model) {
        model.addAttribute("pageTitle", "Error");
        return "error";
    }
}
