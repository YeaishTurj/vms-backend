package com.vms.repository;

import com.vms.entity.MaintenanceRecord;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.util.List;

/**
 * Spring Data JPA repository for the {@link MaintenanceRecord} entity.
 * Provides query methods for maintenance history and fleet maintenance statistics.
 */
@Repository
public interface MaintenanceRecordRepository extends JpaRepository<MaintenanceRecord, Long>, JpaSpecificationExecutor<MaintenanceRecord> {

    List<MaintenanceRecord> findByVehicleIdOrderByMaintenanceDateDesc(Long vehicleId);

    long countByStatusIgnoreCase(String status);

    @Query("SELECT COALESCE(SUM(m.cost), 0) FROM MaintenanceRecord m")
    BigDecimal sumTotalCost();

    @Query("SELECT COALESCE(SUM(m.cost), 0) FROM MaintenanceRecord m WHERE m.vehicle.id = :vehicleId")
    BigDecimal sumTotalCostByVehicleId(@Param("vehicleId") Long vehicleId);

    @Query("SELECT m FROM MaintenanceRecord m JOIN FETCH m.vehicle ORDER BY m.maintenanceDate DESC")
    List<MaintenanceRecord> findRecentMaintenanceRecords();
}
