package com.vms.controller;

import com.vms.dto.MaintenanceRequest;
import com.vms.dto.MaintenanceResponse;
import com.vms.service.MaintenanceService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.math.BigDecimal;
import java.net.URI;
import java.util.List;

@RestController
@RequestMapping
public class MaintenanceController {

    private final MaintenanceService maintenanceService;

    public MaintenanceController(MaintenanceService maintenanceService) {
        this.maintenanceService = maintenanceService;
    }

    // Fleet-wide paginated maintenance list
    @GetMapping({"/maintenance", "/api/v1/maintenance"})
    public ResponseEntity<Page<MaintenanceResponse>> getAllMaintenance(
            @RequestParam(name = "page", defaultValue = "0") int page,
            @RequestParam(name = "size", defaultValue = "10") int size,
            @RequestParam(name = "sort", defaultValue = "maintenanceDate,desc") String sort,
            @RequestParam(name = "vehicleId", required = false) Long vehicleId,
            @RequestParam(name = "status", required = false) String status,
            @RequestParam(name = "type", required = false) String type,
            @RequestParam(name = "search", required = false) String search
    ) {
        Sort sortSpec = parseSort(sort);
        Pageable pageable = PageRequest.of(page, size, sortSpec);
        return ResponseEntity.ok(maintenanceService.getAllMaintenance(pageable, vehicleId, status, type, search));
    }

    // Vehicle-specific maintenance history
    @GetMapping({"/vehicles/{vehicleId}/maintenance", "/api/v1/vehicles/{vehicleId}/maintenance"})
    public ResponseEntity<List<MaintenanceResponse>> getMaintenanceByVehicle(@PathVariable Long vehicleId) {
        return ResponseEntity.ok(maintenanceService.getMaintenanceByVehicle(vehicleId));
    }

    @GetMapping({"/vehicles/{vehicleId}/maintenance/total-cost", "/api/v1/vehicles/{vehicleId}/maintenance/total-cost"})
    public ResponseEntity<BigDecimal> getTotalCostByVehicle(@PathVariable Long vehicleId) {
        return ResponseEntity.ok(maintenanceService.getTotalCostByVehicle(vehicleId));
    }

    @PostMapping({"/vehicles/{vehicleId}/maintenance", "/api/v1/vehicles/{vehicleId}/maintenance"})
    public ResponseEntity<MaintenanceResponse> createVehicleMaintenance(
            @PathVariable Long vehicleId,
            @Valid @RequestBody MaintenanceRequest request
    ) {
        MaintenanceResponse created = maintenanceService.createMaintenance(vehicleId, request);
        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(created.getId())
                .toUri();
        return ResponseEntity.created(location).body(created);
    }

    @PostMapping({"/maintenance", "/api/v1/maintenance"})
    public ResponseEntity<MaintenanceResponse> createMaintenance(@Valid @RequestBody MaintenanceRequest request) {
        if (request.getVehicleId() == null) {
            throw new IllegalArgumentException("vehicleId is required to record maintenance.");
        }
        MaintenanceResponse created = maintenanceService.createMaintenance(request.getVehicleId(), request);
        return ResponseEntity.ok(created);
    }

    @GetMapping({"/maintenance/{id}", "/api/v1/maintenance/{id}"})
    public ResponseEntity<MaintenanceResponse> getMaintenanceById(@PathVariable Long id) {
        return ResponseEntity.ok(maintenanceService.getMaintenanceById(id));
    }

    @PutMapping({"/maintenance/{id}", "/api/v1/maintenance/{id}"})
    public ResponseEntity<MaintenanceResponse> updateMaintenance(
            @PathVariable Long id,
            @Valid @RequestBody MaintenanceRequest request
    ) {
        return ResponseEntity.ok(maintenanceService.updateMaintenance(id, request));
    }

    @DeleteMapping({"/maintenance/{id}", "/api/v1/maintenance/{id}"})
    public ResponseEntity<Void> deleteMaintenance(@PathVariable Long id) {
        maintenanceService.deleteMaintenance(id);
        return ResponseEntity.noContent().build();
    }

    private Sort parseSort(String sort) {
        if (sort == null || sort.isBlank()) {
            return Sort.by(Sort.Direction.DESC, "maintenanceDate");
        }
        String[] parts = sort.split(",");
        String property = parts[0].trim();
        Sort.Direction direction = (parts.length > 1 && parts[1].trim().equalsIgnoreCase("asc"))
                ? Sort.Direction.ASC
                : Sort.Direction.DESC;
        return Sort.by(direction, property);
    }
}
