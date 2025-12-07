package com.nci.victory.sam.secure_web_ca2.model.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.Instant;
import java.util.HashSet;
import java.util.Set;

@Entity
@NoArgsConstructor
@Getter
@Setter
@Table(name = "files")
public class FileEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(unique = true, nullable = false)
    private String reference;

    @Column(nullable = false)
    private String fileName;

    @Column(nullable = false)
    private Instant dateCreated = Instant.now();

    @Column(nullable = false)
    private Long size;

    @Column(nullable = false)
    private String type;

    @Column(nullable = false)
    private Long ownerId;

    private String ownerUsername;
    private String ownerEmail;

    @Lob
    private byte[] fileData;

    @ManyToMany
    @JoinTable(
            name = "file_shared_with",
            joinColumns = @JoinColumn(name = "file_id"),
            inverseJoinColumns = @JoinColumn(name = "user_id")
    )
    private Set<UserEntity> sharedWith = new HashSet<>();
}