package com.careerconnect.repositories;

import com.careerconnect.entities.ApiLogger;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface ApiLoggerRepository extends JpaRepository<ApiLogger,Long> {

}
