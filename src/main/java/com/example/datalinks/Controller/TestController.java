package com.example.datalinks.Controller;

import com.example.datalinks.Services.TestService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class TestController {

    @Autowired
    private TestService testService;

    @GetMapping("/test-connection")
    public String testConnection() {
        testService.testConnection();
        return "Connection test executed. Check the logs for results.";
    }
}