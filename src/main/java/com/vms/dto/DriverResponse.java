package com.vms.dto;

import com.vms.entity.Driver;

import java.time.Instant;
import java.time.LocalDate;

public class DriverResponse {

    private Long id;
    private String fullName;
    private String licenseNumber;
    private String phone;
    private String email;
    private String status;
    private Integer experienceYears;
    private LocalDate licenseExpiryDate;
    private String address;
    private Instant createdAt;
    private Long assignedVehicleId;
    private String assignedVehicleNumber;

    public DriverResponse() {
    }

    public DriverResponse(Long id, String fullName, String licenseNumber, String phone, String email, String status, Integer experienceYears, LocalDate licenseExpiryDate, String address, Instant createdAt) {
        this.id = id;
        this.fullName = fullName;
        this.licenseNumber = licenseNumber;
        this.phone = phone;
        this.email = email;
        this.status = status;
        this.experienceYears = experienceYears;
        this.licenseExpiryDate = licenseExpiryDate;
        this.address = address;
        this.createdAt = createdAt;
    }

    public static DriverResponse fromEntity(Driver driver) {
        if (driver == null) {
            return null;
        }
        return new DriverResponse(
                driver.getId(),
                driver.getFullName(),
                driver.getLicenseNumber(),
                driver.getPhone(),
                driver.getEmail(),
                driver.getStatus(),
                driver.getExperienceYears(),
                driver.getLicenseExpiryDate(),
                driver.getAddress(),
                driver.getCreatedAt()
        );
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getFullName() {
        return fullName;
    }

    public void setFullName(String fullName) {
        this.fullName = fullName;
    }

    public String getLicenseNumber() {
        return licenseNumber;
    }

    public void setLicenseNumber(String licenseNumber) {
        this.licenseNumber = licenseNumber;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public Integer getExperienceYears() {
        return experienceYears;
    }

    public void setExperienceYears(Integer experienceYears) {
        this.experienceYears = experienceYears;
    }

    public LocalDate getLicenseExpiryDate() {
        return licenseExpiryDate;
    }

    public void setLicenseExpiryDate(LocalDate licenseExpiryDate) {
        this.licenseExpiryDate = licenseExpiryDate;
    }

    public String getAddress() {
        return address;
    }

    public void setAddress(String address) {
        this.address = address;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Instant createdAt) {
        this.createdAt = createdAt;
    }

    public Long getAssignedVehicleId() {
        return assignedVehicleId;
    }

    public void setAssignedVehicleId(Long assignedVehicleId) {
        this.assignedVehicleId = assignedVehicleId;
    }

    public String getAssignedVehicleNumber() {
        return assignedVehicleNumber;
    }

    public void setAssignedVehicleNumber(String assignedVehicleNumber) {
        this.assignedVehicleNumber = assignedVehicleNumber;
    }
}
