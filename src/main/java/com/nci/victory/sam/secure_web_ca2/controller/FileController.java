package com.nci.victory.sam.secure_web_ca2.controller;

import com.nci.victory.sam.secure_web_ca2.model.dto.FileInfo;
import com.nci.victory.sam.secure_web_ca2.service.FileManagementService;
import lombok.RequiredArgsConstructor;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@RestController
@RequestMapping("/api/files")
@RequiredArgsConstructor
public class FileController {

    private final FileManagementService fileManagementService;

    private Long getAuthenticatedUserId() {
        return 1L;
    }

    @PostMapping(value = "/upload", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<FileInfo> uploadFile(
            @RequestPart("file") MultipartFile file,
            @RequestParam(value = "description", required = false) String description) {

        Long ownerId = getAuthenticatedUserId();
        FileInfo metadata = fileManagementService.uploadNewFile(ownerId, file, description);
        return new ResponseEntity<>(metadata, HttpStatus.CREATED);
    }

    @GetMapping
    public ResponseEntity<List<FileInfo>> listOwnedFiles() {
        Long ownerId = getAuthenticatedUserId();
        List<FileInfo> files = fileManagementService.listOwnedFiles(ownerId);
        return ResponseEntity.ok(files);
    }

    @GetMapping("/{reference}")
    public ResponseEntity<Resource> downloadFile(@PathVariable String reference) {
        Long userId = getAuthenticatedUserId();

        Resource fileResource = fileManagementService.downloadFile(userId, reference);

        return ResponseEntity.ok()
                .contentType(MediaType.APPLICATION_OCTET_STREAM)
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + fileResource.getFilename() + "\"")
                .body(fileResource);
    }

    @DeleteMapping("/{reference}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteFile(@PathVariable String reference) {
        Long ownerId = getAuthenticatedUserId();
        fileManagementService.deleteFile(ownerId, reference);
    }
}