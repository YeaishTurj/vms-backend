package com.vms.repository;

import com.vms.entity.VehicleDocument;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

/**
 * Spring Data JPA repository for the {@link VehicleDocument} entity.
 * Provides query methods for vehicle document tracking and expiry detection.
 */
@Repository
public interface VehicleDocumentRepository extends JpaRepository<VehicleDocument, Long>, JpaSpecificationExecutor<VehicleDocument> {

    List<VehicleDocument> findByVehicleIdOrderByExpiryDateAsc(Long vehicleId);

    List<VehicleDocument> findByExpiryDateBefore(LocalDate date);

    List<VehicleDocument> findByExpiryDateBetweenOrderByExpiryDateAsc(LocalDate startDate, LocalDate endDate);

    long countByExpiryDateBefore(LocalDate date);

    long countByExpiryDateBetween(LocalDate startDate, LocalDate endDate);

    long countByExpiryDateAfter(LocalDate date);

    @Query("SELECT d FROM VehicleDocument d JOIN FETCH d.vehicle WHERE d.expiryDate <= :cutoffDate ORDER BY d.expiryDate ASC")
    List<VehicleDocument> findUrgentDocuments(@Param("cutoffDate") LocalDate cutoffDate);
}
