//package com.careerconnect.seeders;
//
//
//import com.careerconnect.dto.CreateRoleDto;
//import com.careerconnect.entities.Permission;
//import com.careerconnect.entities.Role;
//import com.careerconnect.enums.PermissionType;
//import com.careerconnect.enums.RoleType;
//import com.careerconnect.repositories.PermissionRepository;
//import com.careerconnect.repositories.RoleRepository;
//import com.careerconnect.service.RoleService;
//import lombok.RequiredArgsConstructor;
//import org.springframework.boot.CommandLineRunner;
//import org.springframework.stereotype.Component;
//
//import java.util.List;
//import java.util.Optional;
//
//@Component
//@RequiredArgsConstructor
//public class RoleDataSeeder implements CommandLineRunner {
//
//    private final RoleRepository roleRepository;
//    private final RoleService roleService;
//    private final PermissionRepository permissionRepository;
//
//    @Override
//    public void run(String... args) throws Exception {
//
//        // --- Seed Roles ---
//        for (RoleType roleType : RoleType.values()) {
//            if (roleRepository.findByNameAndIsActiveTrue(roleType).isEmpty()) {
//                CreateRoleDto createRoleDto = new CreateRoleDto();
//                createRoleDto.setName(roleType.name());
//                roleService.create(createRoleDto);
//            }
//        }
//
//        // --- Seed Permissions efficiently ---
//        // 1. Get all existing permissions at once
//        List<PermissionType> existingPermissions = permissionRepository
//                .findAll()
//                .stream()
//                .filter(Permission::getIsActive)
//                .map(Permission::getName)
//                .toList();
//
//        // 2. Insert only missing permissions
//        for (PermissionType permissionType : PermissionType.values()) {
//            if (!existingPermissions.contains(permissionType)) {
//                Permission newPermission = new Permission();
//                newPermission.setName(permissionType);
//                newPermission.setIsActive(true);
//                permissionRepository.save(newPermission);
//            }
//        }
//    }
//
//}