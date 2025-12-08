package com.nci.victory.sam.secure_web_ca2.controller;

import com.nci.victory.sam.secure_web_ca2.model.dto.FileInfo;
import com.nci.victory.sam.secure_web_ca2.model.dto.UserInfo;
import com.nci.victory.sam.secure_web_ca2.model.dto.UserPrincipal;
import com.nci.victory.sam.secure_web_ca2.service.FileManagementService;
import com.nci.victory.sam.secure_web_ca2.service.UserService;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;

@Controller
public class FileDetailsController {

    private final FileManagementService fileManagementService;
    private final UserService userService;

    public FileDetailsController(FileManagementService fileManagementService, UserService userService) {
        super();
        this.fileManagementService = fileManagementService;
        this.userService = userService;
    }

    @GetMapping("/file-details")
    public String showFileDetails(
            @RequestParam("reference") String reference,
            @AuthenticationPrincipal UserPrincipal userPrincipal,
            Model model
    ) {

        FileInfo fileInfo = fileManagementService.getFileByReference(userPrincipal.getUserId(), reference);

        if (fileInfo == null) {
            model.addAttribute("errorMessage", "File not found with reference: " + reference);
            return "redirect:/home";
        }

        model.addAttribute("file", fileInfo);

        List<UserInfo> sharedUsers = fileManagementService.getSharedUsersByReference(reference);
        model.addAttribute("sharedUsers", sharedUsers);

        return "file_details";
    }

    @PostMapping("/revoke-access")
    public String revokeAccess(
            @RequestParam("fileReference") String fileRef,
            @RequestParam("username") String sharedUsername,
            @AuthenticationPrincipal UserPrincipal userPrincipal
    ) {
        UserPrincipal userInfo = (UserPrincipal) userService.loadUserByUsername(sharedUsername);

        if (userInfo == null) {
            return "redirect:/file-details?reference=" + fileRef;
        }

        fileManagementService.unShareFile(fileRef, userPrincipal.getUserId(), userInfo.getUserId());
        return "redirect:/file-details?reference=" + fileRef;
    }
}