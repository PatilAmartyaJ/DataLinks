package com.example.datalinks;

import com.example.datalinks.Services.TestService;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;

@SpringBootApplication
public class DataLinksApplication {

    public static void main(String[] args) {
        SpringApplication.run(DataLinksApplication.class, args);
    }

    @Bean
    public CommandLineRunner run(TestService testService) {
        return args -> {
            testService.testConnection();
        };
    }
}
