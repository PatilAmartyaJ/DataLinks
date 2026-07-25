package com.example.datalinks;

import com.example.datalinks.Services.CountryService;
import com.example.datalinks.Services.SourceService;
import com.example.datalinks.Services.TestService;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Profile;

@SpringBootApplication

public class DataLinksApplication {

    public static void main(String[] args) {
        args = new String[]{"WikiNodes"};
        SpringApplication.run(DataLinksApplication.class, args);
    }

    @Bean
    public CommandLineRunner run(TestService testService, DataInitializer dt) {
        return args -> {
            testService.testConnection();

            dt.run(args);

        };
    }


}
