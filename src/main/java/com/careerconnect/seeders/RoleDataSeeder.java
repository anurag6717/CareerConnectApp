package com.careerconnect.seeders;


import com.careerconnect.dto.CreateRoleDto;
import com.careerconnect.entities.Role;
import com.careerconnect.enums.RoleType;
import com.careerconnect.repositories.RoleRepository;
import com.careerconnect.service.RoleService;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.util.Optional;

@Component
@RequiredArgsConstructor
public class RoleDataSeeder implements CommandLineRunner {

    private final RoleRepository roleRepository;
    private final RoleService roleService;

    @Override
    public void run(String... args) throws Exception {
        for (RoleType roleType : RoleType.values()) {
            Optional<Role> role = roleRepository.findByNameAndIsActiveTrue(roleType);
            if (role.isEmpty()) {
                CreateRoleDto createRoleDto = new CreateRoleDto();
                createRoleDto.setName(roleType.name());
                roleService.create(createRoleDto);
            }
        }
    }
}
