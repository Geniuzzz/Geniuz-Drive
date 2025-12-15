package com.nci.victory.sam.secure_web_ca2.service;

import com.nci.victory.sam.secure_web_ca2.model.dto.FileInfo;
import com.nci.victory.sam.secure_web_ca2.model.dto.UserInfo;

import java.util.List;

public interface FileManagementService {

    Boolean uploadNewFile(Long ownerId, FileInfo fileInfo, String description);

    List<FileInfo> listAllFiles();

    List<FileInfo> listOwnedFiles(Long ownerId);

    List<FileInfo> listFilesSharedWith(Long userId);

    FileInfo getFileByReference(Long ownerId, String fileReference);

    FileInfo getFileVisibleToUser(Long userId, String fileReference);

    void shareFile(String reference, Long userId, Long targetUserId);

    void unShareFile(String reference, Long userId, Long targetUserId);

    void deleteFile(Long ownerId, String reference);

    List<UserInfo> getSharedUsersByReference(String fileReference);
}
