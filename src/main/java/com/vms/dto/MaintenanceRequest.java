package com.vms.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;
import java.time.LocalDate;

public class MaintenanceRequest {

    private Long vehicleId;

    @NotNull(message = "Maintenance date is required")
    private LocalDate maintenanceDate;

    @NotBlank(message = "Maintenance type is required")
    @Size(max = 64, message = "Maintenance type must not exceed 64 characters")
    private String maintenanceType;

    @NotNull(message = "Cost is required")
    @DecimalMin(value = "0.0", inclusive = true, message = "Cost must not be negative")
    private BigDecimal cost;

    @NotBlank(message = "Workshop or vendor is required")
    @Size(max = 128, message = "Workshop name must not exceed 128 characters")
    private String workshop;

    @Size(max = 1024, message = "Notes must not exceed 1024 characters")
    private String notes;

    private String status = "COMPLETED"; // COMPLETED, IN_PROGRESS, SCHEDULED, CANCELLED

    private Boolean updateVehicleStatusToMaintenance;

    public MaintenanceRequest() {
    }

    public MaintenanceRequest(Long vehicleId, LocalDate maintenanceDate, String maintenanceType, BigDecimal cost, String workshop, String notes, String status) {
        this.vehicleId = vehicleId;
        this.maintenanceDate = maintenanceDate;
        this.maintenanceType = maintenanceType;
        this.cost = cost;
        this.workshop = workshop;
        this.notes = notes;
        this.status = status != null ? status : "COMPLETED";
    }

    public Long getVehicleId() {
        return vehicleId;
    }

    public void setVehicleId(Long vehicleId) {
        this.vehicleId = vehicleId;
    }

    public LocalDate getMaintenanceDate() {
        return maintenanceDate;
    }

    public void setMaintenanceDate(LocalDate maintenanceDate) {
        this.maintenanceDate = maintenanceDate;
    }

    public String getMaintenanceType() {
        return maintenanceType;
    }

    public void setMaintenanceType(String maintenanceType) {
        this.maintenanceType = maintenanceType;
    }

    public BigDecimal getCost() {
        return cost;
    }

    public void setCost(BigDecimal cost) {
        this.cost = cost;
    }

    public String getWorkshop() {
        return workshop;
    }

    public void setWorkshop(String workshop) {
        this.workshop = workshop;
    }

    public String getNotes() {
        return notes;
    }

    public void setNotes(String notes) {
        this.notes = notes;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public Boolean getUpdateVehicleStatusToMaintenance() {
        return updateVehicleStatusToMaintenance;
    }

    public void setUpdateVehicleStatusToMaintenance(Boolean updateVehicleStatusToMaintenance) {
        this.updateVehicleStatusToMaintenance = updateVehicleStatusToMaintenance;
    }
}
