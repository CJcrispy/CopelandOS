package com.copelandos.config;

import com.copelandos.config.properties.CopelandOsProperties;
import org.springframework.core.env.Environment;
import org.springframework.util.StringUtils;

/**
 * Resolves effective OWNER bootstrap settings from ECS environment variables and Spring properties.
 */
final class OwnerBootstrapSettingsResolver {

    private OwnerBootstrapSettingsResolver() {
    }

    static ResolvedOwnerBootstrapSettings resolve(Environment environment, CopelandOsProperties properties) {
        CopelandOsProperties.OwnerProperties owner = properties.owner();
        return new ResolvedOwnerBootstrapSettings(
                resolveBootstrapEnabled(environment, owner),
                resolveText(environment, "OWNER_USERNAME", "copelandos.owner.username", owner.username()),
                resolveText(environment, "OWNER_EMAIL", "copelandos.owner.email", owner.email()),
                resolveText(environment, "OWNER_DISPLAY_NAME", "copelandos.owner.display-name", owner.displayName()),
                resolvePassword(environment, owner.password())
        );
    }

    private static boolean resolveBootstrapEnabled(
            Environment environment,
            CopelandOsProperties.OwnerProperties owner
    ) {
        if (environment.containsProperty("OWNER_BOOTSTRAP_ENABLED")) {
            return environment.getProperty("OWNER_BOOTSTRAP_ENABLED", Boolean.class, false);
        }
        if (environment.containsProperty("copelandos.owner.bootstrap-enabled")) {
            return environment.getProperty("copelandos.owner.bootstrap-enabled", Boolean.class, false);
        }
        return owner.bootstrapEnabled();
    }

    private static String resolvePassword(Environment environment, String propertiesFallback) {
        String password = resolveText(environment, "OWNER_PASSWORD", "copelandos.owner.password", propertiesFallback);
        if (StringUtils.hasText(password)) {
            return password;
        }
        return firstNonBlank(
                environment.getProperty("OWNER_INITIAL_PASSWORD"),
                environment.getProperty("copelandos.owner.password")
        );
    }

    private static String resolveText(
            Environment environment,
            String environmentVariable,
            String propertyKey,
            String propertiesFallback
    ) {
        String fromEnvironment = environment.getProperty(environmentVariable);
        if (StringUtils.hasText(fromEnvironment)) {
            return fromEnvironment.trim();
        }
        String fromProperty = environment.getProperty(propertyKey);
        if (StringUtils.hasText(fromProperty)) {
            return fromProperty.trim();
        }
        return StringUtils.hasText(propertiesFallback) ? propertiesFallback.trim() : null;
    }

    private static String firstNonBlank(String... values) {
        for (String value : values) {
            if (StringUtils.hasText(value)) {
                return value.trim();
            }
        }
        return null;
    }

    record ResolvedOwnerBootstrapSettings(
            boolean bootstrapEnabled,
            String username,
            String email,
            String displayName,
            String password
    ) {
    }
}
