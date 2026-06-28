package com.copelandos.config;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.boot.info.BuildProperties;
import org.springframework.context.event.ContextClosedEvent;
import org.springframework.context.event.EventListener;
import org.springframework.core.env.Environment;
import org.springframework.stereotype.Component;

import java.util.Optional;

/**
 * Logs application lifecycle events in a structured, grep-friendly format.
 */
@Component
public class ApplicationLifecycleLogger {

    private static final Logger log = LoggerFactory.getLogger(ApplicationLifecycleLogger.class);

    private final Environment environment;
    private final Optional<BuildProperties> buildProperties;

    public ApplicationLifecycleLogger(Environment environment, Optional<BuildProperties> buildProperties) {
        this.environment = environment;
        this.buildProperties = buildProperties;
    }

    @EventListener(ApplicationReadyEvent.class)
    public void onApplicationReady() {
        String version = buildProperties.map(BuildProperties::getVersion).orElse("unknown");
        log.info(
                "event=application_startup application={} version={} profiles={} javaVersion={}",
                environment.getProperty("spring.application.name"),
                version,
                String.join(",", environment.getActiveProfiles()),
                System.getProperty("java.version")
        );
    }

    @EventListener(ContextClosedEvent.class)
    public void onContextClosed() {
        log.info(
                "event=application_shutdown application={}",
                environment.getProperty("spring.application.name")
        );
    }
}
