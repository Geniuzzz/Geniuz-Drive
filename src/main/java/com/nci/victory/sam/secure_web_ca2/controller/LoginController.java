package com.nci.victory.sam.secure_web_ca2.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import jakarta.servlet.http.HttpServletRequest;

@Controller
public class LoginController {

    @GetMapping("/login")
    public String showLoginPage() {
        return "login";
    }

    @PostMapping("/login")
    public String processLogin(
            @RequestParam("username") String username,
            @RequestParam("password") String password,
            Model model,
            HttpServletRequest request
    ) {

        System.out.println("Attempting login for user: " + username);

        if ("admin".equals(username) && "password123".equals(password)) {

            return "redirect:/home";
            
        } else {
            
            System.out.println("Login failed: Invalid credentials.");
            
            model.addAttribute("error", "Invalid username or password.");
            
            // Return to the login page template
            return "login";
        }
    }
}