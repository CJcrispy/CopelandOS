package com.copelandos.auth.service;

import com.copelandos.config.properties.CopelandOsProperties;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
public class PasswordPolicyService {

    private final CopelandOsProperties.PasswordPolicyProperties policy;

    public PasswordPolicyService(CopelandOsProperties copelandOsProperties) {
        this.policy = copelandOsProperties.security().passwordPolicy();
    }

    public Optional<String> validate(String password) {
        if (password == null || password.length() < policy.minLength()) {
            return Optional.of("Password must be at least " + policy.minLength() + " characters");
        }
        if (policy.requireUppercase() && !password.chars().anyMatch(Character::isUpperCase)) {
            return Optional.of("Password must contain at least one uppercase letter");
        }
        if (policy.requireLowercase() && !password.chars().anyMatch(Character::isLowerCase)) {
            return Optional.of("Password must contain at least one lowercase letter");
        }
        if (policy.requireDigit() && !password.chars().anyMatch(Character::isDigit)) {
            return Optional.of("Password must contain at least one number");
        }
        if (policy.requireSpecialCharacter() && !containsSpecialCharacter(password)) {
            return Optional.of("Password must contain at least one special character");
        }
        return Optional.empty();
    }

    public void assertValid(String password) {
        validate(password).ifPresent(message -> {
            throw new IllegalArgumentException(message);
        });
    }

    private boolean containsSpecialCharacter(String password) {
        for (char character : password.toCharArray()) {
            if (!Character.isLetterOrDigit(character)) {
                return true;
            }
        }
        return false;
    }
}
