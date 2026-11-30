package org.example.evbackend;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;

@SpringBootApplication
@ConfigurationPropertiesScan
public class  EvBackendApplication {

    public static void main(String[] args) {
        SpringApplication.run(EvBackendApplication.class, args);
    }

}
