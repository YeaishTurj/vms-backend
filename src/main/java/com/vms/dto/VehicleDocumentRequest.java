package com.vms.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;

public class VehicleDocumentRequest {

    @NotBlank(message = "Document type is required")
    @Size(max = 64, message = "Document type must not exceed 64 characters")
    private String documentType; // REGISTRATION, TAX_TOKEN, INSURANCE, FITNESS_CERTIFICATE, OTHER

    @Size(max = 64, message = "Document number must not exceed 64 characters")
    private String documentNumber;

    private LocalDate issueDate;

    private LocalDate expiryDate;

    private String fileName;

    private String filePath;

    private String fileType;

    private Long fileSize;

    private String notes;

    public VehicleDocumentRequest() {
    }

    public VehicleDocumentRequest(String documentType, String documentNumber, LocalDate issueDate, LocalDate expiryDate, String notes) {
        this.documentType = documentType;
        this.documentNumber = documentNumber;
        this.issueDate = issueDate;
        this.expiryDate = expiryDate;
        this.notes = notes;
    }

    public String getDocumentType() {
        return documentType;
    }

    public void setDocumentType(String documentType) {
        this.documentType = documentType;
    }

    public String getDocumentNumber() {
        return documentNumber;
    }

    public void setDocumentNumber(String documentNumber) {
        this.documentNumber = documentNumber;
    }

    public LocalDate getIssueDate() {
        return issueDate;
    }

    public void setIssueDate(LocalDate issueDate) {
        this.issueDate = issueDate;
    }

    public LocalDate getExpiryDate() {
        return expiryDate;
    }

    public void setExpiryDate(LocalDate expiryDate) {
        this.expiryDate = expiryDate;
    }

    public String getFileName() {
        return fileName;
    }

    public void setFileName(String fileName) {
        this.fileName = fileName;
    }

    public String getFilePath() {
        return filePath;
    }

    public void setFilePath(String filePath) {
        this.filePath = filePath;
    }

    public String getFileType() {
        return fileType;
    }

    public void setFileType(String fileType) {
        this.fileType = fileType;
    }

    public Long getFileSize() {
        return fileSize;
    }

    public void setFileSize(Long fileSize) {
        this.fileSize = fileSize;
    }

    public String getNotes() {
        return notes;
    }

    public void setNotes(String notes) {
        this.notes = notes;
    }
}
