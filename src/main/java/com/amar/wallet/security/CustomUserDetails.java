package com.amar.wallet.security;

import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.Collection;
import java.util.UUID;

import java.util.*;

public class CustomUserDetails implements UserDetails {
    private final UUID userId;

    private final String email;

    private final String password;

    private final boolean isActive;

    private final Collection<? extends GrantedAuthority> authorities;

    public CustomUserDetails(UUID userId, String email, String password, boolean isActive, String role) {
        this.userId = userId;
        this.email = email;
        this.password = password;
        this.isActive = isActive;
        this.authorities = List.of(new SimpleGrantedAuthority("ROLE_" + role));
    }

    //Extra getter
    public UUID getUserId() {
        return userId;
    }

    @Override
    public String getUsername() {
        return email;
    }

    @Override
    public String getPassword() {
        return password;
    }

    @Override
    public boolean isEnabled() {
        return isActive;
    }

    @Override
    public Collection<? extends GrantedAuthority> getAuthorities(){
        return authorities;
    }

}
