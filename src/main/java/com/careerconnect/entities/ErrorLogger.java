package com.careerconnect.entities;


import com.careerconnect.enums.HttpMethodEnum;
import jakarta.persistence.*;
import lombok.Data;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.time.LocalDateTime;

@EntityListeners(AuditingEntityListener.class)
@Table(name = "error_logger")
@Entity
@Data
public class ErrorLogger {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column
    private String url;

    @Column
    @Enumerated(EnumType.STRING)
    private HttpMethodEnum method;

    @Column
    private String message;

    @Column
    private String body;

    @CreatedDate
    private LocalDateTime createdAt;

}

