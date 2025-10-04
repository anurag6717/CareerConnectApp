package com.careerconnect.service.Impl;

import com.careerconnect.dto.BulkUploadResponseDto;
import com.careerconnect.dto.CreateUserDto;
import com.careerconnect.entities.BulkUpload;
import com.careerconnect.entities.User;
import com.careerconnect.enums.UploadStatus;
import com.careerconnect.repositories.BulkUploadRepository;
import com.careerconnect.repositories.UserRepository;
import com.careerconnect.security.services.UserDetailsImpl;
import com.careerconnect.service.BulkUploadService;
import com.careerconnect.service.UserService;
import com.opencsv.CSVReader;
import com.opencsv.exceptions.CsvException;
import jakarta.persistence.EntityNotFoundException;
import org.apache.coyote.BadRequestException;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.*;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.List;

@Service
public class BulkUploadServiceImpl implements BulkUploadService {

    @Autowired
    private BulkUploadRepository bulkUploadRepository;

    @Autowired
    private UserService userService;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private ModelMapper modelMapper;

    private final String UPLOAD_DIR = "uploads/";

    @Override
    public BulkUploadResponseDto uploadRecruiters(MultipartFile file) {
        try {
            Long uploadedBy=((UserDetailsImpl) SecurityContextHolder.getContext().getAuthentication().getPrincipal()).getId();
            // Create upload directory if it doesn't exist
            Path uploadPath = Paths.get(UPLOAD_DIR);
            if (!Files.exists(uploadPath)) {
                Files.createDirectories(uploadPath);
            }

            // Save file
            String fileName = System.currentTimeMillis() + "_" + file.getOriginalFilename();
            Path filePath = uploadPath.resolve(fileName);
            Files.copy(file.getInputStream(), filePath, StandardCopyOption.REPLACE_EXISTING);

            // Create bulk upload record
            User uploadedByUser = userRepository.findById(uploadedBy)
                    .orElseThrow(() -> new EntityNotFoundException("User not found"));

            BulkUpload bulkUpload = new BulkUpload();
            bulkUpload.setFileName(fileName);
            bulkUpload.setOriginalFileName(file.getOriginalFilename());
            bulkUpload.setUploadedBy(uploadedByUser);
            bulkUpload.setStatus(UploadStatus.IN_PROGRESS);
            bulkUpload.setErrorCount(0);
            bulkUpload.setSuccessCount(0);
            bulkUpload.setTotalRecords(0);
            bulkUpload = bulkUploadRepository.save(bulkUpload);

            // Process file
            BulkUpload processRecruiterFile = processRecruiterFile(file, bulkUpload);

            return modelMapper.map(processRecruiterFile, BulkUploadResponseDto.class);

        } catch (IOException e) {
            throw new IllegalArgumentException("Failed to upload file: " + e.getMessage());
        }
    }

    private BulkUpload processRecruiterFile(MultipartFile file, BulkUpload bulkUpload) {
        List<String> errors = new ArrayList<>();
        int successCount = 0;
        int totalRecords = 0;

        try {
            List<CreateUserDto> recruiters = parseFile(file);
            totalRecords = recruiters.size();

            for (CreateUserDto recruiterDto : recruiters) {
                try {
                    recruiterDto.setRole(List.of("RECRUITER"));
                    userService.create(recruiterDto);
                    successCount++;
                } catch (Exception e) {
                    errors.add("Row " + (recruiters.indexOf(recruiterDto) + 1) + ": " + e.getMessage());
                }
            }

            // Update bulk upload record
            bulkUpload.setTotalRecords(totalRecords);
            bulkUpload.setSuccessCount(successCount);
            bulkUpload.setErrorCount(totalRecords - successCount);
            bulkUpload.setErrorDetails(errors.isEmpty() ? "No Error" : String.join("\n", errors));
            bulkUpload.setStatus(UploadStatus.COMPLETED);

        } catch (Exception e) {
            bulkUpload.setStatus(UploadStatus.FAILED);
            bulkUpload.setErrorDetails("Failed to process file: " + e.getMessage());
        }

        return bulkUploadRepository.save(bulkUpload);
    }

    private List<CreateUserDto> parseFile(MultipartFile file) throws IOException, CsvException {
        List<CreateUserDto> recruiters = new ArrayList<>();
        String fileName = file.getOriginalFilename();

        if (fileName != null && fileName.endsWith(".csv")) {
            return parseCsvFile(file);
        } else if (fileName != null && (fileName.endsWith(".xlsx") || fileName.endsWith(".xls"))) {
            return parseExcelFile(file);
        } else {
            throw new BadRequestException("Unsupported file format. Please upload CSV or Excel files.");
        }
    }

    private List<CreateUserDto> parseCsvFile(MultipartFile file) throws IOException, CsvException {
        List<CreateUserDto> recruiters = new ArrayList<>();

        try (CSVReader reader = new CSVReader(new InputStreamReader(file.getInputStream()))) {
            List<String[]> records = reader.readAll();

            // Skip header row
            for (int i = 1; i < records.size(); i++) {
                String[] record = records.get(i);
                if (record.length >= 5) {
                    CreateUserDto recruiter = new CreateUserDto();
                    recruiter.setFirstName(record[0]);
                    recruiter.setLastName(record[1]);
                    recruiter.setEmail(record[2]);
                    recruiter.setPassword(record[3]);
                    recruiter.setMobileNo(record[4]);
                    recruiters.add(recruiter);
                }
            }
        }

        return recruiters;
    }

    private List<CreateUserDto> parseExcelFile(MultipartFile file) throws IOException {
        List<CreateUserDto> recruiters = new ArrayList<>();

        try (Workbook workbook = new XSSFWorkbook(file.getInputStream())) {
            Sheet sheet = workbook.getSheetAt(0);

            // Skip header row
            for (int i = 1; i <= sheet.getLastRowNum(); i++) {
                Row row = sheet.getRow(i);
                if (row != null && row.getPhysicalNumberOfCells() >= 5) {
                    CreateUserDto recruiter = new CreateUserDto();
                    recruiter.setFirstName(row.getCell(0).getStringCellValue());
                    recruiter.setLastName(row.getCell(1).getStringCellValue());
                    recruiter.setEmail(row.getCell(2).getStringCellValue());
                    recruiter.setPassword(row.getCell(3).getStringCellValue());
                    Cell cell = row.getCell(4);
                    String mobileNo = "";
                    if (cell != null) {
                        if (cell.getCellType() == CellType.NUMERIC) {
                            mobileNo = String.valueOf((long) cell.getNumericCellValue());
                        } else if (cell.getCellType() == CellType.STRING) {
                            mobileNo = cell.getStringCellValue();
                        }
                    }
                    recruiter.setMobileNo(mobileNo);

                    recruiters.add(recruiter);
                }
            }
        }

        return recruiters;
    }

    @Override
    public Page<BulkUploadResponseDto> getAllUploads(Pageable pageable) {

        return bulkUploadRepository.findAllByOrderByUploadedAtDesc(pageable).map(b -> modelMapper.map(b, BulkUploadResponseDto.class));
    }

    @Override
    public byte[] downloadUploadFile(Long uploadId) {
        BulkUpload bulkUpload = bulkUploadRepository.findById(uploadId)
                .orElseThrow(() -> new EntityNotFoundException("Upload not found"));

        try {
            Path filePath = Paths.get(UPLOAD_DIR + bulkUpload.getFileName());
            return Files.readAllBytes(filePath);
        } catch (IOException e) {
            throw new IllegalArgumentException("Failed to download file: " + e.getMessage());
        }
    }
}