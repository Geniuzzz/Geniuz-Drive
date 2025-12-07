package com.nci.victory.sam.secure_web_ca2.repository;

import com.nci.victory.sam.secure_web_ca2.model.entity.FileEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface FileRepository extends JpaRepository<FileEntity, Long> {

    Optional<FileEntity> findByReference(String reference);

    List<FileEntity> findAllByOwnerId(Long ownerId);

    Optional<FileEntity> findByReferenceAndOwnerId(String reference, Long ownerId);

    @Query("SELECT f FROM FileEntity " +
            "f LEFT " +
            "JOIN f.sharedWith s " +
            "WHERE f.ownerId = :userId " +
            "OR s.id = :userId"
    )
    List<FileEntity> findVisibleFilesByUserId(@Param("userId") Long userId);

    List<FileEntity> findBySharedWith_Id(Long userId);
}