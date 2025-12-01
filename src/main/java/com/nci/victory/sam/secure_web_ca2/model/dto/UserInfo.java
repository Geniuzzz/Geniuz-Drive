package com.nci.victory.sam.secure_web_ca2.model.dto;

import com.nci.victory.sam.secure_web_ca2.model.enums.UserRole;
import lombok.Builder;
import lombok.Value;

@Value
@Builder
public class UserInfo {
    Long id;
    String email;
    String username;
    UserRole role;
    boolean isSuspended;
}