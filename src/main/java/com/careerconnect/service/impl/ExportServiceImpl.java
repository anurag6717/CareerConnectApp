package com.careerconnect.service.impl;

import com.careerconnect.entities.JobApplication;
import com.careerconnect.entities.User;
import com.careerconnect.enums.RoleType;
import com.careerconnect.exception.ExportException;
import com.careerconnect.repositories.JobApplicationRepository;
import com.careerconnect.repositories.UserRepository;
import com.careerconnect.service.ExportService;
import lombok.RequiredArgsConstructor;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.stereotype.Service;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.time.format.DateTimeFormatter;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ExportServiceImpl implements ExportService {

    private final UserRepository userRepository;
    private final JobApplicationRepository jobApplicationRepository;

    @Override
    public ByteArrayOutputStream exportCandidatesToExcel() {
        try (Workbook workbook = new XSSFWorkbook()) {
            Sheet sheet = workbook.createSheet("Candidates");

            Row headerRow = sheet.createRow(0);
            headerRow.createCell(0).setCellValue("ID");
            headerRow.createCell(1).setCellValue("First Name");
            headerRow.createCell(2).setCellValue("Last Name");
            headerRow.createCell(3).setCellValue("Email");
            headerRow.createCell(4).setCellValue("Mobile No");
            headerRow.createCell(5).setCellValue("Created At");

            List<User> candidates = userRepository.findAllByRoleName(RoleType.CANDIDATE);

            int rowNum = 1;
            for (User candidate : candidates) {
                Row row = sheet.createRow(rowNum++);
                row.createCell(0).setCellValue(candidate.getId());
                row.createCell(1).setCellValue(candidate.getFirstName());
                row.createCell(2).setCellValue(candidate.getLastName());
                row.createCell(3).setCellValue(candidate.getEmail());
                row.createCell(4).setCellValue(candidate.getMobileNo());
                row.createCell(5).setCellValue(candidate.getCreatedAt().format(DateTimeFormatter.ISO_LOCAL_DATE_TIME));
            }

            ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
            workbook.write(outputStream);
            return outputStream;

        } catch (IOException e) {
            throw new ExportException("Failed to export candidates to Excel", e);
        }
    }
    @Override
    public ByteArrayOutputStream exportRecruitersToExcel() {
        try (Workbook workbook = new XSSFWorkbook()) {
            Sheet sheet = workbook.createSheet("Recruiters");

            // Create header row
            Row headerRow = sheet.createRow(0);
            headerRow.createCell(0).setCellValue("ID");
            headerRow.createCell(1).setCellValue("First Name");
            headerRow.createCell(2).setCellValue("Last Name");
            headerRow.createCell(3).setCellValue("Email");
            headerRow.createCell(4).setCellValue("Mobile No");
            headerRow.createCell(5).setCellValue("Created At");


            List<User> recruiters = userRepository.findAllByRoleName(RoleType.RECRUITER);

            int rowNum = 1;
            for (User recruiter : recruiters) {
                Row row = sheet.createRow(rowNum++);
                row.createCell(0).setCellValue(recruiter.getId());
                row.createCell(1).setCellValue(recruiter.getFirstName());
                row.createCell(2).setCellValue(recruiter.getLastName());
                row.createCell(3).setCellValue(recruiter.getEmail());
                row.createCell(4).setCellValue(recruiter.getMobileNo());
                row.createCell(5).setCellValue(
                        recruiter.getCreatedAt() != null
                                ? recruiter.getCreatedAt().format(DateTimeFormatter.ISO_LOCAL_DATE_TIME)
                                : ""
                );
            }

            ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
            workbook.write(outputStream);
            return outputStream;

        } catch (IOException e) {
            throw new ExportException("Failed to export recruiters to Excel", e);
        }
    }


    @Override
    public ByteArrayOutputStream exportJobApplicationsToExcel(Long id) {

        try (Workbook workbook = new XSSFWorkbook()) {
            Sheet sheet = workbook.createSheet("Job Applications");

            // Create header row
            Row headerRow = sheet.createRow(0);
            headerRow.createCell(0).setCellValue("Application ID");
            headerRow.createCell(1).setCellValue("Job Title");
            headerRow.createCell(2).setCellValue("Candidate Name");
            headerRow.createCell(3).setCellValue("Candidate Email");
            headerRow.createCell(4).setCellValue("Recruiter Name");
            headerRow.createCell(5).setCellValue("Applied At");

            List<JobApplication> applications ;
            if (id!=null){
                applications=jobApplicationRepository.findAllByJobIdAndIsActiveTrue(id);
            }
            else {
                applications = jobApplicationRepository.findAllByIsActiveTrue();
            }

            int rowNum = 1;
            for (JobApplication application : applications) {
                Row row = sheet.createRow(rowNum++);
                row.createCell(0).setCellValue(application.getId());
                row.createCell(1).setCellValue(application.getJob().getTitle());
                row.createCell(2).setCellValue(application.getCandidate().getFirstName() + " " + application.getCandidate().getLastName());
                row.createCell(3).setCellValue(application.getCandidate().getEmail());
                row.createCell(4).setCellValue(application.getJob().getRecruiter().getFirstName() + " " + application.getJob().getRecruiter().getLastName());
                row.createCell(5).setCellValue(application.getAppliedAt().format(DateTimeFormatter.ISO_LOCAL_DATE_TIME));
            }

            ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
            workbook.write(outputStream);
            return outputStream;

        } catch (IOException e) {
            throw new ExportException("Failed to export job applications to Excel", e);
        }
    }
}