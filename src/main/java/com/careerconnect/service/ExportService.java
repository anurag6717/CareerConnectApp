package com.careerconnect.service;

import java.io.ByteArrayOutputStream;

public interface ExportService {
    ByteArrayOutputStream exportCandidatesToExcel();

    ByteArrayOutputStream exportRecruitersToExcel();

    ByteArrayOutputStream exportJobApplicationsToExcel(Long id);
}