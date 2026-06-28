package com.copelandos.config;

import com.copelandos.config.properties.CopelandOsProperties;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Configuration;

@Configuration
@EnableConfigurationProperties(CopelandOsProperties.class)
public class CopelandOsPropertiesConfiguration {
}
