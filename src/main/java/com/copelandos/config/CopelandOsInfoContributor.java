package com.copelandos.config;

import org.springframework.boot.SpringBootVersion;
import org.springframework.boot.actuate.info.Info;
import org.springframework.boot.actuate.info.InfoContributor;
import org.springframework.boot.info.BuildProperties;
import org.springframework.core.env.Environment;
import org.springframework.stereotype.Component;

import java.util.Optional;

/**
 * Adds runtime and build metadata to {@code /actuator/info}.
 */
@Component
public class CopelandOsInfoContributor implements InfoContributor {

    private final Optional<BuildProperties> buildProperties;
    private final Environment environment;

    public CopelandOsInfoContributor(Optional<BuildProperties> buildProperties, Environment environment) {
        this.buildProperties = buildProperties;
        this.environment = environment;
    }

    @Override
    public void contribute(Info.Builder builder) {
        builder.withDetail("applicationName", environment.getProperty("spring.application.name", "copeland-os"));
        builder.withDetail("javaVersion", System.getProperty("java.version"));
        builder.withDetail("springBootVersion", SpringBootVersion.getVersion());

        buildProperties.ifPresent(build -> {
            builder.withDetail("version", build.getVersion());
            builder.withDetail("buildTime", build.getTime().toString());
        });
    }
}
