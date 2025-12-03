package com.nci.victory.sam.secure_web_ca2.service.impl;

import com.nci.victory.sam.secure_web_ca2.model.dto.UserInfo;
import com.nci.victory.sam.secure_web_ca2.model.entity.UserEntity;
import com.nci.victory.sam.secure_web_ca2.repository.UserRepository;
import com.nci.victory.sam.secure_web_ca2.service.UserService;
//import org.springframework.security.core.userdetails.User;
//import org.springframework.security.core.userdetails.UserDetails;
//import org.springframework.security.core.userdetails.UsernameNotFoundException;

import java.util.Objects;
import java.util.Optional;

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
        return Optional.empty();
    }

    private UserInfo toUserInfo(UserEntity userEntity) {
        return UserInfo.builder()
                .email(userEntity.getEmail())
                .username(userEntity.getUsername())
                .role(userEntity.getRole())
                .isSuspended(userEntity.isSuspended())
                .build();
    }

//    @Override
//    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
//        UserEntity user = userRepository
//                .findByUsernameOrEmail(username, username)
//                .orElseThrow(() -> new UsernameNotFoundException("User not found"));
//
//        return User.withUsername(user.getUsername())
//                .roles(user.getRole().name())
//                .build();
//    }
}
