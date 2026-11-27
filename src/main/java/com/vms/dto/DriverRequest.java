package com.vms.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;

public class DriverRequest {

    @NotBlank(message = "Driver full name is required")
    @Size(max = 128, message = "Full name must not exceed 128 characters")
    private String fullName;

    @NotBlank(message = "License number is required")
    @Size(max = 64, message = "License number must not exceed 64 characters")
    private String licenseNumber;

    @NotBlank(message = "Phone number is required")
    @Size(max = 32, message = "Phone number must not exceed 32 characters")
    private String phone;

    private String email;

    private String status = "ACTIVE"; // ACTIVE, INACTIVE, ON_LEAVE, SUSPENDED

    private Integer experienceYears;

    private LocalDate licenseExpiryDate;

    private String address;

    public DriverRequest() {
    }

    public DriverRequest(String fullName, String licenseNumber, String phone, String email, String status, Integer experienceYears, LocalDate licenseExpiryDate, String address) {
        this.fullName = fullName;
        this.licenseNumber = licenseNumber;
        this.phone = phone;
        this.email = email;
        this.status = status != null ? status : "ACTIVE";
        this.experienceYears = experienceYears;
        this.licenseExpiryDate = licenseExpiryDate;
        this.address = address;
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
}
