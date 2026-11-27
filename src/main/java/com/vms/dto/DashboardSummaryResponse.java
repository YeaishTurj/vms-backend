package com.vms.dto;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

public class DashboardSummaryResponse {

    private long totalVehicles;
    private long activeVehicles;
    private long inactiveVehicles;
    private long maintenanceVehicles;

    private long totalDrivers;
    private long activeDrivers;
    private long assignedDrivers;
    private long unassignedDrivers;

    private long totalDocuments;
    private long expiredDocuments;
    private long expiringSoonDocuments;
    private long validDocuments;

    private long totalMaintenanceRecords;
    private BigDecimal totalMaintenanceCost = BigDecimal.ZERO;
    private long inProgressMaintenance;

    private List<MaintenanceResponse> recentMaintenance = new ArrayList<>();
    private List<VehicleDocumentResponse> urgentDocuments = new ArrayList<>();

    public DashboardSummaryResponse() {
    }

    public long getTotalVehicles() {
        return totalVehicles;
    }

    public void setTotalVehicles(long totalVehicles) {
        this.totalVehicles = totalVehicles;
    }

    public long getActiveVehicles() {
        return activeVehicles;
    }

    public void setActiveVehicles(long activeVehicles) {
        this.activeVehicles = activeVehicles;
    }

    public long getInactiveVehicles() {
        return inactiveVehicles;
    }

    public void setInactiveVehicles(long inactiveVehicles) {
        this.inactiveVehicles = inactiveVehicles;
    }

    public long getMaintenanceVehicles() {
        return maintenanceVehicles;
    }

    public void setMaintenanceVehicles(long maintenanceVehicles) {
        this.maintenanceVehicles = maintenanceVehicles;
    }

    public long getTotalDrivers() {
        return totalDrivers;
    }

    public void setTotalDrivers(long totalDrivers) {
        this.totalDrivers = totalDrivers;
    }

    public long getActiveDrivers() {
        return activeDrivers;
    }

    public void setActiveDrivers(long activeDrivers) {
        this.activeDrivers = activeDrivers;
    }

    public long getAssignedDrivers() {
        return assignedDrivers;
    }

    public void setAssignedDrivers(long assignedDrivers) {
        this.assignedDrivers = assignedDrivers;
    }

    public long getUnassignedDrivers() {
        return unassignedDrivers;
    }

    public void setUnassignedDrivers(long unassignedDrivers) {
        this.unassignedDrivers = unassignedDrivers;
    }

    public long getTotalDocuments() {
        return totalDocuments;
    }

    public void setTotalDocuments(long totalDocuments) {
        this.totalDocuments = totalDocuments;
    }

    public long getExpiredDocuments() {
        return expiredDocuments;
    }

    public void setExpiredDocuments(long expiredDocuments) {
        this.expiredDocuments = expiredDocuments;
    }

    public long getExpiringSoonDocuments() {
        return expiringSoonDocuments;
    }

    public void setExpiringSoonDocuments(long expiringSoonDocuments) {
        this.expiringSoonDocuments = expiringSoonDocuments;
    }

    public long getValidDocuments() {
        return validDocuments;
    }

    public void setValidDocuments(long validDocuments) {
        this.validDocuments = validDocuments;
    }

    public long getTotalMaintenanceRecords() {
        return totalMaintenanceRecords;
    }

    public void setTotalMaintenanceRecords(long totalMaintenanceRecords) {
        this.totalMaintenanceRecords = totalMaintenanceRecords;
    }

    public BigDecimal getTotalMaintenanceCost() {
        return totalMaintenanceCost;
    }

    public void setTotalMaintenanceCost(BigDecimal totalMaintenanceCost) {
        this.totalMaintenanceCost = totalMaintenanceCost;
    }

    public long getInProgressMaintenance() {
        return inProgressMaintenance;
    }

    public void setInProgressMaintenance(long inProgressMaintenance) {
        this.inProgressMaintenance = inProgressMaintenance;
    }

    public List<MaintenanceResponse> getRecentMaintenance() {
        return recentMaintenance;
    }

    public void setRecentMaintenance(List<MaintenanceResponse> recentMaintenance) {
        this.recentMaintenance = recentMaintenance;
    }

    public List<VehicleDocumentResponse> getUrgentDocuments() {
        return urgentDocuments;
    }

    public void setUrgentDocuments(List<VehicleDocumentResponse> urgentDocuments) {
        this.urgentDocuments = urgentDocuments;
    }
}
