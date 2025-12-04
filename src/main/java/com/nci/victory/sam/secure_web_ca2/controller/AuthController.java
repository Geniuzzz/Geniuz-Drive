package com.nci.victory.sam.secure_web_ca2.controller;

import com.nci.victory.sam.secure_web_ca2.model.dto.UserInfo;
import com.nci.victory.sam.secure_web_ca2.service.UserService;
import com.nci.victory.sam.secure_web_ca2.utils.Sha256Util;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import jakarta.servlet.http.HttpServletRequest;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.Optional;

@Controller
public class AuthController {

    private final UserService userService;

    public AuthController(UserService userService) {
        super();
        this.userService = userService;
    }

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
        String passwordHash = Sha256Util.hash(password);
        UserInfo userInfo = userService.authenticate(username, passwordHash);

        if (userInfo != null) {
            return "redirect:/home";
        } else {
            System.out.println("Login failed: Invalid credentials.");
            
            model.addAttribute("error", "Invalid username or password.");
            
            return "login";
        }
    }

    @GetMapping("/register")
    public String showRegistrationPage() {
        return "register";
    }

    @PostMapping("/register")
    public String processRegistration(
            @RequestParam("username") String username,
            @RequestParam("password") String password,
            RedirectAttributes redirectAttributes,
            Model model
    ) {

        Optional<UserInfo> newUser = userService.createUser(username, Sha256Util.hash(password));

        if (newUser.isPresent()) {
            redirectAttributes.addFlashAttribute("successMessage",
                    "Registration successful! Please log in with your new credentials.");
            return "redirect:/login";
        } else {
            model.addAttribute("error", "Registration failed. Username may already be taken.");
            return "register";
        }
    }
}