package com.copelandos.security;

import com.copelandos.security.config.SecurityProperties;
import com.copelandos.users.entity.Permission;
import com.copelandos.users.entity.Role;
import com.copelandos.users.entity.User;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.Collection;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * Authenticated principal carrying IAM roles and flattened permission grants.
 */
public class UserPrincipal implements UserDetails {

    private final UUID id;
    private final String username;
    private final String passwordHash;
    private final boolean enabled;
    private final boolean mustChangePassword;
    private final Set<String> roleNames;
    private final Set<String> permissions;
    private final Collection<? extends GrantedAuthority> authorities;

    private UserPrincipal(
            UUID id,
            String username,
            String passwordHash,
            boolean enabled,
            boolean mustChangePassword,
            Set<String> roleNames,
            Set<String> permissions
    ) {
        this.id = id;
        this.username = username;
        this.passwordHash = passwordHash;
        this.enabled = enabled;
        this.mustChangePassword = mustChangePassword;
        this.roleNames = roleNames;
        this.permissions = permissions;
        this.authorities = permissions.stream()
                .map(SimpleGrantedAuthority::new)
                .collect(Collectors.toUnmodifiableSet());
    }

    public static UserPrincipal from(User user) {
        Set<String> roleNames = user.getRoles().stream()
                .map(Role::getName)
                .collect(Collectors.toUnmodifiableSet());

        Set<String> permissions = user.getRoles().stream()
                .flatMap(role -> role.getPermissions().stream())
                .map(Permission::getName)
                .collect(Collectors.toUnmodifiableSet());

        return new UserPrincipal(
                user.getId(),
                user.getUsername(),
                user.getPasswordHash(),
                user.isEnabled(),
                user.isMustChangePassword(),
                roleNames,
                permissions
        );
    }

    public UUID getId() {
        return id;
    }

    public Set<String> getRoleNames() {
        return roleNames;
    }

    public Set<String> getPermissions() {
        return permissions;
    }

    public boolean hasRole(String role) {
        return roleNames.contains(role);
    }

    public boolean hasPermission(String permission) {
        if (permissions.contains("*:*")) {
            return true;
        }
        return permissions.contains(permission);
    }

    public boolean isMustChangePassword() {
        return mustChangePassword;
    }

    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return authorities;
    }

    @Override
    public String getPassword() {
        return passwordHash;
    }

    @Override
    public String getUsername() {
        return username;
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
        return enabled;
    }
}
