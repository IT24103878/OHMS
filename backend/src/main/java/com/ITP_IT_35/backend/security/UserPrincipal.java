package com.ITP_IT_35.backend.security;

import lombok.Builder;
import lombok.Getter;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.Collection;
import java.util.List;
import java.util.UUID;

/**
 * Holds the authenticated user's identity extracted from the Supabase JWT.
 * Placed in the SecurityContext for every authenticated request.
 */
@Getter
@Builder
public class UserPrincipal implements UserDetails {

    private final UUID supabaseUid;   // JWT "sub" claim
    private final String email;       // JWT "email" claim
    private final String role;        // ROLE_DOCTOR | ROLE_PATIENT | ROLE_STAFF | ROLE_ADMIN

    /** Local DB UUID of the matched doctor / patient / staff row */
    private final UUID localId;

    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return List.of(new SimpleGrantedAuthority(role));
    }

    @Override
    public String getPassword() { return null; }

    @Override
    public String getUsername() { return email; }

    @Override
    public boolean isAccountNonExpired()  { return true; }

    @Override
    public boolean isAccountNonLocked()   { return true; }

    @Override
    public boolean isCredentialsNonExpired() { return true; }

    @Override
    public boolean isEnabled() { return true; }
}
