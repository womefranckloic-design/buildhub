package com.buildhub.backend;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;

@SpringBootApplication
@ConfigurationPropertiesScan
public class BuildhubBackendApplication {

    public static void main(String[] args) {
        SpringApplication.run(BuildhubBackendApplication.class, args);
    }

}
