package com.copelandos.config;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.env.EnvironmentPostProcessor;
import org.springframework.core.env.ConfigurableEnvironment;
import org.springframework.core.env.MapPropertySource;
import org.springframework.util.StringUtils;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Bridges ECS/task-definition environment variables ({@code OWNER_*}) into
 * {@code copelandos.owner.*} Spring properties before {@code @ConfigurationProperties} binding.
 * <p>
 * application-prod.yml uses placeholders such as {@code ${OWNER_USERNAME:}}, but binding can
 * still miss raw OS environment variables depending on property source ordering. This processor
 * ensures {@code OWNER_USERNAME}, {@code OWNER_PASSWORD}, and {@code OWNER_BOOTSTRAP_ENABLED}
 * are always visible as {@code copelandos.owner.*} properties when set.
 */
public class OwnerBootstrapEnvironmentPostProcessor implements EnvironmentPostProcessor {

    static final String PROPERTY_SOURCE_NAME = "ownerBootstrapEnvBridge";

    private static final String OWNER_PREFIX = "copelandos.owner.";

    @Override
    public void postProcessEnvironment(ConfigurableEnvironment environment, SpringApplication application) {
        Map<String, Object> bridged = new LinkedHashMap<>();
        bridgeIfMissing(environment, bridged, "bootstrap-enabled", "OWNER_BOOTSTRAP_ENABLED");
        bridgeIfMissing(environment, bridged, "username", "OWNER_USERNAME");
        bridgeIfMissing(environment, bridged, "password", "OWNER_PASSWORD");
        bridgeIfMissing(environment, bridged, "email", "OWNER_EMAIL");
        bridgeIfMissing(environment, bridged, "display-name", "OWNER_DISPLAY_NAME");
        bridgeIfMissing(environment, bridged, "password", "OWNER_INITIAL_PASSWORD");

        if (!bridged.isEmpty()) {
            environment.getPropertySources().addFirst(new MapPropertySource(PROPERTY_SOURCE_NAME, bridged));
        }
    }

    private static void bridgeIfMissing(
            ConfigurableEnvironment environment,
            Map<String, Object> bridged,
            String propertySuffix,
            String environmentVariable
    ) {
        String propertyKey = OWNER_PREFIX + propertySuffix;
        if (StringUtils.hasText(environment.getProperty(propertyKey))) {
            return;
        }
        String value = environment.getProperty(environmentVariable);
        if (StringUtils.hasText(value)) {
            bridged.put(propertyKey, value.trim());
        }
    }
}
