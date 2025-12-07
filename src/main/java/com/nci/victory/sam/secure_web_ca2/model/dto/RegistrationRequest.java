package com.nci.victory.sam.secure_web_ca2.model.dto;

import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class RegistrationRequest {
    
    private String username;
    private String password;
    private String confirmPassword;
}