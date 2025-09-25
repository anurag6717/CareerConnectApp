package com.careerconnect;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.web.servlet.ServletComponentScan;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;

@SpringBootApplication
@EnableMethodSecurity
@ServletComponentScan
@EnableAsync
@EnableJpaAuditing
public class CareerConnectApplication {

	public static void main(String[] args) {
		SpringApplication.run(CareerConnectApplication.class, args);
	}

}
