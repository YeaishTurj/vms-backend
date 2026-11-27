package com.vms.dto;

import com.vms.entity.MaintenanceRecord;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;

public class MaintenanceResponse {

    private Long id;
    private Long vehicleId;
    private String vehicleNumber;
    private String vehicleBrand;
    private String vehicleModel;
    private LocalDate maintenanceDate;
    private String maintenanceType;
    private BigDecimal cost;
    private String workshop;
    private String notes;
    private String status;
    private Instant createdAt;

    public MaintenanceResponse() {
    }

    public static MaintenanceResponse fromEntity(MaintenanceRecord record) {
        if (record == null) {
            return null;
        }
        MaintenanceResponse res = new MaintenanceResponse();
        res.setId(record.getId());
        if (record.getVehicle() != null) {
            res.setVehicleId(record.getVehicle().getId());
            res.setVehicleNumber(record.getVehicle().getVehicleNumber());
            res.setVehicleBrand(record.getVehicle().getBrand());
            res.setVehicleModel(record.getVehicle().getModel());
        }
        res.setMaintenanceDate(record.getMaintenanceDate());
        res.setMaintenanceType(record.getMaintenanceType());
        res.setCost(record.getCost());
        res.setWorkshop(record.getWorkshop());
        res.setNotes(record.getNotes());
        res.setStatus(record.getStatus());
        res.setCreatedAt(record.getCreatedAt());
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

    public String getVehicleBrand() {
        return vehicleBrand;
    }

    public void setVehicleBrand(String vehicleBrand) {
        this.vehicleBrand = vehicleBrand;
    }

    public String getVehicleModel() {
        return vehicleModel;
    }

    public void setVehicleModel(String vehicleModel) {
        this.vehicleModel = vehicleModel;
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

    public Instant getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Instant createdAt) {
        this.createdAt = createdAt;
    }
}
