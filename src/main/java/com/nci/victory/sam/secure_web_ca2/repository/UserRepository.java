package com.nci.victory.sam.secure_web_ca2.repository;

import com.nci.victory.sam.secure_web_ca2.model.entity.UserEntity;
import com.nci.victory.sam.secure_web_ca2.model.enums.UserRole;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface UserRepository extends JpaRepository<UserEntity, Long> {

    Optional<UserEntity> findByUsernameOrEmail(String username, String email);

    List<UserEntity> getAllUsersByRole(UserRole user);
}