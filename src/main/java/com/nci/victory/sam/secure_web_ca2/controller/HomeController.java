package com.nci.victory.sam.secure_web_ca2.controller;

import com.nci.victory.sam.secure_web_ca2.model.dto.FileInfo;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MultipartFile;

import java.text.SimpleDateFormat;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Arrays;

@Controller
public class HomeController {

    private List<FileInfo> lists = new ArrayList<>();

    @GetMapping("/home")
    public String welcome(Model model) {

        String currentUsername = "Alice";
        model.addAttribute("username", currentUsername);

        List<FileInfo> userFiles = lists;

        model.addAttribute("files", userFiles);
        model.addAttribute("fileCount", userFiles.size());

        return "dashboard";
    }

    @PostMapping("/upload")
    public String uploadFile(@RequestParam("file") MultipartFile file, Model model) {

        System.out.println("Uploaded File Name: " + file.getOriginalFilename());
        System.out.println("Size: " + file.getSize());
        System.out.println("Type: " + file.getContentType());

        lists.add(
           FileInfo.builder()
                   .reference("ref-" + new SimpleDateFormat("yyMMddHHmmss").format(new Date()))
                   .fileName(file.getOriginalFilename())
                   .size(file.getSize()) // 3.2 MB
                   .type(file.getContentType())
                   .build()
        );

        return "redirect:/home";
    }

    private List<FileInfo> getMockFiles() {
        return Arrays.asList(
            FileInfo.builder()
                .reference("ref-001")
                .fileName("Project_Report_Q3.pdf")
                .size(3355443L) // 3.2 MB
                .type("PDF")
                .dateCreated(Instant.now().minusSeconds(86400))
                .build(),
            FileInfo.builder()
                .reference("ref-002")
                .fileName("Holiday_Photos_2025.zip")
                .size(134217728L) // 128 MB
                .type("ZIP")
                .dateCreated(Instant.now().minusSeconds(3600))
                .build(),
            FileInfo.builder()
                .reference("ref-003")
                .fileName("Spring_Service_Logic.java")
                .size(10240L) // 10 KB
                .type("JAVA")
                .dateCreated(Instant.now().minusSeconds(120))
                .build()
        );
    }
}