package com.nci.victory.sam.secure_web_ca2.service.impl;

import com.nci.victory.sam.secure_web_ca2.model.dto.RegistrationRequest;
import com.nci.victory.sam.secure_web_ca2.model.dto.UserInfo;
import com.nci.victory.sam.secure_web_ca2.model.dto.UserPrincipal;
import com.nci.victory.sam.secure_web_ca2.model.entity.UserEntity;
import com.nci.victory.sam.secure_web_ca2.model.enums.UserRole;
import com.nci.victory.sam.secure_web_ca2.repository.UserRepository;
import com.nci.victory.sam.secure_web_ca2.service.UserService;
import com.nci.victory.sam.secure_web_ca2.utils.ValidationUtils;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.List;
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

    private UserInfo toUserInfo(UserEntity userEntity) {
        return UserInfo.builder()
                .email(userEntity.getEmail())
                .username(userEntity.getUsername())
                .role(userEntity.getRole())
                .isSuspended(userEntity.isSuspended())
                .build();
    }

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        Optional<UserEntity> userEntity = userRepository.findByUsernameOrEmail(username, username);

        if (userEntity.isEmpty()) {
            throw new UsernameNotFoundException("User not found with username or email: " + username);
        }

        if (userEntity.get().isSuspended()) {
            throw new SecurityException("User is suspended. Contact admin");
        }

        return userEntity.map(UserPrincipal::new).orElse(null);
    }

    @Override
    public UserInfo registerNewUser(RegistrationRequest request) throws IllegalStateException {
        String username = request.getUsername();

        if (!ValidationUtils.isValidEmail(username)
                && !ValidationUtils.isValidUsername(username)
        ) {
            throw new IllegalArgumentException("Invalid username or email");
        }

        if (!ValidationUtils.isValidPassword(request.getPassword())) {
            throw new IllegalArgumentException("Invalid password");
        }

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

    @PreAuthorize("hasRole('ADMIN')")
    @Override
    public List<UserInfo> findAllUsers() {
        return userRepository.getAllUsersByRole(UserRole.USER).stream().map(this::toUserInfo).toList();
    }

    @PreAuthorize("hasRole('ADMIN')")
    @Override
    public boolean updateSuspensionStatus(String username, boolean isSuspended) {
        UserEntity userEntity = userRepository.findByUsernameOrEmail(username, username).get();
        userEntity.setSuspended(isSuspended);
        UserEntity updated = userRepository.save(userEntity);
        if (updated != null) {
            return updated.isSuspended() == isSuspended;
        }
        return false;
    }
}
