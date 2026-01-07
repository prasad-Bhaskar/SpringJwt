package com.example.auth_api.config;

import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Configuration;

import com.example.auth_api.service.RoleService;

import lombok.AllArgsConstructor;

@Configuration
@AllArgsConstructor
public class DataInitializer implements CommandLineRunner {
    private final RoleService roleService;

    @Override
    public void run(String... args) throws Exception {
        roleService.initializeRoles();
    }
}
