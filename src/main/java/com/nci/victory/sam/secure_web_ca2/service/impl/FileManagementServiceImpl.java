package com.nci.victory.sam.secure_web_ca2.service.impl;

import com.nci.victory.sam.secure_web_ca2.model.dto.FileInfo;
import com.nci.victory.sam.secure_web_ca2.model.entity.FileEntity;
import com.nci.victory.sam.secure_web_ca2.repository.FileRepository;
import com.nci.victory.sam.secure_web_ca2.service.FileManagementService;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.UUID;

@Service
public class FileManagementServiceImpl implements FileManagementService {

    private final FileRepository fileRepository;

    public FileManagementServiceImpl(FileRepository fileRepository) {
        super();
        this.fileRepository = fileRepository;
    }

    @Override
    public Boolean uploadNewFile(Long ownerId, MultipartFile file, String description) {
        FileEntity fileEntity = new FileEntity();
        fileEntity.setFileName(file.getOriginalFilename());
        fileEntity.setSize(file.getSize());
        fileEntity.setType(file.getContentType());
        fileEntity.setReference(UUID.randomUUID().toString());
        return fileRepository.save(fileEntity) != null;
    }

    @Override
    public Boolean uploadFile(FileInfo fileInfo) {
        return fileRepository.save(toFileEntity(fileInfo)) != null;
    }

    @Override
    public List<FileInfo> listOwnedFiles(Long ownerId) {
        return fileRepository.findAllByOwnerId(ownerId).stream().map(this::fromFileEntity).toList();
    }

    @Override
    public List<FileInfo> listAllFiles() {
        return fileRepository.findAll().stream().map(this::fromFileEntity).toList();
    }

    @Override
    public Resource downloadFile(Long userId, String reference) {
        return null;
    }

    @Override
    public void deleteFile(Long ownerId, String reference) {
        fileRepository.deleteById(
                fileRepository.findByReference(reference).get().getId()
        );
    }

    private FileInfo fromFileEntity(FileEntity fileEntity) {
        return FileInfo.builder()
                .fileName(fileEntity.getFileName())
                .type(fileEntity.getType())
                .size(fileEntity.getSize())
                .reference(fileEntity.getReference())
                .fileData(fileEntity.getFileData())
                .build();
    }

    private FileEntity toFileEntity(FileInfo fileInfo) {
        FileEntity fileEntity = new FileEntity();
        fileEntity.setFileName(fileInfo.getFileName());
        fileEntity.setType(fileInfo.getType());
        fileEntity.setSize(fileInfo.getSize());
        fileEntity.setReference(fileInfo.getReference());
        fileEntity.setReference(UUID.randomUUID().toString());
        fileEntity.setOwnerId("12345");
        fileEntity.setFileData(fileInfo.getFileData());
        return fileEntity;
    }
}
