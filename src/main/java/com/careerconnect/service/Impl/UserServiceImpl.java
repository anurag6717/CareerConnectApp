package com.careerconnect.service.Impl;

import com.careerconnect.dto.RoleResponseDto;
import com.careerconnect.dto.UpdateUserDto;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import com.careerconnect.dto.CreateUserDto;
import com.careerconnect.dto.UserResponseDto;
import com.careerconnect.entities.Role;
import com.careerconnect.entities.User;
import com.careerconnect.enums.RoleType;
import com.careerconnect.exception.DataNotFoundException;
import com.careerconnect.repositories.RoleRepository;
import com.careerconnect.repositories.UserRepository;
import com.careerconnect.security.services.UserDetailsImpl;
import com.careerconnect.service.UserService;

import lombok.RequiredArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.IOException;
import java.net.MalformedURLException;
import java.nio.file.Path;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@RequiredArgsConstructor
@Service
public class UserServiceImpl implements UserService {
    private final ModelMapper modelMapper;
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final RoleRepository roleRepository;

    private final String UPLOAD_DIR = "uploads/ProfilePics/";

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

        if (createUserDto.getRole() == null || createUserDto.getRole().isEmpty()) {
            createUserDto.setRole(List.of(RoleType.CANDIDATE.name()));
        }

        List<Role> roles = roleRepository.findAllByNameInAndIsActiveTrue(createUserDto.getRole());
        user.setUserRoles(roles);

