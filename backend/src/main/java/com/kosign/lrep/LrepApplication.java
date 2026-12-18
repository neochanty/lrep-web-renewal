package com.kosign.lrep;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/** Entry point of the lrep renewal backend (ADR-001). Listens on 127.0.0.1 only. */
@SpringBootApplication
public class LrepApplication {

    public static void main(String[] args) {
        SpringApplication.run(LrepApplication.class, args);
    }
}
