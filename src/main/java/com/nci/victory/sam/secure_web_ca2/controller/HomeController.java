package com.nci.victory.sam.secure_web_ca2.controller;

import com.nci.victory.sam.secure_web_ca2.model.dto.FileInfo;
import com.nci.victory.sam.secure_web_ca2.service.FileManagementService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MultipartFile;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

@Controller
public class HomeController {

    private final FileManagementService fileManagementService;

    public HomeController(FileManagementService fileManagementService) {
        super();
        this.fileManagementService = fileManagementService;
    }

    private List<FileInfo> lists = new ArrayList<>();

    @GetMapping("/home")
    public String welcome(Model model) {

        String currentUsername = "Alice";
        model.addAttribute("username", currentUsername);

        List<FileInfo> userFiles = fileManagementService.listAllFiles();

        model.addAttribute("files", userFiles);
        model.addAttribute("fileCount", userFiles.size());

        return "dashboard";
    }

    @PostMapping("/upload")
    public String uploadFile(@RequestParam("file") MultipartFile file, Model model) {

        System.out.println("Uploaded File Name: " + file.getOriginalFilename());
        System.out.println("Size: " + file.getSize());
        System.out.println("Type: " + file.getContentType());


        try {
            FileInfo fileInfo = FileInfo.builder()
                    .reference("ref-" + new SimpleDateFormat("yyMMddHHmmss").format(new Date()))
                    .fileName(file.getOriginalFilename())
                    .size(file.getSize())
                    .type(file.getContentType())
                    .fileData(file.getBytes())
                    .build();
            fileManagementService.uploadFile(fileInfo);

        } catch (Exception e) {
            System.out.println(e);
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