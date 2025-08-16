package com.infracoders.bibliotecasecurity.security;

import com.infracoders.bibliotecasecurity.entity.Users;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.Collection;
import java.util.List;
import java.util.stream.Collectors;

public class CustomUserPrincipal implements UserDetails {

    private Users user;

    public CustomUserPrincipal(Users user) {
        this.user = user;
    }

    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        // Convierte los roles enum a GrantedAuthority
        return user.getRoles().stream().
                map(role -> new SimpleGrantedAuthority("ROLE_"+ role.name()))
                .collect(Collectors.toList());
    }

    @Override
    public String getPassword() {
        return user.getPassword();
    }

    @Override
    public String getUsername() {
        return user.getUsername();
    }

    @Override
    public boolean isAccountNonExpired() {
        return true; // O lógica personalizada
    }

    @Override
    public boolean isAccountNonLocked() {
        return true; // O lógica personalizada
    }

    @Override
    public boolean isCredentialsNonExpired() {
        return true; // O lógica personalizada
    }

    @Override
    public boolean isEnabled() {
        return user.isEnabled();
    }

    // getter para acceder al usuario original
    public Users getUser() {
        return this.user;
    }
}