package com.careerconnect.entities;

import com.careerconnect.enums.UploadStatus;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.time.LocalDateTime;

@Entity
@EntityListeners(AuditingEntityListener.class)
@Getter
@Setter
public class BulkUpload {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String fileName;

    @Column(nullable = false)
    private String originalFileName;

    @Column(nullable = false)
    private Integer totalRecords;

    @Column(nullable = false)
    private Integer successCount;

    @Column(nullable = false)
    private Integer errorCount;

    @Column(columnDefinition = "TEXT")
    private String errorDetails;

    @Enumerated(EnumType.STRING)
    private UploadStatus status;

    @CreatedDate
    private LocalDateTime uploadedAt;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "uploaded_by")
    private User uploadedBy;


}