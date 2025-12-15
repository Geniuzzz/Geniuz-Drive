package com.nci.victory.sam.secure_web_ca2.controller;

import com.nci.victory.sam.secure_web_ca2.model.dto.FileInfo;
import com.nci.victory.sam.secure_web_ca2.model.dto.FileOwner;
import com.nci.victory.sam.secure_web_ca2.model.dto.UserPrincipal;
import com.nci.victory.sam.secure_web_ca2.service.FileManagementService;
import com.nci.victory.sam.secure_web_ca2.service.UserService;
import com.nci.victory.sam.secure_web_ca2.utils.ValidationUtils;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.text.SimpleDateFormat;
import java.util.*;

@Controller
public class HomeController {

    private final FileManagementService fileManagementService;
    private final UserService userService;

    public static final List<String> SUPPORTED_MIME_TYPES = Arrays.asList(
            "application/pdf",
            "application/zip",
            "image/png",
            "image/jpg",
            "audio/mp3",
            "video/mp4",
            "application/vnd.openxmlformats-officedocument.wordprocessingml.document"
    );

    public HomeController(FileManagementService fileManagementService, UserService userService) {
        super();
        this.fileManagementService = fileManagementService;
        this.userService = userService;
    }

    @GetMapping("/home")
    public String welcome(
            @AuthenticationPrincipal
            UserPrincipal userPrincipal,
            Model model
    ) {

        model.addAttribute("username", userPrincipal.getUsername());

        List<FileInfo> userFiles = fileManagementService.listOwnedFiles(userPrincipal.getUserId());
        List<FileInfo> filesSharedWithUser = fileManagementService.listFilesSharedWith(userPrincipal.getUserId());

        model.addAttribute("ownedFiles", userFiles);
        model.addAttribute("ownedFileCount", userFiles.size());

        model.addAttribute("sharedFiles", filesSharedWithUser);
        model.addAttribute("sharedFileCount", filesSharedWithUser.size());

        return "dashboard";
    }

    @PostMapping("/share")
    public String shareFile(
            @RequestParam("fileId") String reference,
            @RequestParam("sharedUsername") String sharedUsername,
            @AuthenticationPrincipal
            UserPrincipal userPrincipal,
            RedirectAttributes redirectAttributes
    ) {

        try {

            if (!ValidationUtils.isValidUsername(sharedUsername) && !ValidationUtils.isValidEmail(sharedUsername)) {
                throw new IllegalArgumentException("Invalid Username or email");
            }

            FileInfo file = fileManagementService.getFileByReference(userPrincipal.getUserId(), reference);
            if (file == null) {
                redirectAttributes.addFlashAttribute("errorMessage", "Error: File not found");
                return "redirect:/home";
            }

            UserPrincipal targetUserDetails = (UserPrincipal) userService.loadUserByUsername(sharedUsername);

            if (targetUserDetails == null) {
                redirectAttributes.addFlashAttribute("errorMessage",
                        "Error: User '" + sharedUsername + "' not found. Please check the spelling."
                );
                return "redirect:/home";
            }

            if (Objects.equals(targetUserDetails.getUsername(), userPrincipal.getUsername())) {
                redirectAttributes.addFlashAttribute("errorMessage",
                        "Error: You cannot share a file with yourself."
                );
                return "redirect:/home";
            }

            fileManagementService.shareFile(reference, userPrincipal.getUserId(), targetUserDetails.getUserId());

            redirectAttributes.addFlashAttribute("successMessage",
                    "File '" + file.getFileName() + "' shared successfully with " + sharedUsername + "."
            );

        } catch (Exception e) {
            System.err.println("Sharing failed: " + e.getMessage());
            redirectAttributes.addFlashAttribute("errorMessage",
                    "An error occurred while attempting to share the file: " + e.getMessage()
            );
        }

        return "redirect:/home";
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

        if (file.getSize() > 100 * 1024 * 1024) {
            redirectAttributes.addFlashAttribute("errorMessage", "Cannot upload file larger than 100MB.");
            return "redirect:/home";
        }

        if (file.getContentType() == null || !SUPPORTED_MIME_TYPES.contains(file.getContentType())) {
            redirectAttributes.addFlashAttribute("errorMessage", "Unsupported file types.");
            return "redirect:/home";
        }

        try {
            FileOwner fileOwner = FileOwner.builder()
                    .email(userPrincipal.getUsername())
                    .username(userPrincipal.getUsername())
                    .username(userPrincipal.getUsername())
                    .build();
            FileInfo fileInfo = FileInfo.builder()
                    .reference("ref-" + new SimpleDateFormat("yyMMddHHmmss").format(new Date()))
                    .fileName(file.getOriginalFilename())
                    .size(file.getSize())
                    .type(file.getContentType())
                    .fileData(file.getBytes())
                    .owner(fileOwner)
                    .reference(UUID.randomUUID().toString())
                    .build();

            boolean isUploaded = fileManagementService.uploadNewFile(userPrincipal.getUserId(), fileInfo,"");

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
            @AuthenticationPrincipal
            UserPrincipal userPrincipal,
            @RequestParam("reference")
            String fileReference,
            RedirectAttributes redirectAttributes
    ) {
        try {
            fileManagementService.deleteFile(userPrincipal.getUserId(), fileReference);
        } catch (Exception exception) {
            System.err.println(exception);
            redirectAttributes.addFlashAttribute("errorMessage", exception.getMessage());
        }
        return "redirect:/home";
    }

    @GetMapping("/files/{reference}")
    public ResponseEntity<byte[]> downloadFile(
            @AuthenticationPrincipal
            UserPrincipal userPrincipal,
            @PathVariable String reference
    ) {

        FileInfo fileInfo = fileManagementService.getFileVisibleToUser(
                userPrincipal.getUserId(),
                reference
        );

        HttpHeaders headers = new HttpHeaders();
        headers.setContentDispositionFormData("attachment", fileInfo.getFileName());
        headers.setContentType(MediaType.parseMediaType(fileInfo.getType()));

        return ResponseEntity.ok()
                .headers(headers)
                .body(fileInfo.getFileData());
    }

}