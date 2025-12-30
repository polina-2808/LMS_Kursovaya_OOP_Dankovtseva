package com.example.demo;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication(scanBasePackages = {
        "com.example.demo",
        "com.example.demo.lms",
        "com.example.demo.lms.controller",
        "com.example.demo.lms.controller.web",
        "com.example.demo.lms.service",
        "com.example.demo.lms.repository",
        "com.example.demo.lms.entity"
})
public class Lb7Application {
    public static void main(String[] args) {
        SpringApplication.run(Lb7Application.class, args);
    }
}
