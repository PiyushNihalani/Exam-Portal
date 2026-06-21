package com.examportal.auth.security;

import com.examportal.domain.AppUser;
import lombok.Getter;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.Collection;
import java.util.List;

@Getter
public class UserPrincipal implements UserDetails {

    private final Long id;
    private final String uuid;
    private final String email;
    private final String password;
    private final String name;
    private final Collection<? extends GrantedAuthority> authorities;

    public UserPrincipal(AppUser user) {
        this.id          = user.getId();
        this.uuid        = user.getUuid();
        this.email       = user.getEmail();
        this.password    = user.getPassword();
        this.name        = user.getName();
        this.authorities = List.of(new SimpleGrantedAuthority("ROLE_" + user.getRole().name()));
    }

    @Override public String getUsername()                        { return email; }
    @Override public boolean isAccountNonExpired()               { return true; }
    @Override public boolean isAccountNonLocked()                { return true; }
    @Override public boolean isCredentialsNonExpired()           { return true; }
    @Override public boolean isEnabled()                         { return true; }
}
