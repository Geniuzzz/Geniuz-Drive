package com.nci.victory.sam.secure_web_ca2.repository;

import com.nci.victory.sam.secure_web_ca2.model.entity.FileEntity;
import com.nci.victory.sam.secure_web_ca2.model.entity.UserEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.Optional;

public interface FileRepository extends JpaRepository<FileEntity, Long> {

    Optional<FileEntity> findByReference(String reference);

    List<FileEntity> findAllByOwnerId(Long ownerId);

    Optional<FileEntity> findByReferenceAndOwnerId(String reference, Long ownerId);

    List<FileEntity> findBySharedWith_Id(Long userId);

    Optional<FileEntity> findByReferenceAndOwnerIdOrSharedWith_Id(String reference, Long ownerId, Long sharedWithId);

    @Query("""
        SELECT u FROM FileEntity f
        JOIN f.sharedWith u
        WHERE f.reference = :reference
    """)
    List<UserEntity> findSharedUsersByReference(String reference);
}