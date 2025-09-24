package com.careerconnect.repositories;

import com.careerconnect.entities.ErrorLogger;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ErrorLoggerRepository extends JpaRepository<ErrorLogger,Long> {
}