        User userCreated = userRepository.save(user);
        return modelMapper.map(userCreated, UserResponseDto.class);
    }

    @Override
    public String uploadProfilePicture(MultipartFile file, Long userId) throws IOException {

        Long loggedInUserId = ((UserDetailsImpl) SecurityContextHolder.getContext()
                .getAuthentication().getPrincipal()).getId();

        if (!loggedInUserId.equals(userId)) {
            throw new AccessDeniedException("You can only update your own profile picture");
        }
        User user = userRepository.findByIdAndIsActiveTrue(userId)
                .orElseThrow(() -> new BadCredentialsException("User not found with id: " + userId));

        if (user.getProfilePicture() != null) {
            File oldFile = new File(UPLOAD_DIR + user.getProfilePicture());
            if (oldFile.exists()) oldFile.delete();
        }

        String fileName = UUID.randomUUID() + "_" + file.getOriginalFilename();
        File dir = new File(UPLOAD_DIR);
        if (!dir.exists()) dir.mkdirs();

        File newFile = new File(UPLOAD_DIR + fileName);
        try (FileOutputStream fos = new FileOutputStream(newFile)) {
            fos.write(file.getBytes());
        }

        user.setProfilePicture(fileName);
        userRepository.save(user);

        return fileName;
    }

    @Override
    public Resource getProfilePicture(Long userId) throws FileNotFoundException, MalformedURLException {
        User user = userRepository.findByIdAndIsActiveTrue(userId)
                .orElseThrow(() -> new FileNotFoundException("User not found with id: " + userId));

        UserDetailsImpl loggedInUser = (UserDetailsImpl) SecurityContextHolder.getContext()
                .getAuthentication().getPrincipal();

        Long loggedInUserId = loggedInUser.getId();
        boolean isAdminOrRecruiter = SecurityContextHolder.getContext().getAuthentication().getAuthorities()
                .stream()
                .anyMatch(auth -> auth.getAuthority().equals("ROLE_ADMIN") || auth.getAuthority().equals("ROLE_RECRUITER"));


        if (!loggedInUserId.equals(userId) && !isAdminOrRecruiter) {
            throw new AccessDeniedException("You can only see your own profile picture");
        }

        String fileName = user.getProfilePicture();
        if (fileName == null) {
            throw new FileNotFoundException("Profile picture not set for user: " + userId);
        }

        File file = new File(UPLOAD_DIR + fileName);
        if (!file.exists()) {
            throw new FileNotFoundException("Profile picture file not found: " + fileName);
        }

        Path path = file.toPath();
        return new UrlResource(path.toUri());
    }


    @Override
    public UserResponseDto update(UpdateUserDto createUserDto) {
        UserDetailsImpl loggedInUser = (UserDetailsImpl) SecurityContextHolder
                .getContext().getAuthentication().getPrincipal();

        User user = userRepository.findByIdAndIsActiveTrue(loggedInUser.getId())
                .orElseThrow(() -> new DataNotFoundException("User not found"));

        modelMapper.map(createUserDto, user);
        if (user.getPassword() != null) {
            user.setPassword(passwordEncoder.encode(user.getPassword()));
        }

        user = userRepository.save(user);

        return modelMapper.map(user, UserResponseDto.class);
    }

    @Override
    public Page<UserResponseDto> getAllRecruiters(Pageable pageable) {
        List<Role> roles = roleRepository.findAllByNameInAndIsActiveTrue(List.of(RoleType.RECRUITER.name()));
        Page<UserResponseDto> users = userRepository.findByUserRolesIn(roles, pageable)
                .map(u -> {
                    UserResponseDto dto = new UserResponseDto();
                    dto.setId(u.getId());
                    dto.setFirstName(u.getFirstName());
                    dto.setLastName(u.getLastName());
                    dto.setEmail(u.getEmail());
                    dto.setMobileNo(u.getMobileNo());
                    dto.setProfilePicture(u.getProfilePicture());
                    dto.setUserRoles(
                            u.getUserRoles().stream()
                                    .map(r -> modelMapper.map(r, RoleResponseDto.class))
                                    .toList()
                    );
                    return dto;
                });
        return users;
    }

    public void delete(Long id) {

        User user = userRepository.findByIdAndIsActiveTrue(id)
                .orElseThrow(() -> new DataNotFoundException("User not found"));
        if (user.getUserRoles().stream().noneMatch(r -> r.getName().equals("ADMIN"))) {
            userRepository.deActive(id);
        } else {
            throw new IllegalArgumentException("You cannot have access to delete this user");
        }
    }

    public void delete() {
        UserDetailsImpl me = (UserDetailsImpl) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        User user = userRepository.findByIdAndIsActiveTrue(me.getId())
                .orElseThrow(() -> new DataNotFoundException("User not found"));
        userRepository.deActive(user.getId());
    }

    @Transactional
    public UserResponseDto updateById(Long id, CreateUserDto updateCreateUserDto) {
        User user = userRepository.findByIdAndIsActiveTrue(id)
                .orElseThrow(() -> new DataNotFoundException("User not found"));

        boolean isRecruiter = user.getUserRoles().stream()
                .anyMatch(role -> "RECRUITER".equalsIgnoreCase(role.getName().toString()));

        if (!isRecruiter) {
            throw new BadCredentialsException("Cannot update: user is not a recruiter");
        }

        modelMapper.map(updateCreateUserDto, user);

        if (user.getPassword() != null) {
            user.setPassword(passwordEncoder.encode(user.getPassword()));
        }
        User save = userRepository.save(user);
        return modelMapper.map(save, UserResponseDto.class);
    }

    @Override
    public Page<UserResponseDto> getAllCandidates(Pageable pageable) {
        List<Role> roles = roleRepository.findAllByNameInAndIsActiveTrue(List.of(RoleType.CANDIDATE.name()));
        Page<UserResponseDto> users = userRepository.findByUserRolesIn(roles, pageable)
                .map(u -> {
                    UserResponseDto dto = new UserResponseDto();
                    dto.setId(u.getId());
                    dto.setFirstName(u.getFirstName());
                    dto.setLastName(u.getLastName());
                    dto.setEmail(u.getEmail());
                    dto.setMobileNo(u.getMobileNo());
                    dto.setProfilePicture(u.getProfilePicture());
                    dto.setUserRoles(
                            u.getUserRoles().stream()
                                    .map(r -> modelMapper.map(r, RoleResponseDto.class))
                                    .toList()
                    );
                    return dto;
                });
        return users;
    }

}


