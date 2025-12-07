package com.nci.victory.sam.secure_web_ca2.service;

import com.nci.victory.sam.secure_web_ca2.model.dto.RegistrationRequest;
import com.nci.victory.sam.secure_web_ca2.model.dto.UserInfo;
import org.springframework.security.core.userdetails.UserDetailsService;

public interface UserService extends UserDetailsService {

    UserInfo authenticate(String usernameOrEmail, String password);

    UserInfo registerNewUser(RegistrationRequest request);
}
