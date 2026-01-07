package com.example.auth_api.controller;

import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.GetMapping;

@RestController
public class PublicController {

    @GetMapping("/api/public/hello")
    public String publicHello() {
        return "Hello Public 👋";
    }

}
