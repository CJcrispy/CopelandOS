package com.copelandos.users.service;

import com.copelandos.auth.service.PasswordPolicyService;
import com.copelandos.auth.service.RefreshTokenService;
import com.copelandos.common.audit.AuditService;
import com.copelandos.common.dto.PageResponse;
import com.copelandos.common.exception.ResourceNotFoundException;
import com.copelandos.security.UserPrincipal;
import com.copelandos.users.dto.UserCreateRequest;
import com.copelandos.users.dto.UserResponse;
import com.copelandos.users.dto.UserUpdateRequest;
import com.copelandos.users.entity.Role;
import com.copelandos.users.entity.User;
import com.copelandos.users.mapper.UserMapper;
import com.copelandos.users.repository.RoleRepository;
import com.copelandos.users.repository.UserRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashSet;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
public class UserService {

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final UserMapper userMapper;
    private final PasswordEncoder passwordEncoder;
    private final RefreshTokenService refreshTokenService;
    private final PasswordPolicyService passwordPolicyService;
    private final AuditService auditService;

    public UserService(
            UserRepository userRepository,
            RoleRepository roleRepository,
            UserMapper userMapper,
            PasswordEncoder passwordEncoder,
            RefreshTokenService refreshTokenService,
            PasswordPolicyService passwordPolicyService,
            AuditService auditService
    ) {
        this.userRepository = userRepository;
        this.roleRepository = roleRepository;
        this.userMapper = userMapper;
        this.passwordEncoder = passwordEncoder;
        this.refreshTokenService = refreshTokenService;
        this.passwordPolicyService = passwordPolicyService;
        this.auditService = auditService;
    }

    @Transactional(readOnly = true)
    public PageResponse<UserResponse> list(Pageable pageable) {
        Page<User> page = userRepository.findAll(pageable);
        return PageResponse.from(page.map(userMapper::toResponse));
    }

    @Transactional(readOnly = true)
    public UserResponse getById(UUID id) {
        return userMapper.toResponse(findUserOrThrow(id));
    }

    @Transactional(readOnly = true)
    public UserResponse getCurrentUser(UserPrincipal principal) {
        return getById(principal.getId());
    }

    @Transactional
    public UserResponse create(UserCreateRequest request, UserPrincipal actor) {
        if (userRepository.existsByUsername(request.username())) {
            throw new IllegalArgumentException("Username already exists");
        }
        if (userRepository.existsByEmail(request.email())) {
            throw new IllegalArgumentException("Email already exists");
        }

        Set<String> roleNames = request.roles() != null && !request.roles().isEmpty()
                ? request.roles()
                : Set.of(Role.MEMBER);
        assertAssignableRoles(roleNames);

        User user = new User();
        user.setUsername(request.username().trim());
        user.setEmail(request.email().trim());
        user.setDisplayName(request.displayName().trim());
        user.setPasswordHash(passwordEncoder.encode(request.password()));
        user.setEnabled(request.enabled() == null || request.enabled());
        user.setMustChangePassword(true);
        user.setRoles(resolveRoles(roleNames));

        User saved = userRepository.save(user);
        auditService.userCreated(actor.getId(), saved.getId(), saved.getUsername());
        auditService.ownerAction(
                actor.getId(),
                "create_user",
                "user",
                saved.getId().toString(),
                "username=" + saved.getUsername()
        );
        return userMapper.toResponse(saved);
    }

