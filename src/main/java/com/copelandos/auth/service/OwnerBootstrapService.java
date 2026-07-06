package com.copelandos.auth.service;

import com.copelandos.common.audit.AuditService;
import com.copelandos.config.properties.CopelandOsProperties;
import com.copelandos.users.entity.Role;
import com.copelandos.users.entity.User;
import com.copelandos.users.repository.RoleRepository;
import com.copelandos.users.repository.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Set;

/**
 * Creates the initial OWNER account from configuration when none exists.
 */
@Service
public class OwnerBootstrapService implements ApplicationRunner {

    private static final Logger log = LoggerFactory.getLogger(OwnerBootstrapService.class);

    private final CopelandOsProperties copelandOsProperties;
    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final PasswordEncoder passwordEncoder;
    private final PasswordPolicyService passwordPolicyService;
    private final AuditService auditService;

    public OwnerBootstrapService(
            CopelandOsProperties copelandOsProperties,
            UserRepository userRepository,
            RoleRepository roleRepository,
            PasswordEncoder passwordEncoder,
            PasswordPolicyService passwordPolicyService,
            AuditService auditService
    ) {
        this.copelandOsProperties = copelandOsProperties;
        this.userRepository = userRepository;
        this.roleRepository = roleRepository;
        this.passwordEncoder = passwordEncoder;
        this.passwordPolicyService = passwordPolicyService;
        this.auditService = auditService;
    }

    @Override
    @Transactional
    public void run(ApplicationArguments args) {
        CopelandOsProperties.OwnerProperties owner = copelandOsProperties.owner();
        if (!owner.bootstrapEnabled()) {
            log.info("event=owner_bootstrap status=disabled");
            return;
        }

        if (roleRepository.countUsersByRoleName(Role.OWNER) > 0) {
            log.info("event=owner_bootstrap status=skipped reason=owner_exists");
            return;
        }

        Role ownerRole = roleRepository.findByName(Role.OWNER)
                .orElseThrow(() -> new IllegalStateException("OWNER role not found — run Flyway migrations"));

        if (userRepository.existsByUsername(owner.username())) {
            log.warn("event=owner_bootstrap status=skipped reason=username_conflict");
            return;
        }

        passwordPolicyService.assertValid(owner.password());

        User user = new User();
        user.setUsername(owner.username());
        user.setEmail(owner.email());
        user.setDisplayName(owner.displayName());
        user.setPasswordHash(passwordEncoder.encode(owner.password()));
        user.setEnabled(true);
        user.setMustChangePassword(true);
        user.setRoles(Set.of(ownerRole));
        userRepository.save(user);

        auditService.ownerAction(null, "bootstrap_owner", "user", user.getId().toString(), "initial deployment");
        log.info("event=owner_bootstrap status=completed userId={}", user.getId());
    }
}
