package com.nci.victory.sam.secure_web_ca2.service;

import com.nci.victory.sam.secure_web_ca2.model.dto.RegistrationRequest;
import com.nci.victory.sam.secure_web_ca2.model.dto.UserInfo;
import org.springframework.security.core.userdetails.UserDetailsService;

import java.util.List;

public interface UserService extends UserDetailsService {

    UserInfo registerNewUser(RegistrationRequest request);

    List<UserInfo> findAllUsers();

    boolean updateSuspensionStatus(String username, boolean isSuspended);
}
