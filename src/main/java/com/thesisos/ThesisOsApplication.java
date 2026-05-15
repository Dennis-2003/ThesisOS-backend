package com.thesisos;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.retry.annotation.EnableRetry;

@SpringBootApplication
@EnableRetry
public class ThesisOsApplication {

    public static void main(String[] args) {
        SpringApplication.run(ThesisOsApplication.class, args);
    }
}
