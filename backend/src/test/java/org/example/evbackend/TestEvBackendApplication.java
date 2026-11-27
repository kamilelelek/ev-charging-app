package org.example.evbackend;

import org.springframework.boot.SpringApplication;

public class TestEvBackendApplication {

    public static void main(String[] args) {
        SpringApplication.from(EvBackendApplication::main).with(TestcontainersConfiguration.class).run(args);
    }

}
