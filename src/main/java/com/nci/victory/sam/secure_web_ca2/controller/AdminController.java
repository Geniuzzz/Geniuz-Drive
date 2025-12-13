package com.nci.victory.sam.secure_web_ca2.controller;

import com.nci.victory.sam.secure_web_ca2.model.dto.UserInfo;
import com.nci.victory.sam.secure_web_ca2.model.dto.UserPrincipal;
import com.nci.victory.sam.secure_web_ca2.service.UserService;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import java.util.List;

@Controller
public class AdminController {

    private final UserService userService;

    public AdminController(UserService userService) {
        this.userService = userService;
    }


    @GetMapping("/admin")
    public String showAdminDashboard(Model model) {
        List<UserInfo> userList = userService.findAllUsers();
        model.addAttribute("userList", userList);

        return "admin_dashboard";
    }

    @PostMapping("/admin/suspend")
    public String suspendUser(
            @AuthenticationPrincipal
            UserPrincipal userPrincipal,
            @RequestParam String username,
            String email, RedirectAttributes ra
    ) {
        if (!userPrincipal.getAuthorities().contains("ROLE_ADMIN")) {
            ra.addFlashAttribute("statusMessage", "Error: User does not have permission");
            ra.addFlashAttribute("statusType", "status-error");
        }

        if (userService.updateSuspensionStatus(username != null ? username : email, true)) {
            ra.addFlashAttribute("statusMessage", "User '" + username + "' has been successfully suspended.");
            ra.addFlashAttribute("statusType", "status-error"); // Using error style for suspension
        } else {
            ra.addFlashAttribute("statusMessage", "Error: User ID not found.");
            ra.addFlashAttribute("statusType", "status-error");
        }

        return "redirect:/admin";
    }

    @PostMapping("/admin/unsuspend")
    public String unsuspendUser(
            @AuthenticationPrincipal
            UserPrincipal userPrincipal,
            @RequestParam String username,
            String email, RedirectAttributes ra
    ) {
        if (!userPrincipal.getAuthorities().contains("ROLE_ADMIN")) {
            ra.addFlashAttribute("statusMessage", "Error: User does not have permission");
            ra.addFlashAttribute("statusType", "status-error");
        }

        if (userService.updateSuspensionStatus(username != null ? username : email, false)) {
            ra.addFlashAttribute("statusMessage", "User '" + username + "' has been successfully unsuspended (activated).");
            ra.addFlashAttribute("statusType", "status-success");
        } else {
            ra.addFlashAttribute("statusMessage", "Error: User ID not found.");
            ra.addFlashAttribute("statusType", "status-error");
        }

        return "redirect:/admin";
    }
}