package com.copelandos.auth.validation;

import com.copelandos.auth.service.PasswordPolicyService;
import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;
import org.springframework.stereotype.Component;

@Component
public class PasswordPolicyValidator implements ConstraintValidator<ValidPassword, String> {

    private final PasswordPolicyService passwordPolicyService;

    public PasswordPolicyValidator(PasswordPolicyService passwordPolicyService) {
        this.passwordPolicyService = passwordPolicyService;
    }

    @Override
    public boolean isValid(String password, ConstraintValidatorContext context) {
        if (password == null) {
            return true;
        }
        return passwordPolicyService.validate(password)
                .map(violation -> {
                    context.disableDefaultConstraintViolation();
                    context.buildConstraintViolationWithTemplate(violation).addConstraintViolation();
                    return false;
                })
                .orElse(true);
    }
}
