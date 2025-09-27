package com.careerconnect.service.Impl;

import com.careerconnect.dto.CreateUserDto;
import com.careerconnect.dto.UserResponseDto;
import com.careerconnect.entities.Role;
import com.careerconnect.entities.User;
import com.careerconnect.repositories.RoleRepository;
import com.careerconnect.repositories.UserRepository;
import com.careerconnect.service.UserService;
import jakarta.persistence.EntityExistsException;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@RequiredArgsConstructor
@Service
public class UserServiceImpl implements UserService {
    private final ModelMapper modelMapper;
    private  final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final RoleRepository roleRepository;

    @Override
    public UserResponseDto create(CreateUserDto createUserDto) {
        User user = modelMapper.map(createUserDto, User.class);

        Optional<User> checkUser = userRepository.findByEmailIgnoreCaseAndIsActiveTrue(user.getEmail());
        if (checkUser.isPresent()) {
            throw new BadCredentialsException("Email already exists");
        }

        if (user.getPassword() != null) {
            user.setPassword(passwordEncoder.encode(user.getPassword()));
        }

        //User role creation
        List<Role> roles = roleRepository.findAllByNameInAndIsActiveTrue(createUserDto.getRole());
        user.setUserRoles(roles);
        User userCreated = userRepository.save(user);

        return modelMapper.map(userCreated, UserResponseDto.class);
    }
}
