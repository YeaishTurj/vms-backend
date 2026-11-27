package com.vms.service;

import com.vms.dto.VehicleRequest;
import com.vms.dto.VehicleResponse;
import com.vms.entity.Driver;
import com.vms.entity.Vehicle;
import com.vms.exception.DuplicateVehicleNumberException;
import com.vms.exception.ResourceNotFoundException;
import com.vms.repository.DriverRepository;
import com.vms.repository.VehicleRepository;
import jakarta.persistence.criteria.Predicate;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * Service managing vehicle lifecycle, business rule validations, and data persistence.
 * Enforces business logic such as duplicate vehicle number prevention, safe DTO transformation,
 * driver assignment, and dynamic server-side search, filtering, and sorting.
 */
@Service
@Transactional
public class VehicleService {

    private final VehicleRepository vehicleRepository;
    private final DriverRepository driverRepository;
    private final com.vms.repository.VehicleDocumentRepository vehicleDocumentRepository;
    private final com.vms.repository.MaintenanceRecordRepository maintenanceRecordRepository;

    public VehicleService(VehicleRepository vehicleRepository,
                          DriverRepository driverRepository,
                          com.vms.repository.VehicleDocumentRepository vehicleDocumentRepository,
                          com.vms.repository.MaintenanceRecordRepository maintenanceRecordRepository) {
        this.vehicleRepository = vehicleRepository;
        this.driverRepository = driverRepository;
        this.vehicleDocumentRepository = vehicleDocumentRepository;
        this.maintenanceRecordRepository = maintenanceRecordRepository;
    }

    /**
     * Registers a new vehicle in the system.
     * Rejects creation if a vehicle with the same vehicle number already exists.
     *
     * @param request the vehicle registration request
     * @return the created VehicleResponse DTO
     * @throws DuplicateVehicleNumberException if the vehicle number is already registered
     */
    public VehicleResponse createVehicle(VehicleRequest request) {
        String vehicleNumber = sanitize(request.getVehicleNumber());

        if (vehicleRepository.existsByVehicleNumberIgnoreCase(vehicleNumber)) {
            throw new DuplicateVehicleNumberException(
                    "Vehicle number '" + vehicleNumber + "' is already registered."
            );
        }

        Driver driver = null;
        if (request.getDriverId() != null) {
            driver = driverRepository.findById(request.getDriverId()).orElse(null);
        }

        Vehicle vehicle = new Vehicle(
                vehicleNumber,
                sanitize(request.getCompany()),
                sanitize(request.getType()),
                sanitize(request.getBrand()),
                sanitize(request.getModel()),
                normalizeStatus(request.getStatus()),
                driver
        );

        Vehicle saved = vehicleRepository.save(vehicle);
        return VehicleResponse.fromEntity(saved);
    }

    /**
     * Updates an existing vehicle's information.
     * Rejects the update if the vehicle number is in use by another vehicle.
     *
     * @param id the ID of the vehicle to update
     * @param request the updated vehicle details
     * @return the updated VehicleResponse DTO
     * @throws ResourceNotFoundException if no vehicle exists with the given ID
     * @throws DuplicateVehicleNumberException if the vehicle number belongs to another vehicle
     */
    public VehicleResponse updateVehicle(Long id, VehicleRequest request) {
        Vehicle existingVehicle = vehicleRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Vehicle not found with ID: " + id));

        String newVehicleNumber = sanitize(request.getVehicleNumber());

        Optional<Vehicle> duplicateCandidate = vehicleRepository.findByVehicleNumberIgnoreCase(newVehicleNumber);
        if (duplicateCandidate.isPresent() && !duplicateCandidate.get().getId().equals(id)) {
            throw new DuplicateVehicleNumberException(
                    "Vehicle number '" + newVehicleNumber + "' is already registered to another vehicle."
            );
        }

        existingVehicle.setVehicleNumber(newVehicleNumber);
        existingVehicle.setCompany(sanitize(request.getCompany()));
        existingVehicle.setType(sanitize(request.getType()));
        existingVehicle.setBrand(sanitize(request.getBrand()));
        existingVehicle.setModel(sanitize(request.getModel()));
        existingVehicle.setStatus(normalizeStatus(request.getStatus()));

        if (request.getDriverId() != null) {
            Driver driver = driverRepository.findById(request.getDriverId())
                    .orElseThrow(() -> new ResourceNotFoundException("Driver not found with ID: " + request.getDriverId()));
            existingVehicle.setDriver(driver);
        }

        Vehicle updated = vehicleRepository.save(existingVehicle);
        return VehicleResponse.fromEntity(updated);
    }

