package com.clean.code.architecture;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;
import org.springframework.data.r2dbc.config.EnableR2dbcAuditing;
import org.springframework.data.r2dbc.repository.config.EnableR2dbcRepositories;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableR2dbcRepositories
@EnableR2dbcAuditing
@EnableScheduling
@ConfigurationPropertiesScan
public class CleanCodeArchitectureApplication {

    public static void main(String[] args) {
        SpringApplication.run(CleanCodeArchitectureApplication.class, args);
    }
}
