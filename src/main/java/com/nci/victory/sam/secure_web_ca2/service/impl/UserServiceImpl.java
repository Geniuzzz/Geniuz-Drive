package com.nci.victory.sam.secure_web_ca2.service.impl;

import com.nci.victory.sam.secure_web_ca2.model.dto.UserInfo;
import com.nci.victory.sam.secure_web_ca2.model.entity.UserEntity;
import com.nci.victory.sam.secure_web_ca2.model.enums.UserRole;
import com.nci.victory.sam.secure_web_ca2.repository.UserRepository;
import com.nci.victory.sam.secure_web_ca2.service.UserService;
import org.springframework.stereotype.Service;

import java.util.Objects;
import java.util.Optional;

@Service
public class UserServiceImpl implements UserService {

    private final UserRepository userRepository;

    public UserServiceImpl(UserRepository userRepository) {
        super();
        this.userRepository = userRepository;
    }

    @Override
    public UserInfo authenticate(String usernameOrEmail, String password) {
        Optional<UserEntity> userEntity = userRepository.findByUsernameOrEmail(usernameOrEmail, usernameOrEmail);

        if (userEntity.isPresent() && Objects.equals(userEntity.get().getPasswordHash(), password)) {
            return toUserInfo(userEntity.get());
        }

        return null;
    }

    @Override
    public Optional<UserInfo> createUser(String username, String password) {
        Optional<UserEntity> userEntity = userRepository.findByUsernameOrEmail(username, username);
        if (userEntity.isPresent()) {
            return Optional.empty();
        } else  {
            UserEntity entity = new UserEntity();
            entity.setUsername(username);
            entity.setEmail(username);
            entity.setPasswordHash(password);
            entity.setRole(UserRole.USER);
            entity.setSuspended(false);
            return Optional.of(toUserInfo(userRepository.save(entity)));
        }
    }

    private UserInfo toUserInfo(UserEntity userEntity) {
        return UserInfo.builder()
                .email(userEntity.getEmail())
                .username(userEntity.getUsername())
                .role(userEntity.getRole())
                .isSuspended(userEntity.isSuspended())
                .build();
    }

    private UserEntity fromUserInfo(UserInfo userInfo, String passwordHash) {
        UserEntity entity = new UserEntity();
        entity.setUsername(userInfo.getUsername());
        entity.setEmail(userInfo.getEmail());
        entity.setPasswordHash(passwordHash);
        entity.setRole(UserRole.USER);
        entity.setSuspended(false);
        return entity;
    }
}
