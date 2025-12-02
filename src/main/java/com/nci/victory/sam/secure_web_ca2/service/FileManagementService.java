package com.nci.victory.sam.secure_web_ca2.service;

import com.nci.victory.sam.secure_web_ca2.model.dto.FileInfo;
import org.springframework.core.io.Resource;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

public interface FileManagementService {

    FileInfo uploadNewFile(Long ownerId, MultipartFile file, String description);

    List<FileInfo> listOwnedFiles(Long ownerId);

    Resource downloadFile(Long userId, String reference);

    void deleteFile(Long ownerId, String reference);
}