    /**
     * Assigns a driver to a vehicle.
     */
    public VehicleResponse assignDriver(Long vehicleId, Long driverId) {
        Vehicle vehicle = vehicleRepository.findById(vehicleId)
                .orElseThrow(() -> new ResourceNotFoundException("Vehicle not found with ID: " + vehicleId));
        Driver driver = driverRepository.findById(driverId)
                .orElseThrow(() -> new ResourceNotFoundException("Driver not found with ID: " + driverId));

        vehicle.setDriver(driver);
        Vehicle updated = vehicleRepository.save(vehicle);
        return VehicleResponse.fromEntity(updated);
    }

    /**
     * Unassigns driver from vehicle.
     */
    public VehicleResponse unassignDriver(Long vehicleId) {
        Vehicle vehicle = vehicleRepository.findById(vehicleId)
                .orElseThrow(() -> new ResourceNotFoundException("Vehicle not found with ID: " + vehicleId));
        vehicle.setDriver(null);
        Vehicle updated = vehicleRepository.save(vehicle);
        return VehicleResponse.fromEntity(updated);
    }

    /**
     * Retrieves a vehicle by its unique ID.
     */
    @Transactional(readOnly = true)
    public VehicleResponse getVehicleById(Long id) {
        Vehicle vehicle = vehicleRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Vehicle not found with ID: " + id));
        return VehicleResponse.fromEntity(vehicle);
    }

    /**
     * Retrieves a paginated, sorted, and dynamically filtered list of vehicles.
     * Supports search across vehicle number, company, brand, model, and driver name.
     */
    @Transactional(readOnly = true)
    public Page<VehicleResponse> getVehicles(Pageable pageable, String search, String type, String status, Long driverId) {
        Specification<Vehicle> spec = (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();

            if (search != null && !search.isBlank()) {
                String term = "%" + search.trim().toLowerCase() + "%";
                Predicate numMatch = cb.like(cb.lower(root.get("vehicleNumber")), term);
                Predicate companyMatch = cb.like(cb.lower(root.get("company")), term);
                Predicate brandMatch = cb.like(cb.lower(root.get("brand")), term);
                Predicate modelMatch = cb.like(cb.lower(root.get("model")), term);
                Predicate typeMatch = cb.like(cb.lower(root.get("type")), term);
                Predicate driverMatch = cb.like(cb.lower(root.get("driver").get("fullName")), term);
                predicates.add(cb.or(numMatch, companyMatch, brandMatch, modelMatch, typeMatch, driverMatch));
            }

            if (type != null && !type.isBlank() && !type.equalsIgnoreCase("ALL")) {
                predicates.add(cb.equal(cb.lower(root.get("type")), type.trim().toLowerCase()));
            }

            if (status != null && !status.isBlank() && !status.equalsIgnoreCase("ALL")) {
                String normalized = status.trim().toLowerCase();
                if (normalized.contains("maintenance")) {
                    predicates.add(cb.or(
                            cb.equal(cb.lower(root.get("status")), "maintenance"),
                            cb.equal(cb.lower(root.get("status")), "under maintenance"),
                            cb.equal(cb.lower(root.get("status")), "under_maintenance")
                    ));
                } else {
                    predicates.add(cb.equal(cb.lower(root.get("status")), normalized));
                }
            }

            if (driverId != null) {
                if (driverId == -1L) {
                    predicates.add(cb.isNull(root.get("driver")));
                } else {
                    predicates.add(cb.equal(root.get("driver").get("id"), driverId));
                }
            }

            return cb.and(predicates.toArray(new Predicate[0]));
        };

        return vehicleRepository.findAll(spec, pageable)
                .map(VehicleResponse::fromEntity);
    }

    /**
     * Backward-compatible getVehicles method for tests/callers without search/filter params.
     */
    @Transactional(readOnly = true)
    public Page<VehicleResponse> getVehicles(Pageable pageable) {
        return getVehicles(pageable, null, null, null, null);
    }

    /**
     * Retrieves all registered vehicles as DTOs.
     */
    @Transactional(readOnly = true)
    public List<VehicleResponse> getAllVehicles() {
        return vehicleRepository.findAll().stream()
                .map(VehicleResponse::fromEntity)
                .collect(Collectors.toList());
    }

    /**
     * Deletes a vehicle by its ID.
     */
    public void deleteVehicle(Long id) {
        Vehicle vehicle = vehicleRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Vehicle not found with ID: " + id));
        vehicleDocumentRepository.deleteAll(vehicleDocumentRepository.findByVehicleIdOrderByExpiryDateAsc(id));
        maintenanceRecordRepository.deleteAll(maintenanceRecordRepository.findByVehicleIdOrderByMaintenanceDateDesc(id));
        vehicleRepository.delete(vehicle);
    }

    private String normalizeStatus(String status) {
        if (status == null || status.isBlank()) {
            return "Active";
        }
        return status.trim();
    }

    private String sanitize(String value) {
        return value != null ? value.trim() : null;
    }
}
