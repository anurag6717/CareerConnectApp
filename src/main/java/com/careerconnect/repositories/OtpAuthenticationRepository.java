package com.careerconnect.repositories;

import com.careerconnect.entities.OtpAuthentication;
import com.careerconnect.entities.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface OtpAuthenticationRepository extends JpaRepository<OtpAuthentication, Long> {
    Optional<OtpAuthentication> findByUserAndIsActiveTrue(User user);

    Optional<OtpAuthentication> findByOtpAndUserAndIsActiveTrue(Integer otp, User user);
}
