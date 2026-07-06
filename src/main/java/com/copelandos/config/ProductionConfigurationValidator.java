package com.copelandos.config;

import com.copelandos.auth.service.PasswordPolicyService;
import com.copelandos.config.properties.CopelandOsProperties;
import org.springframework.context.annotation.Profile;
import org.springframework.core.env.Environment;
import org.springframework.stereotype.Component;

/**
 * Fails fast at startup when required production secrets or settings are missing.
 */
@Component
@Profile("prod")
public class ProductionConfigurationValidator {

    public ProductionConfigurationValidator(
            CopelandOsProperties properties,
            Environment environment,
            PasswordPolicyService passwordPolicyService
    ) {
        ProductionEnvironmentValidator.validate(environment, properties, passwordPolicyService);
    }
}
