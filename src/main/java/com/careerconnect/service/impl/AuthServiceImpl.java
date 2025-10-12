package com.careerconnect.service.impl;

import com.careerconnect.dto.*;
import com.careerconnect.entities.OtpAuthentication;
import com.careerconnect.entities.User;
import com.careerconnect.enums.TokenType;
import com.careerconnect.exception.DataNotFoundException;
import com.careerconnect.exception.UnauthorizedException;
import com.careerconnect.repositories.OtpAuthenticationRepository;
import com.careerconnect.repositories.UserRepository;
import com.careerconnect.security.jwt.JwtUtils;
import com.careerconnect.security.services.TokenStoreService;
import com.careerconnect.security.services.UserDetailsImpl;
import com.careerconnect.service.AuthService;
import com.careerconnect.service.EmailService;
import com.careerconnect.service.UserService;
import io.jsonwebtoken.JwtException;
import jakarta.persistence.EntityNotFoundException;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.modelmapper.ModelMapper;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import java.time.Instant;
import java.util.*;


@Slf4j
@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {
    private final JwtUtils jwtUtils;
    private final AuthenticationManager authenticationManager;
    private final UserService userService;
    private final UserRepository userRepository;
    private final ModelMapper modelMapper;
    private final TokenStoreService tokenStoreService;
    private final EmailService emailService;
    private final OtpAuthenticationRepository otpAuthenticationRepository;
    private final PasswordEncoder passwordEncoder;



    @Override
    public LoginResponseDto signUp(CreateUserDto createUserDto) {

        UserResponseDto userResponseDto = userService.create(createUserDto);

        UUID jti = UUID.randomUUID();
        String refreshToken = jwtUtils.generateToken(TokenType.REFRESH_TOKEN, userResponseDto.getEmail(), Map.of("id", jti));
        String accessToken = jwtUtils.generateToken(TokenType.ACCESS_TOKEN, userResponseDto.getEmail(), Map.of("id", UUID.randomUUID()));

        User user = userRepository.findByIdAndIsActiveTrue(userResponseDto.getId())
                .orElseThrow(() -> new EntityNotFoundException("User not found"));

        tokenStoreService.storeToken(user.getId().toString(), "ACCESS_TOKEN", accessToken, jwtUtils.getAccessTokenExpiry());
        tokenStoreService.storeToken(user.getId().toString(), "REFRESH_TOKEN", refreshToken, jwtUtils.getRefreshTokenExpiry());

        LoginResponseDto loginResponseDto = new LoginResponseDto();
        loginResponseDto.setRefreshToken(refreshToken);
        loginResponseDto.setAccessToken(accessToken);
        loginResponseDto.setEmail(userResponseDto.getEmail());
        loginResponseDto.setFirstName(userResponseDto.getFirstName());
        loginResponseDto.setLastName(userResponseDto.getLastName());
        loginResponseDto.setRole(userResponseDto.getUserRoles());

        return loginResponseDto;
    }

    @Override
    @Transactional
    public LoginResponseDto login(LoginRequestDto loginRequestDto) {
        Authentication authenticate = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(loginRequestDto.getEmail(), loginRequestDto.getPassword())
        );

        UserDetailsImpl userDetails = (UserDetailsImpl) authenticate.getPrincipal();

        if (!authenticate.isAuthenticated()) {
            throw new BadCredentialsException("Invalid Username and Password");
        }
        User user = userRepository.findByIdAndIsActiveTrue(userDetails.getId())
                .orElseThrow(() -> new EntityNotFoundException("User not found"));

        UUID refreshTokenJti = UUID.randomUUID();
        String refreshToken = jwtUtils.generateToken(TokenType.REFRESH_TOKEN, userDetails.getEmail(), Map.of("id", refreshTokenJti));

        String accessToken = jwtUtils.generateToken(TokenType.ACCESS_TOKEN, userDetails.getEmail(), Map.of("id", UUID.randomUUID()));

        tokenStoreService.storeToken(user.getId().toString(), "ACCESS_TOKEN", accessToken, jwtUtils.getAccessTokenExpiry());
        tokenStoreService.storeToken(user.getId().toString(), "REFRESH_TOKEN", refreshToken, jwtUtils.getRefreshTokenExpiry());


        LoginResponseDto loginResponseDto = new LoginResponseDto();
        loginResponseDto.setAccessToken(accessToken);
        loginResponseDto.setRefreshToken(refreshToken);
        loginResponseDto.setFirstName(user.getFirstName());
        loginResponseDto.setLastName(user.getLastName());
        loginResponseDto.setEmail(user.getEmail());
        loginResponseDto.setRole(user.getUserRoles().stream().map(r -> modelMapper.map(r, RoleResponseDto.class)).toList());
        return loginResponseDto;
    }

    @Override
    public Map<String, String> refreshAccessToken(String token) {
        if (!tokenStoreService.isTokenValid(token)) {
            throw new JwtException("Invalid or expired refresh token");
        }
        Map<String, String> claims = jwtUtils.getClaimsFromToken(TokenType.REFRESH_TOKEN, token);
        String subject = claims.get("subject");

        User user = userRepository.findByEmailIgnoreCaseAndIsActiveTrue(subject)
                .orElseThrow(() -> new UnauthorizedException("Unauthorized"));

        UUID jti = UUID.randomUUID();
        String refreshToken = jwtUtils.generateToken(TokenType.REFRESH_TOKEN, user.getEmail(), Map.of("id", jti));
        String accessToken = jwtUtils.generateToken(TokenType.ACCESS_TOKEN, user.getEmail(), Map.of("id", UUID.randomUUID()));

        tokenStoreService.storeToken(user.getId().toString(), "ACCESS_TOKEN", accessToken, jwtUtils.getAccessTokenExpiry());
        tokenStoreService.storeToken(user.getId().toString(), "REFRESH_TOKEN", refreshToken, jwtUtils.getRefreshTokenExpiry());

        return Map.of("refreshToken", refreshToken, "accessToken", accessToken);
    }


    @Override
    @Transactional
    public void generateOtp(String email) {
        User user = userRepository.findByEmailIgnoreCaseAndIsActiveTrue(email)
                .orElseThrow(() -> new DataNotFoundException("User not found with email : " + email));

        int otp = generateOTP();
        Optional<OtpAuthentication> forgotPasswordOptional = otpAuthenticationRepository.findByUserAndIsActiveTrue(user);
        if (forgotPasswordOptional.isEmpty()) {
            OtpAuthentication forgotPassword = OtpAuthentication.builder()
                    .otp(otp)
                    .expirationTime(new Date(System.currentTimeMillis() + 5 * 1000 * 60))
                    .user(user)
                    .isActive(Boolean.TRUE)
                    .build();
            otpAuthenticationRepository.save(forgotPassword);
        } else {
            OtpAuthentication toUpdateForgotPassword = forgotPasswordOptional.get();
            toUpdateForgotPassword.setOtp(otp);
            toUpdateForgotPassword.setExpirationTime(new Date(System.currentTimeMillis() + 5 * 1000 * 60));
            otpAuthenticationRepository.save(toUpdateForgotPassword);
        }

        MailBody mailBody = MailBody.builder()
                .to(email)
                .subject("OTP for Forgot Password Request")
                .body("This is the OTP for your Forgot Password request : " + otp)
                .build();
        emailService.sendSimpleMail(mailBody);
    }

    @Override
    public void verifyOtp(VerifyOTP verifyOTP) {
        User user = userRepository.findByEmailIgnoreCase(verifyOTP.getEmail())
                .orElseThrow(() -> new DataNotFoundException("User not found with email : " + verifyOTP.getEmail()));



        OtpAuthentication forgotPassword = otpAuthenticationRepository.findByOtpAndUserAndIsActiveTrue(verifyOTP.getOtp(), user)
                .orElseThrow(() -> new DataNotFoundException("Invalid OTP"));

        if(forgotPassword.getExpirationTime().before(Date.from(Instant.now()))){
            throw new DataNotFoundException("OTP is expired");
        }

        String encodedPassword = passwordEncoder.encode(verifyOTP.getPassword());
        userRepository.updatePassword(verifyOTP.getEmail(), encodedPassword);
    }

    private int generateOTP() {
        return 1000 + (int) (Math.random() * 9000);
    }

}


