package com.vms.service;

import com.vms.dto.DriverRequest;
import com.vms.dto.DriverResponse;
import com.vms.entity.Driver;
import com.vms.entity.Vehicle;
import com.vms.exception.DuplicateLicenseNumberException;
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

@Service
@Transactional
public class DriverService {

    private final DriverRepository driverRepository;
    private final VehicleRepository vehicleRepository;

    public DriverService(DriverRepository driverRepository, VehicleRepository vehicleRepository) {
        this.driverRepository = driverRepository;
        this.vehicleRepository = vehicleRepository;
    }

    public DriverResponse createDriver(DriverRequest request) {
        String licenseNumber = sanitize(request.getLicenseNumber());

        if (driverRepository.existsByLicenseNumberIgnoreCase(licenseNumber)) {
            throw new DuplicateLicenseNumberException(
                    "Driver license number '" + licenseNumber + "' is already registered."
            );
        }

        Driver driver = new Driver(
                sanitize(request.getFullName()),
                licenseNumber,
                sanitize(request.getPhone()),
                sanitize(request.getEmail()),
                request.getStatus() != null ? sanitize(request.getStatus().toUpperCase()) : "ACTIVE",
                request.getExperienceYears(),
                request.getLicenseExpiryDate(),
                sanitize(request.getAddress())
        );

        Driver saved = driverRepository.save(driver);
        return mapToResponseWithVehicle(saved);
    }

    public DriverResponse updateDriver(Long id, DriverRequest request) {
        Driver driver = driverRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Driver not found with ID: " + id));

        String licenseNumber = sanitize(request.getLicenseNumber());
        Optional<Driver> duplicate = driverRepository.findByLicenseNumberIgnoreCase(licenseNumber);
        if (duplicate.isPresent() && !duplicate.get().getId().equals(id)) {
            throw new DuplicateLicenseNumberException(
                    "Driver license number '" + licenseNumber + "' is already registered to another driver."
            );
        }

        driver.setFullName(sanitize(request.getFullName()));
        driver.setLicenseNumber(licenseNumber);
        driver.setPhone(sanitize(request.getPhone()));
        driver.setEmail(sanitize(request.getEmail()));
        if (request.getStatus() != null) {
            driver.setStatus(sanitize(request.getStatus().toUpperCase()));
        }
        driver.setExperienceYears(request.getExperienceYears());
        driver.setLicenseExpiryDate(request.getLicenseExpiryDate());
        driver.setAddress(sanitize(request.getAddress()));

        Driver updated = driverRepository.save(driver);
        return mapToResponseWithVehicle(updated);
    }

    @Transactional(readOnly = true)
    public DriverResponse getDriverById(Long id) {
        Driver driver = driverRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Driver not found with ID: " + id));
        return mapToResponseWithVehicle(driver);
    }

    @Transactional(readOnly = true)
    public Page<DriverResponse> getDrivers(Pageable pageable, String search, String status) {
        Specification<Driver> spec = (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();
            if (search != null && !search.isBlank()) {
                String term = "%" + search.trim().toLowerCase() + "%";
                Predicate nameMatch = cb.like(cb.lower(root.get("fullName")), term);
                Predicate licenseMatch = cb.like(cb.lower(root.get("licenseNumber")), term);
                Predicate phoneMatch = cb.like(cb.lower(root.get("phone")), term);
                predicates.add(cb.or(nameMatch, licenseMatch, phoneMatch));
            }
            if (status != null && !status.isBlank() && !status.equalsIgnoreCase("ALL")) {
                predicates.add(cb.equal(cb.upper(root.get("status")), status.trim().toUpperCase()));
            }
            return cb.and(predicates.toArray(new Predicate[0]));
        };

        return driverRepository.findAll(spec, pageable)
                .map(this::mapToResponseWithVehicle);
    }

    @Transactional(readOnly = true)
    public List<DriverResponse> getAllDrivers() {
        return driverRepository.findAll().stream()
                .map(this::mapToResponseWithVehicle)
                .collect(Collectors.toList());
    }

    public void deleteDriver(Long id) {
        Driver driver = driverRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Driver not found with ID: " + id));

        // Unassign any vehicles currently driven by this driver
        List<Vehicle> assignedVehicles = vehicleRepository.findAll().stream()
                .filter(v -> v.getDriver() != null && v.getDriver().getId().equals(id))
                .collect(Collectors.toList());
        for (Vehicle v : assignedVehicles) {
            v.setDriver(null);
            vehicleRepository.save(v);
        }

        driverRepository.delete(driver);
    }

    private DriverResponse mapToResponseWithVehicle(Driver driver) {
        DriverResponse res = DriverResponse.fromEntity(driver);
        if (driver != null) {
            vehicleRepository.findAll().stream()
                    .filter(v -> v.getDriver() != null && v.getDriver().getId().equals(driver.getId()))
                    .findFirst()
                    .ifPresent(v -> {
                        res.setAssignedVehicleId(v.getId());
                        res.setAssignedVehicleNumber(v.getVehicleNumber());
                    });
        }
        return res;
    }

    private String sanitize(String value) {
        return value != null ? value.trim() : null;
    }
}
