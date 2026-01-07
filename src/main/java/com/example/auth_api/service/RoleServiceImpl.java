package com.example.auth_api.service;

import org.springframework.stereotype.Service;

import com.example.auth_api.entity.Role;
import com.example.auth_api.entity.enums.RoleType;
import com.example.auth_api.repository.RoleRepository;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class RoleServiceImpl implements RoleService {

    private final RoleRepository roleRepository;

    @Override
    public Role getRole(RoleType roleType) {
        return roleRepository.findByName(roleType)
                .orElseThrow(() -> new RuntimeException("Role not found: " + roleType));
    }

    /**
     * Call once on application startup
     */
    @Override
    @Transactional
    public void initializeRoles() {
        for (RoleType roleType : RoleType.values()) {
            roleRepository.findByName(roleType)
                    .orElseGet(() -> {
                        Role role = new Role();
                        role.setName(roleType);
                        return roleRepository.save(role);
                    });
        }
    }

}
