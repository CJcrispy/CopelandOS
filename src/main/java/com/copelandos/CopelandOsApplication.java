package com.copelandos;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;

@SpringBootApplication
@EnableJpaAuditing
public class CopelandOsApplication {

    public static void main(String[] args) {
        SpringApplication.run(CopelandOsApplication.class, args);
    }
}
