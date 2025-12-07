package com.nci.victory.sam.secure_web_ca2.model.dto;

import com.nci.victory.sam.secure_web_ca2.model.entity.UserEntity;
import com.nci.victory.sam.secure_web_ca2.model.enums.UserRole;
import org.jspecify.annotations.Nullable;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

public class UserPrincipal implements UserDetails {


    public UserPrincipal(UserEntity userEntity) {
        userId = userEntity.getId();
        email = userEntity.getEmail();
        username = userEntity.getUsername();
        password = userEntity.getPasswordHash();
        isSuspended = userEntity.isSuspended();
        role = userEntity.getRole();
    }

    Long userId;
    String email;
    String username;
    String password;
    UserRole role;
    boolean isSuspended;

    public Long getUserId() {
        return userId;
    }

    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        List<GrantedAuthority> authorities = new ArrayList<>();
        authorities.add(new SimpleGrantedAuthority(role.name()));
        authorities.add(new SimpleGrantedAuthority("ROLE_" + role.name()));
        return authorities;
    }

    @Override
    public @Nullable String getPassword() {
        return password;
    }

    @Override
    public String getUsername() {
        return username != null ? username : email;
    }

    @Override
    public boolean isAccountNonExpired() {
        return true;
    }

    @Override
    public boolean isAccountNonLocked() {
        return true;
    }

    @Override
    public boolean isCredentialsNonExpired() {
        return true;
    }

    @Override
    public boolean isEnabled() {
        return true;
    }
}
