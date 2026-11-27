package com.vms.service;

import com.vms.dto.DashboardSummaryResponse;
import com.vms.dto.MaintenanceResponse;
import com.vms.dto.VehicleDocumentResponse;
import com.vms.repository.DriverRepository;
import com.vms.repository.MaintenanceRecordRepository;
import com.vms.repository.VehicleDocumentRepository;
import com.vms.repository.VehicleRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

@Service
@Transactional(readOnly = true)
public class DashboardService {

    private final VehicleRepository vehicleRepository;
    private final DriverRepository driverRepository;
    private final VehicleDocumentRepository documentRepository;
    private final MaintenanceRecordRepository maintenanceRepository;

    public DashboardService(VehicleRepository vehicleRepository,
                            DriverRepository driverRepository,
                            VehicleDocumentRepository documentRepository,
                            MaintenanceRecordRepository maintenanceRepository) {
        this.vehicleRepository = vehicleRepository;
        this.driverRepository = driverRepository;
        this.documentRepository = documentRepository;
        this.maintenanceRepository = maintenanceRepository;
    }

    public DashboardSummaryResponse getSummary() {
        DashboardSummaryResponse summary = new DashboardSummaryResponse();

        // Vehicle statistics
        long totalVehicles = vehicleRepository.count();
        long activeVehicles = vehicleRepository.countByStatusIgnoreCase("ACTIVE");
        long inactiveVehicles = vehicleRepository.countByStatusIgnoreCase("INACTIVE");
        long maintenanceVehicles = vehicleRepository.countUnderMaintenance();

        summary.setTotalVehicles(totalVehicles);
        summary.setActiveVehicles(activeVehicles);
        summary.setInactiveVehicles(inactiveVehicles);
        summary.setMaintenanceVehicles(maintenanceVehicles);

        // Driver statistics
        long totalDrivers = driverRepository.count();
        long activeDrivers = driverRepository.countByStatusIgnoreCase("ACTIVE");
        long assignedDrivers = vehicleRepository.countByDriverIsNotNull();
        long unassignedDrivers = Math.max(0, totalDrivers - assignedDrivers);

        summary.setTotalDrivers(totalDrivers);
        summary.setActiveDrivers(activeDrivers);
        summary.setAssignedDrivers(assignedDrivers);
        summary.setUnassignedDrivers(unassignedDrivers);

        // Document statistics & Expiry tracking
        LocalDate today = LocalDate.now();
        LocalDate thirtyDays = today.plusDays(30);

        long totalDocs = documentRepository.count();
        long expiredDocs = documentRepository.countByExpiryDateBefore(today);
        long expiringSoonDocs = documentRepository.countByExpiryDateBetween(today, thirtyDays);
        long validDocs = documentRepository.countByExpiryDateAfter(thirtyDays);

        summary.setTotalDocuments(totalDocs);
        summary.setExpiredDocuments(expiredDocs);
        summary.setExpiringSoonDocuments(expiringSoonDocs);
        summary.setValidDocuments(validDocs);

        // Maintenance statistics
        long totalMaintenance = maintenanceRepository.count();
        BigDecimal totalCost = maintenanceRepository.sumTotalCost();
        long inProgressMaintenance = maintenanceRepository.countByStatusIgnoreCase("IN_PROGRESS");

        summary.setTotalMaintenanceRecords(totalMaintenance);
        summary.setTotalMaintenanceCost(totalCost != null ? totalCost : BigDecimal.ZERO);
        summary.setInProgressMaintenance(inProgressMaintenance);

        // Recent maintenance records (up to 5)
        List<MaintenanceResponse> recentMaint = maintenanceRepository.findRecentMaintenanceRecords().stream()
                .limit(5)
                .map(MaintenanceResponse::fromEntity)
                .collect(Collectors.toList());
        summary.setRecentMaintenance(recentMaint);

        // Urgent documents (expired or expiring in next 30 days, up to 10)
        List<VehicleDocumentResponse> urgentDocs = documentRepository.findUrgentDocuments(thirtyDays).stream()
                .limit(10)
                .map(VehicleDocumentResponse::fromEntity)
                .collect(Collectors.toList());
        summary.setUrgentDocuments(urgentDocs);

        return summary;
    }
}
