package com.clean.code.architecture.security;

import com.clean.code.architecture.common.enums.Role;
import lombok.Builder;
import lombok.Getter;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.Collection;
import java.util.List;
import java.util.UUID;

/**
 * The authenticated principal stored in the reactive SecurityContext.
 * Available via @AuthenticationPrincipal UserPrincipal in controllers.
 */
@Getter
@Builder
public class UserPrincipal implements UserDetails {

    private final UUID userId;
    private final String email;
    private final Role role;
    private final String jti;   // JWT ID — for token revocation checks

    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return List.of(new SimpleGrantedAuthority(role.name()));
    }

    @Override
    public String getPassword() { return null; }

    @Override
    public String getUsername() { return email; }

    @Override
    public boolean isAccountNonExpired() { return true; }

    @Override
    public boolean isAccountNonLocked() { return true; }

    @Override
    public boolean isCredentialsNonExpired() { return true; }

    @Override
    public boolean isEnabled() { return true; }

    public boolean isAdmin() {
        return Role.ROLE_ADMIN.equals(role);
    }

    public boolean isModerator() {
        return Role.ROLE_MODERATOR.equals(role) || isAdmin();
    }
}
