package com.careerconnect.service;
import com.careerconnect.dto.UpdateUserDto;
import org.springframework.core.io.Resource;
import com.careerconnect.dto.CreateUserDto;
import com.careerconnect.dto.UserResponseDto;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.web.multipart.MultipartFile;

import java.io.FileNotFoundException;
import java.io.IOException;
import java.net.MalformedURLException;

public interface UserService {
    UserResponseDto create(CreateUserDto createUserDto);
    String uploadProfilePicture(MultipartFile file, Long userId) throws IOException;
    UserResponseDto update(UpdateUserDto createUserDto);
    Page<UserResponseDto> getAllRecruiters(Pageable pageable);
    void delete(Long id);
    void delete();
    UserResponseDto updateById(Long id, CreateUserDto createUserDto);
    Page<UserResponseDto> getAllCandidates(Pageable pageable);
    Resource getProfilePicture(Long userId) throws FileNotFoundException, MalformedURLException;
}
