package com.nci.victory.sam.secure_web_ca2.controller;

import com.nci.victory.sam.secure_web_ca2.model.dto.RegistrationRequest;
import com.nci.victory.sam.secure_web_ca2.service.UserService;
import com.nci.victory.sam.secure_web_ca2.utils.ValidationUtils;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class AuthController {

    private final UserService userService;
    private final PasswordEncoder passwordEncoder;

    public AuthController(UserService userService, PasswordEncoder passwordEncoder) {
        super();
        this.userService = userService;
        this.passwordEncoder = passwordEncoder;
    }

    @GetMapping("/login")
    public String showLoginPage() {
        return "login";
    }

    @GetMapping("/register")
    public String showRegistrationPage(Model model) {
        model.addAttribute("registrationRequest", new RegistrationRequest());
        return "register";
    }

    @PostMapping("/register")
    public String processRegistration(
            RegistrationRequest request,
            RedirectAttributes redirectAttributes,
            Model model) {

        try {

            if (
                    !ValidationUtils.isValidEmail(request.getUsername())
                            && !ValidationUtils.isValidUsername(request.getUsername())
            ) {
                throw new IllegalArgumentException("Invalid username or email");
            }

            if (!ValidationUtils.isValidPassword(request.getPassword())) {
                throw new IllegalArgumentException("Invalid password. Password must contain letters, numbers and characters");
            }

            userService.registerNewUser(request);

            redirectAttributes.addFlashAttribute("successMessage",
                    "Registration successful! Please log in with your new credentials.");
            return "redirect:/login";

        } catch (Exception e) {
            model.addAttribute("error", e.getMessage());
            model.addAttribute("registrationRequest", request);
            return "register";
        }
    }
}