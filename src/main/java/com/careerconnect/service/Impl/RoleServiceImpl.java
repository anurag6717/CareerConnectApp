package com.careerconnect.service.Impl;

import com.careerconnect.dto.CreateRoleDto;
import com.careerconnect.dto.RoleResponseDto;
import com.careerconnect.entities.Role;
import com.careerconnect.repositories.RoleRepository;
import com.careerconnect.service.RoleService;
import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Service;

import java.util.NoSuchElementException;

@Service
public class RoleServiceImpl implements RoleService {

    private final RoleRepository roleRepository;
    private final ModelMapper modelMapper;

    public RoleServiceImpl(RoleRepository roleRepository, ModelMapper modelMapper) {
        this.roleRepository = roleRepository;
        this.modelMapper = modelMapper;
    }

    public void create(CreateRoleDto createRoleDto) {
        Role role = modelMapper.map(createRoleDto, Role.class);
        role.setIsActive(true);
        roleRepository.save(role);
    }
}
