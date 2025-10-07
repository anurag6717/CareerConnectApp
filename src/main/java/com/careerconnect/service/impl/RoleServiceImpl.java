package com.careerconnect.service.impl;

import com.careerconnect.dto.CreateRoleDto;
import com.careerconnect.entities.Role;
import com.careerconnect.repositories.RoleRepository;
import com.careerconnect.service.RoleService;
import lombok.RequiredArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class RoleServiceImpl implements RoleService {

    private final RoleRepository roleRepository;
    private final ModelMapper modelMapper;

    @Override
    public void create(CreateRoleDto createRoleDto) {
        Role role = modelMapper.map(createRoleDto, Role.class);
        role.setIsActive(true);
        roleRepository.save(role);
    }
}
