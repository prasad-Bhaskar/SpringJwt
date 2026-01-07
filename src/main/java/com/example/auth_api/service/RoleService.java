package com.example.auth_api.service;

import com.example.auth_api.entity.Role;
import com.example.auth_api.entity.enums.RoleType;

public interface RoleService {

    Role getRole(RoleType roleType);

    void initializeRoles();
}
