package com.vms.dto;

import com.vms.entity.VehicleDocument;

import java.time.Instant;
import java.time.LocalDate;

public class VehicleDocumentResponse {

    private Long id;
    private Long vehicleId;
    private String vehicleNumber;
    private String documentType;
    private String documentNumber;
    private LocalDate issueDate;
    private LocalDate expiryDate;
    private String fileName;
    private String filePath;
    private String fileType;
    private Long fileSize;
    private String notes;
    private String expiryStatus; // EXPIRED, EXPIRING_SOON, VALID, NO_EXPIRY
    private Long daysUntilExpiry;
    private Instant createdAt;

    public VehicleDocumentResponse() {
    }

    public static VehicleDocumentResponse fromEntity(VehicleDocument doc) {
        if (doc == null) {
            return null;
        }
        VehicleDocumentResponse res = new VehicleDocumentResponse();
        res.setId(doc.getId());
        if (doc.getVehicle() != null) {
            res.setVehicleId(doc.getVehicle().getId());
            res.setVehicleNumber(doc.getVehicle().getVehicleNumber());
        }
        res.setDocumentType(doc.getDocumentType());
        res.setDocumentNumber(doc.getDocumentNumber());
        res.setIssueDate(doc.getIssueDate());
        res.setExpiryDate(doc.getExpiryDate());
        res.setFileName(doc.getFileName());
        res.setFilePath(doc.getFilePath());
        res.setFileType(doc.getFileType());
        res.setFileSize(doc.getFileSize());
        res.setNotes(doc.getNotes());
        res.setExpiryStatus(doc.getExpiryStatus());
        res.setDaysUntilExpiry(doc.getDaysUntilExpiry());
        res.setCreatedAt(doc.getCreatedAt());
        return res;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getVehicleId() {
        return vehicleId;
    }

    public void setVehicleId(Long vehicleId) {
        this.vehicleId = vehicleId;
    }

    public String getVehicleNumber() {
        return vehicleNumber;
    }

    public void setVehicleNumber(String vehicleNumber) {
        this.vehicleNumber = vehicleNumber;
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

    public String getExpiryStatus() {
        return expiryStatus;
    }

    public void setExpiryStatus(String expiryStatus) {
        this.expiryStatus = expiryStatus;
    }

    public Long getDaysUntilExpiry() {
        return daysUntilExpiry;
    }

    public void setDaysUntilExpiry(Long daysUntilExpiry) {
        this.daysUntilExpiry = daysUntilExpiry;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Instant createdAt) {
        this.createdAt = createdAt;
    }
}
