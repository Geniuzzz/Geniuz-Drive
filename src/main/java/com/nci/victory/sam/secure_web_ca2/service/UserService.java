package com.nci.victory.sam.secure_web_ca2.service;

import com.nci.victory.sam.secure_web_ca2.model.dto.UserInfo;

import java.util.Optional;

public interface UserService {

    UserInfo authenticate(String usernameOrEmail, String password);

    Optional<UserInfo> createUser(String username, String password);
}
