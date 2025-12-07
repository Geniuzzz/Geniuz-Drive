package com.nci.victory.sam.secure_web_ca2.service;

import com.nci.victory.sam.secure_web_ca2.model.dto.FileInfo;
import org.springframework.core.io.Resource;

import java.util.List;

public interface FileManagementService {

    Boolean uploadNewFile(Long ownerId, FileInfo fileInfo, String description);

    List<FileInfo> listOwnedFiles(Long ownerId);

    List<FileInfo> listAllFiles();

    Resource downloadFile(Long userId, String reference);

    void deleteFile(Long ownerId, String reference);
}
