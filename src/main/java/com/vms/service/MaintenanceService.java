package com.vms.service;

import com.vms.dto.MaintenanceRequest;
import com.vms.dto.MaintenanceResponse;
import com.vms.entity.MaintenanceRecord;
import com.vms.entity.Vehicle;
import com.vms.exception.ResourceNotFoundException;
import com.vms.repository.MaintenanceRecordRepository;
import com.vms.repository.VehicleRepository;
import jakarta.persistence.criteria.Predicate;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Service
@Transactional
public class MaintenanceService {

    private final MaintenanceRecordRepository maintenanceRepository;
    private final VehicleRepository vehicleRepository;

    public MaintenanceService(MaintenanceRecordRepository maintenanceRepository, VehicleRepository vehicleRepository) {
        this.maintenanceRepository = maintenanceRepository;
        this.vehicleRepository = vehicleRepository;
    }

    public MaintenanceResponse createMaintenance(Long vehicleId, MaintenanceRequest request) {
        Vehicle vehicle = vehicleRepository.findById(vehicleId)
                .orElseThrow(() -> new ResourceNotFoundException("Vehicle not found with ID: " + vehicleId));

        String status = request.getStatus() != null ? sanitize(request.getStatus().toUpperCase()) : "COMPLETED";

        MaintenanceRecord record = new MaintenanceRecord(
                vehicle,
                request.getMaintenanceDate(),
                sanitize(request.getMaintenanceType()),
                request.getCost(),
                sanitize(request.getWorkshop()),
                sanitize(request.getNotes()),
                status
        );

        // Auto-synchronize vehicle status if maintenance is in progress or requested
        if ("IN_PROGRESS".equalsIgnoreCase(status) || Boolean.TRUE.equals(request.getUpdateVehicleStatusToMaintenance())) {
            vehicle.setStatus("MAINTENANCE");
            vehicleRepository.save(vehicle);
        }

        MaintenanceRecord saved = maintenanceRepository.save(record);
        return MaintenanceResponse.fromEntity(saved);
    }

    public MaintenanceResponse updateMaintenance(Long id, MaintenanceRequest request) {
        MaintenanceRecord record = maintenanceRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Maintenance record not found with ID: " + id));

        record.setMaintenanceDate(request.getMaintenanceDate());
        record.setMaintenanceType(sanitize(request.getMaintenanceType()));
        record.setCost(request.getCost() != null ? request.getCost() : BigDecimal.ZERO);
        record.setWorkshop(sanitize(request.getWorkshop()));
        record.setNotes(sanitize(request.getNotes()));

        String oldStatus = record.getStatus();
        String newStatus = request.getStatus() != null ? sanitize(request.getStatus().toUpperCase()) : oldStatus;
        record.setStatus(newStatus);

        // If completed from in-progress, prompt/restore vehicle status to ACTIVE if currently in MAINTENANCE
        if ("COMPLETED".equalsIgnoreCase(newStatus) && "IN_PROGRESS".equalsIgnoreCase(oldStatus)) {
            Vehicle vehicle = record.getVehicle();
            if (vehicle != null && ("MAINTENANCE".equalsIgnoreCase(vehicle.getStatus()) || "UNDER_MAINTENANCE".equalsIgnoreCase(vehicle.getStatus()))) {
                vehicle.setStatus("ACTIVE");
                vehicleRepository.save(vehicle);
            }
        }

        MaintenanceRecord updated = maintenanceRepository.save(record);
        return MaintenanceResponse.fromEntity(updated);
    }

    @Transactional(readOnly = true)
    public MaintenanceResponse getMaintenanceById(Long id) {
        MaintenanceRecord record = maintenanceRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Maintenance record not found with ID: " + id));
        return MaintenanceResponse.fromEntity(record);
    }

    @Transactional(readOnly = true)
    public List<MaintenanceResponse> getMaintenanceByVehicle(Long vehicleId) {
        if (!vehicleRepository.existsById(vehicleId)) {
            throw new ResourceNotFoundException("Vehicle not found with ID: " + vehicleId);
        }
        return maintenanceRepository.findByVehicleIdOrderByMaintenanceDateDesc(vehicleId).stream()
                .map(MaintenanceResponse::fromEntity)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public Page<MaintenanceResponse> getAllMaintenance(Pageable pageable, Long vehicleId, String status, String maintenanceType, String search) {
        Specification<MaintenanceRecord> spec = (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();
            if (vehicleId != null) {
                predicates.add(cb.equal(root.get("vehicle").get("id"), vehicleId));
            }
            if (status != null && !status.isBlank() && !status.equalsIgnoreCase("ALL")) {
                predicates.add(cb.equal(cb.upper(root.get("status")), status.trim().toUpperCase()));
            }
            if (maintenanceType != null && !maintenanceType.isBlank() && !maintenanceType.equalsIgnoreCase("ALL")) {
                predicates.add(cb.equal(cb.upper(root.get("maintenanceType")), maintenanceType.trim().toUpperCase()));
            }
            if (search != null && !search.isBlank()) {
                String term = "%" + search.trim().toLowerCase() + "%";
                Predicate workshopMatch = cb.like(cb.lower(root.get("workshop")), term);
                Predicate notesMatch = cb.like(cb.lower(root.get("notes")), term);
                Predicate vehicleMatch = cb.like(cb.lower(root.get("vehicle").get("vehicleNumber")), term);
                predicates.add(cb.or(workshopMatch, notesMatch, vehicleMatch));
            }
            return cb.and(predicates.toArray(new Predicate[0]));
        };

        return maintenanceRepository.findAll(spec, pageable)
                .map(MaintenanceResponse::fromEntity);
    }

    @Transactional(readOnly = true)
    public BigDecimal getTotalCostByVehicle(Long vehicleId) {
        return maintenanceRepository.sumTotalCostByVehicleId(vehicleId);
    }

    public void deleteMaintenance(Long id) {
        if (!maintenanceRepository.existsById(id)) {
            throw new ResourceNotFoundException("Maintenance record not found with ID: " + id);
        }
        maintenanceRepository.deleteById(id);
    }

    private String sanitize(String value) {
        return value != null ? value.trim() : null;
    }
}
