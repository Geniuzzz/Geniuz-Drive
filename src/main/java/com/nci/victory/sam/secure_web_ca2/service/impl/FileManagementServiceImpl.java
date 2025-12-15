package com.nci.victory.sam.secure_web_ca2.service.impl;

import com.nci.victory.sam.secure_web_ca2.model.dto.FileInfo;
import com.nci.victory.sam.secure_web_ca2.model.dto.FileOwner;
import com.nci.victory.sam.secure_web_ca2.model.dto.UserInfo;
import com.nci.victory.sam.secure_web_ca2.model.entity.FileEntity;
import com.nci.victory.sam.secure_web_ca2.model.entity.UserEntity;
import com.nci.victory.sam.secure_web_ca2.repository.FileRepository;
import com.nci.victory.sam.secure_web_ca2.repository.UserRepository;
import com.nci.victory.sam.secure_web_ca2.service.FileManagementService;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Objects;
import java.util.Optional;

@Service
public class FileManagementServiceImpl implements FileManagementService {

    private final FileRepository fileRepository;
    private final UserRepository userRepository;

    public FileManagementServiceImpl(
            FileRepository fileRepository,
            UserRepository userRepository
    ) {
        super();
        this.fileRepository = fileRepository;
        this.userRepository = userRepository;
    }

    @PreAuthorize("principal.userId == #ownerId")
    @Override
    public Boolean uploadNewFile(Long ownerId, FileInfo fileInfo, String description) {
        FileEntity fileEntity = new FileEntity();
        fileEntity.setFileName(fileInfo.getFileName());
        fileEntity.setType(fileInfo.getType());
        fileEntity.setSize(fileInfo.getSize());
        fileEntity.setReference(fileInfo.getReference());
        fileEntity.setOwnerId(ownerId);
        fileEntity.setOwnerEmail(fileInfo.getOwner().getEmail());
        fileEntity.setOwnerUsername(fileInfo.getOwner().getUsername());
        fileEntity.setFileData(fileInfo.getFileData());
        return fileRepository.save(fileEntity) != null;
    }

    @Override
    public List<FileInfo> listAllFiles() {
        return fileRepository.findAll().stream().map(this::fromFileEntity).toList();
    }

    @PreAuthorize("principal.userId == #ownerId")
    @Override
    public List<FileInfo> listOwnedFiles(Long ownerId) {
        return fileRepository.findAllByOwnerId(ownerId).stream().map(this::fromFileEntity).toList();
    }

    @Override
    public List<FileInfo> listFilesSharedWith(Long userId) {
        return fileRepository.findBySharedWith_Id(userId).stream().map(this::fromFileEntity).toList();
    }

    @Override
    public FileInfo getFileByReference(Long ownerId, String fileReference) {
        return fileRepository.findByReferenceAndOwnerId(fileReference, ownerId).map(this::fromFileEntity).orElse(null);
    }

    @Override
    public FileInfo getFileVisibleToUser(Long userId, String fileReference) {
        return fileRepository.findByReferenceAndOwnerIdOrSharedWith_Id(fileReference, userId, userId).map(this::fromFileEntity).orElse(null);
    }

    @Override
    public void shareFile(String reference, Long userId, Long targetUserId) {
        Optional<FileEntity> fileOpt = fileRepository.findByReference(reference);
        FileEntity file = fileOpt
                .orElseThrow(() -> new IllegalArgumentException("File not found with reference: " + reference));

        if (!file.getOwnerId().equals(userId)) {
            throw new SecurityException("Sharer does not own this file.");
        }

        Optional<UserEntity> shareeOpt = userRepository.findById(targetUserId);
        UserEntity sharee = shareeOpt.orElseThrow(() -> new IllegalArgumentException("Target user not found with ID: " + targetUserId));

        if (file.getSharedWith().contains(sharee)) {
            return;
        }

        file.getSharedWith().add(sharee);

        fileRepository.save(file);
    }

    @PreAuthorize("principal.userId == #userId")
    @Override
    public void unShareFile(String reference, Long userId, Long targetUserId) {
        Optional<FileEntity> fileOpt = fileRepository.findByReference(reference);
        FileEntity file = fileOpt
                .orElseThrow(() -> new IllegalArgumentException("File not found with reference: " + reference));

        if (!file.getOwnerId().equals(userId)) {
            throw new SecurityException("Sharer does not own this file.");
        }

        Optional<UserEntity> shareeOpt = userRepository.findById(targetUserId);
        UserEntity sharee = shareeOpt.orElseThrow(() -> new IllegalArgumentException("Target user not found with ID"));

        if (!file.getSharedWith().contains(sharee)) {
            return;
        }

        file.getSharedWith().remove(sharee);

        fileRepository.save(file);
    }

    @PreAuthorize("principal.userId == #ownerId")
    @Override
    public void deleteFile(Long ownerId, String reference) {
        Optional<FileEntity> fileEntity = fileRepository.findByReference(reference);

        if (fileEntity.isPresent() && Objects.equals(fileEntity.get().getOwnerId(), ownerId)) {
            fileRepository.deleteById(fileEntity.get().getId());
        } else {
            throw new SecurityException("File not owned by you");
        }
    }

    @Override
    public List<UserInfo> getSharedUsersByReference(String fileReference) {
        return fileRepository.findSharedUsersByReference(fileReference).stream().map(this::toUserInfo).toList();
    }

    private FileInfo fromFileEntity(FileEntity fileEntity) {
        return FileInfo.builder()
                .fileName(fileEntity.getFileName())
                .type(fileEntity.getType())
                .size(fileEntity.getSize())
                .reference(fileEntity.getReference())
                .owner(FileOwner.builder()
                        .email(fileEntity.getOwnerEmail())
                        .username(fileEntity.getOwnerUsername())
                        .build()
                )
                .fileData(fileEntity.getFileData())
                .build();
    }

    private UserInfo toUserInfo(UserEntity userEntity) {
        return UserInfo.builder()
                .email(userEntity.getEmail())
                .username(userEntity.getUsername())
                .role(userEntity.getRole())
                .isSuspended(userEntity.isSuspended())
                .build();
    }
}
