package com.nci.victory.sam.secure_web_ca2.service.impl;

import com.nci.victory.sam.secure_web_ca2.model.dto.RegistrationRequest;
import com.nci.victory.sam.secure_web_ca2.model.dto.UserInfo;
import com.nci.victory.sam.secure_web_ca2.model.dto.UserPrincipal;
import com.nci.victory.sam.secure_web_ca2.model.entity.UserEntity;
import com.nci.victory.sam.secure_web_ca2.model.enums.UserRole;
import com.nci.victory.sam.secure_web_ca2.repository.UserRepository;
import com.nci.victory.sam.secure_web_ca2.service.UserService;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.Objects;
import java.util.Optional;

@Service
public class UserServiceImpl implements UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public UserServiceImpl(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        super();
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }


    @Override
    public UserInfo authenticate(String usernameOrEmail, String password) {
        Optional<UserEntity> userEntity = userRepository.findByUsernameOrEmail(usernameOrEmail, usernameOrEmail);

        if (userEntity.isPresent() && Objects.equals(userEntity.get().getPasswordHash(), password)) {
            return toUserInfo(userEntity.get());
        }

        return null;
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

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        Optional<UserEntity> userEntity = userRepository.findByUsernameOrEmail(username, username);
        return userEntity.map(UserPrincipal::new).orElse(null);
    }

    @Override
    public UserInfo registerNewUser(RegistrationRequest request) throws IllegalStateException {
        String username = request.getUsername();

        if (userRepository.findByUsernameOrEmail(username, username).isPresent()) {
            throw new IllegalStateException("Username is already taken: " + username);
        }

        if (!request.getPassword().equals(request.getConfirmPassword())) {
            throw new IllegalStateException("Passwords do not match.");
        }

        String encodedPassword = passwordEncoder.encode(request.getPassword());

        UserEntity entity = new UserEntity();
        entity.setUsername(username);
        entity.setEmail(username);
        entity.setPasswordHash(encodedPassword);
        entity.setRole(UserRole.USER);
        entity.setSuspended(false);
        return toUserInfo(userRepository.save(entity));

    }
}
