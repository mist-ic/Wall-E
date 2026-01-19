package com.example.walle;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableAsync;

@SpringBootApplication
@EnableAsync
public class WalleApplication {
    public static void main(String[] args) {
        SpringApplication.run(WalleApplication.class, args);
    }
}
