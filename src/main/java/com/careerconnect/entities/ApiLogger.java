package com.careerconnect.entities;

import jakarta.persistence.*;

import lombok.Data;
import org.springframework.data.annotation.CreatedBy;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.time.LocalDateTime;
@Table(name = "api_logger")
@EntityListeners(AuditingEntityListener.class)
@Entity
@Data
public class ApiLogger {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column
    private String url;

    @Column
    private String method;

    @Column
    private String body;

    @Column(name = "ip_Address")
    private String ipAddress;

    @CreatedBy
    private Long createdBy;

    @CreatedDate
    private LocalDateTime createdAt;
}
