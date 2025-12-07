package com.nci.victory.sam.secure_web_ca2.controller;

import com.nci.victory.sam.secure_web_ca2.model.dto.FileInfo;
import com.nci.victory.sam.secure_web_ca2.model.dto.UserPrincipal;
import com.nci.victory.sam.secure_web_ca2.service.FileManagementService;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.UUID;

@Controller
public class HomeController {

    private final FileManagementService fileManagementService;

    public HomeController(FileManagementService fileManagementService) {
        super();
        this.fileManagementService = fileManagementService;
    }

    private List<FileInfo> lists = new ArrayList<>();

    @GetMapping("/home")
    public String welcome(
            @AuthenticationPrincipal
            UserPrincipal userPrincipal,
            Model model
    ) {

        model.addAttribute("username", userPrincipal.getUsername());

        List<FileInfo> userFiles = fileManagementService.listOwnedFiles(userPrincipal.getUserId());

        model.addAttribute("files", userFiles);
        model.addAttribute("fileCount", userFiles.size());

        return "dashboard";
    }

    @PostMapping("/upload")
    public String uploadFile(
            @AuthenticationPrincipal
            UserPrincipal userPrincipal,
            @RequestParam("file") MultipartFile file,
            RedirectAttributes redirectAttributes
    ) {
        if (file.isEmpty()) {
            redirectAttributes.addFlashAttribute("errorMessage", "Cannot upload an empty file.");
            return "redirect:/home";
        }

        try {
            FileInfo fileInfo = FileInfo.builder()
                    .reference("ref-" + new SimpleDateFormat("yyMMddHHmmss").format(new Date()))
                    .fileName(file.getOriginalFilename())
                    .size(file.getSize())
                    .type(file.getContentType())
                    .fileData(file.getBytes())
                    .reference(UUID.randomUUID().toString())
                    .build();
            boolean isUploaded = fileManagementService.uploadNewFile(userPrincipal.getUserId(), fileInfo, "");

            if (isUploaded) {
                redirectAttributes.addFlashAttribute("successMessage",
                        "File '" + file.getOriginalFilename() + "' uploaded successfully!");
            } else  {
                redirectAttributes.addFlashAttribute("errorMessage",
                        "Failed to upload file");
            }

        } catch (Exception e) {
            System.out.println(e.getMessage());
            redirectAttributes.addFlashAttribute("errorMessage",
                    "Failed to upload file");
        }

        return "redirect:/home";
    }

    @PostMapping("/files/delete")
    public String deleteFile(
            @RequestParam("reference") String reference,
            Model model
    ) {
        System.out.println("Deleting file with reference: " + reference);

        fileManagementService.deleteFile(12345L, reference);

        return "redirect:/home";
    }
}