    @Transactional
    public UserResponse update(UUID id, UserUpdateRequest request, UserPrincipal actor) {
        User user = findUserOrThrow(id);
        Set<String> previousRoles = user.getRoles().stream()
                .map(Role::getName)
                .collect(Collectors.toSet());

        if (request.email() != null) {
            String email = request.email().trim();
            if (!email.equalsIgnoreCase(user.getEmail()) && userRepository.existsByEmail(email)) {
                throw new IllegalArgumentException("Email already exists");
            }
            user.setEmail(email);
        }
        if (request.displayName() != null) {
            user.setDisplayName(request.displayName().trim());
        }
        if (request.password() != null) {
            passwordPolicyService.assertValid(request.password());
            user.setPasswordHash(passwordEncoder.encode(request.password()));
            user.setMustChangePassword(true);
            invalidateUserTokens(user);
        }
        if (request.enabled() != null) {
            user.setEnabled(request.enabled());
        }
        if (request.roles() != null) {
            assertAssignableRoles(request.roles());
            assertOwnerRolePreserved(user, request.roles());
            user.setRoles(resolveRoles(request.roles()));
        }

        User saved = userRepository.save(user);

        if (request.password() != null) {
            auditService.passwordChanged(actor.getId(), saved.getId(), saved.getUsername(), false);
        }
        if (request.roles() != null) {
            Set<String> newRoles = saved.getRoles().stream()
                    .map(Role::getName)
                    .collect(Collectors.toSet());
            if (!previousRoles.equals(newRoles)) {
                auditService.rolesChanged(actor.getId(), saved.getId(), saved.getUsername(), previousRoles, newRoles);
            }
        }

        auditService.ownerAction(
                actor.getId(),
                "update_user",
                "user",
                saved.getId().toString(),
                buildUpdateDetail(request)
        );
        return userMapper.toResponse(saved);
    }

    @Transactional
    public void delete(UUID id, UserPrincipal actor) {
        User user = findUserOrThrow(id);

        if (user.getId().equals(actor.getId())) {
            throw new IllegalArgumentException("You cannot delete your own account");
        }

        if (user.getRoles().stream().anyMatch(role -> Role.OWNER.equals(role.getName()))
                && roleRepository.countUsersByRoleName(Role.OWNER) <= 1) {
            throw new IllegalArgumentException("Cannot delete the last OWNER account");
        }

        userRepository.delete(user);
        auditService.userDeleted(actor.getId(), user.getId(), user.getUsername());
        auditService.ownerAction(
                actor.getId(),
                "delete_user",
                "user",
                user.getId().toString(),
                "username=" + user.getUsername()
        );
    }

    private User findUserOrThrow(UUID id) {
        return userRepository.findByIdWithRolesAndPermissions(id)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
    }

    private Set<Role> resolveRoles(Set<String> roleNames) {
        Set<Role> roles = new HashSet<>();
        for (String roleName : roleNames) {
            roles.add(roleRepository.findByName(roleName)
                    .orElseThrow(() -> new IllegalArgumentException("Unknown role: " + roleName)));
        }
        return roles;
    }

    private void invalidateUserTokens(User user) {
        user.setTokenVersion(user.getTokenVersion() + 1);
        refreshTokenService.revokeAllForUser(user.getId());
    }

    private String buildUpdateDetail(UserUpdateRequest request) {
        StringBuilder detail = new StringBuilder();
        if (request.email() != null) {
            detail.append("email ");
        }
        if (request.displayName() != null) {
            detail.append("displayName ");
        }
        if (request.password() != null) {
            detail.append("password ");
        }
        if (request.enabled() != null) {
            detail.append("enabled ");
        }
        if (request.roles() != null) {
            detail.append("roles ");
        }
        return detail.isEmpty() ? "no-op" : detail.toString().trim();
    }

    private void assertAssignableRoles(Set<String> roleNames) {
        if (roleNames.contains(Role.OWNER)) {
            throw new AccessDeniedException("OWNER role cannot be assigned via the API");
        }
        for (String roleName : roleNames) {
            if (!Role.MEMBER.equals(roleName) && !Role.GUEST.equals(roleName)) {
                throw new IllegalArgumentException("Unsupported role: " + roleName);
            }
        }
    }

    private void assertOwnerRolePreserved(User user, Set<String> newRoleNames) {
        boolean currentlyOwner = user.getRoles().stream()
                .anyMatch(role -> Role.OWNER.equals(role.getName()));
        if (currentlyOwner && !newRoleNames.contains(Role.OWNER)) {
            if (roleRepository.countUsersByRoleName(Role.OWNER) <= 1) {
                throw new IllegalArgumentException("Cannot remove OWNER role from the last OWNER account");
            }
        }
    }
}
