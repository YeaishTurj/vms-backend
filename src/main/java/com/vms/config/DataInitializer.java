package com.vms.config;

import com.vms.entity.Driver;
import com.vms.entity.MaintenanceRecord;
import com.vms.entity.User;
import com.vms.entity.Vehicle;
import com.vms.entity.VehicleDocument;
import com.vms.repository.DriverRepository;
import com.vms.repository.MaintenanceRecordRepository;
import com.vms.repository.UserRepository;
import com.vms.repository.VehicleDocumentRepository;
import com.vms.repository.VehicleRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * Initializes default system user accounts, seed fleet vehicles, drivers,
 * documents with expiry dates, and maintenance records idempotently.
 */
@Component
public class DataInitializer implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(DataInitializer.class);

    private final UserRepository userRepository;
    private final VehicleRepository vehicleRepository;
    private final DriverRepository driverRepository;
    private final VehicleDocumentRepository documentRepository;
    private final MaintenanceRecordRepository maintenanceRepository;
    private final PasswordEncoder passwordEncoder;

    public DataInitializer(UserRepository userRepository,
                           VehicleRepository vehicleRepository,
                           DriverRepository driverRepository,
                           VehicleDocumentRepository documentRepository,
                           MaintenanceRecordRepository maintenanceRepository,
                           PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.vehicleRepository = vehicleRepository;
        this.driverRepository = driverRepository;
        this.documentRepository = documentRepository;
        this.maintenanceRepository = maintenanceRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    @Transactional
    public void run(String... args) {
        initUsers();
        initDrivers();
        initVehiclesAndAssignments();
        initDocuments();
        initMaintenanceRecords();
    }

    private void initUsers() {
        if (userRepository.count() == 0) {
            log.info("No users found. Initializing default system accounts...");
            userRepository.save(new User("admin", passwordEncoder.encode("admin123"), "admin@vms.corp", "ROLE_ADMIN"));
            userRepository.save(new User("user", passwordEncoder.encode("user123"), "user@vms.corp", "ROLE_USER"));
            log.info("Default user accounts successfully initialized.");
        }
    }

    private void initDrivers() {
        List<Driver> seedDrivers = List.of(
                new Driver("James Rhodes", "DL-STRK-9001", "+1 (555) 019-2831", "rhodes@starkfleet.com", "ACTIVE", 12, LocalDate.now().plusYears(3), "Stark Tower Logistics, New York"),
                new Driver("Harold Hogan", "DL-STRK-9002", "+1 (555) 014-9922", "happy@starkfleet.com", "ACTIVE", 15, LocalDate.now().plusYears(2), "10880 Malibu Point, CA"),
                new Driver("Natasha Romanoff", "DL-STRK-9003", "+1 (555) 018-7744", "natasha@starkfleet.com", "ACTIVE", 9, LocalDate.now().plusYears(4), "Metro Operations, Brooklyn"),
                new Driver("Sam Wilson", "DL-STRK-9004", "+1 (555) 017-3311", "sam@starkfleet.com", "ACTIVE", 7, LocalDate.now().plusYears(1), "Delacroix Terminal, LA"),
                new Driver("Peter Parker", "DL-STRK-9005", "+1 (555) 012-5566", "peter@starkfleet.com", "ACTIVE", 3, LocalDate.now().plusYears(2), "Forest Hills, Queens, NY"),
                new Driver("Wanda Maximoff", "DL-STRK-9006", "+1 (555) 016-4401", "wanda@starkfleet.com", "ACTIVE", 6, LocalDate.now().plusYears(3), "Westview Depot, NJ"),
                new Driver("Scott Lang", "DL-STRK-9007", "+1 (555) 015-8820", "scott@starkfleet.com", "ACTIVE", 5, LocalDate.now().plusMonths(18), "San Francisco Hub, CA"),
                new Driver("Bruce Banner", "DL-STRK-9008", "+1 (555) 013-7190", "bruce@starkfleet.com", "ON_LEAVE", 11, LocalDate.now().plusYears(2), "Culver Logistics Park, VA"),
                new Driver("Carol Danvers", "DL-STRK-9009", "+1 (555) 011-9045", "carol@starkfleet.com", "ACTIVE", 10, LocalDate.now().plusYears(4), "Lowell Fleet Station, MA"),
                new Driver("Bucky Barnes", "DL-STRK-9010", "+1 (555) 018-6211", "bucky@starkfleet.com", "ON_LEAVE", 14, LocalDate.now().plusMonths(10), "Brooklyn Terminal, NY"),
                new Driver("Clint Barton", "DL-STRK-9011", "+1 (555) 019-3022", "clint@starkfleet.com", "SUSPENDED", 8, LocalDate.now().plusMonths(6), "Waverly Dispatch, IA"),
                new Driver("Nick Fury", "DL-STRK-9012", "+1 (555) 010-0001", "fury@starkfleet.com", "INACTIVE", 20, LocalDate.now().plusYears(5), "Helicarrier Command, DC"),
                new Driver("Shuri Udaku", "DL-STRK-9013", "+1 (555) 017-9910", "shuri@starkfleet.com", "ACTIVE", 4, LocalDate.now().plusYears(3), "Oakland Tech Depot, CA")
        );

        int added = 0;
        for (Driver driver : seedDrivers) {
            if (!driverRepository.existsByLicenseNumberIgnoreCase(driver.getLicenseNumber())) {
                driverRepository.save(driver);
                added++;
            }
        }
        if (added > 0) {
            log.info("Initialized {} fleet drivers across ACTIVE, ON_LEAVE, SUSPENDED, and INACTIVE statuses.", added);
        }
    }

    private void initVehiclesAndAssignments() {
        List<Driver> allDrivers = driverRepository.findAll();
        Driver d1 = allDrivers.size() > 0 ? allDrivers.get(0) : null;
        Driver d2 = allDrivers.size() > 1 ? allDrivers.get(1) : null;
        Driver d3 = allDrivers.size() > 2 ? allDrivers.get(2) : null;
        Driver d4 = allDrivers.size() > 3 ? allDrivers.get(3) : null;
        Driver d5 = allDrivers.size() > 4 ? allDrivers.get(4) : null;
        Driver d6 = allDrivers.size() > 5 ? allDrivers.get(5) : null;
        Driver d7 = allDrivers.size() > 6 ? allDrivers.get(6) : null;
        Driver d9 = allDrivers.size() > 8 ? allDrivers.get(8) : null;

        List<Vehicle> seedVehicles = List.of(
                new Vehicle("STRK-SD-101", "Stark Industries", "Sedan", "Toyota", "Camry Hybrid", "Active", d1),
                new Vehicle("STRK-SD-102", "Apex Logistics", "Sedan", "Honda", "Accord Touring", "Active", d2),
                new Vehicle("STRK-SD-103", "Global Transit", "Sedan", "Tesla", "Model 3 Long Range", "Inactive"),
                new Vehicle("STRK-SUV-201", "Stark Industries", "SUV", "Audi", "Q7 Quattro", "Active", d3),
                new Vehicle("STRK-SUV-202", "Prime Fleet", "SUV", "BMW", "X5 xDrive40i", "Under Maintenance"),
                new Vehicle("STRK-SUV-203", "City Dispatch", "SUV", "Ford", "Explorer Limited", "Active", d4),
                new Vehicle("STRK-TR-301", "Apex Logistics", "Truck", "Freightliner", "Cascadia Evolution", "Active", d5),
                new Vehicle("STRK-TR-302", "Pacific Freight", "Truck", "Volvo", "FH16 Globetrotter", "Active", d6),
                new Vehicle("STRK-VN-401", "Metro Express", "Van", "Ford", "Transit 350 High Roof", "Active", d7),
                new Vehicle("STRK-VN-402", "Stark Industries", "Van", "Mercedes-Benz", "Sprinter 2500 Cargo", "Active"),
                new Vehicle("STRK-BS-501", "Global Transit", "Bus", "Volvo", "9700 Luxury Coach", "Active", d9),
                new Vehicle("STRK-BS-502", "Metro Express", "Bus", "Scania", "Interlink HD", "Under Maintenance"),
                new Vehicle("STRK-PK-601", "Prime Fleet", "Pickup", "Ford", "F-150 Lightning Pro", "Active"),
                new Vehicle("STRK-PK-602", "Stark Industries", "Pickup", "Chevrolet", "Silverado 1500 RST", "Active"),
                new Vehicle("STRK-PK-603", "Apex Logistics", "Pickup", "Toyota", "Hilux GR Sport", "Inactive"),
                new Vehicle("STRK-MC-701", "Eco Courier", "Motorcycle", "Honda", "CB500X Dispatch", "Active"),
                new Vehicle("STRK-MC-702", "City Dispatch", "Motorcycle", "Yamaha", "MT-07 Rapid Courier", "Active")
        );

        int added = 0;
        for (Vehicle v : seedVehicles) {
            if (!vehicleRepository.existsByVehicleNumberIgnoreCase(v.getVehicleNumber())) {
                vehicleRepository.save(v);
                added++;
            }
        }
        if (added > 0) {
            log.info("Initialized {} fleet vehicles across all 7 vehicle types.", added);
        }

        // Ensure several vehicles have drivers assigned if fewer than 6 are assigned
        List<Vehicle> currentVehicles = vehicleRepository.findAll();
        long assignedCount = currentVehicles.stream().filter(v -> v.getDriver() != null).count();
        if (assignedCount < 6 && !allDrivers.isEmpty()) {
            List<Driver> activeDrivers = allDrivers.stream()
                    .filter(d -> "ACTIVE".equalsIgnoreCase(d.getStatus()))
                    .collect(Collectors.toList());
            Set<Long> assignedDriverIds = currentVehicles.stream()
                    .filter(v -> v.getDriver() != null)
                    .map(v -> v.getDriver().getId())
                    .collect(Collectors.toSet());
            int dIdx = 0;
            for (Vehicle v : currentVehicles) {
                if (v.getDriver() == null && "Active".equalsIgnoreCase(v.getStatus())) {
                    while (dIdx < activeDrivers.size() && assignedDriverIds.contains(activeDrivers.get(dIdx).getId())) {
                        dIdx++;
                    }
                    if (dIdx < activeDrivers.size()) {
                        v.setDriver(activeDrivers.get(dIdx));
                        assignedDriverIds.add(activeDrivers.get(dIdx).getId());
                        vehicleRepository.save(v);
                        dIdx++;
                    }
                }
            }
        }
    }

    private void initDocuments() {
        List<Vehicle> vehicles = vehicleRepository.findAll();
        if (vehicles.isEmpty()) return;

        Set<String> existingDocNumbers = documentRepository.findAll().stream()
                .map(VehicleDocument::getDocumentNumber)
                .filter(n -> n != null && !n.isBlank())
                .collect(Collectors.toSet());

        LocalDate today = LocalDate.now();
        List<VehicleDocument> candidates = new ArrayList<>();

        Vehicle v0 = vehicles.get(0);
        Vehicle v1 = vehicles.size() > 1 ? vehicles.get(1) : v0;
        Vehicle v2 = vehicles.size() > 2 ? vehicles.get(2) : v0;
        Vehicle v3 = vehicles.size() > 3 ? vehicles.get(3) : v0;
        Vehicle v4 = vehicles.size() > 4 ? vehicles.get(4) : v0;
        Vehicle v5 = vehicles.size() > 5 ? vehicles.get(5) : v0;
        Vehicle v6 = vehicles.size() > 6 ? vehicles.get(6) : v0;
        Vehicle v7 = vehicles.size() > 7 ? vehicles.get(7) : v0;
        Vehicle v8 = vehicles.size() > 8 ? vehicles.get(8) : v0;
        Vehicle v10 = vehicles.size() > 10 ? vehicles.get(10) : v0;
        Vehicle v11 = vehicles.size() > 11 ? vehicles.get(11) : v0;
        Vehicle v12 = vehicles.size() > 12 ? vehicles.get(12) : v0;

        candidates.add(new VehicleDocument(v0, "REGISTRATION", "REG-STRK-001", today.minusMonths(6), today.plusMonths(18), "reg_strk_sd101.pdf", null, "application/pdf", 245000L, "Official BRTA Vehicle Registration"));
        candidates.add(new VehicleDocument(v0, "INSURANCE", "INS-AIG-9921", today.minusMonths(3), today.plusMonths(9), "insurance_policy.pdf", null, "application/pdf", 512000L, "Comprehensive Commercial Fleet Policy"));
        candidates.add(new VehicleDocument(v0, "TAX_TOKEN", "TAX-2026-881", today.minusMonths(11), today.plusMonths(1), "tax_token_2026.pdf", null, "application/pdf", 182000L, "Annual Road Tax Token"));
        candidates.add(new VehicleDocument(v0, "FITNESS_CERTIFICATE", "FIT-BRTA-551", today.minusMonths(5), today.plusMonths(7), "fitness_cert.pdf", null, "application/pdf", 310000L, "Annual Fitness Inspection Certificate"));

        candidates.add(new VehicleDocument(v1, "INSURANCE", "INS-MET-4410", today.minusMonths(11), today.plusDays(12), "insurance_expiring.pdf", null, "application/pdf", 480000L, "Commercial Fleet Policy - Renewal Notice Pending"));
        candidates.add(new VehicleDocument(v1, "REGISTRATION", "REG-STRK-002", today.minusMonths(8), today.plusMonths(16), "reg_accord.pdf", null, "application/pdf", 260000L, "Vehicle Registration Certificate"));

        candidates.add(new VehicleDocument(v2, "REGISTRATION", "REG-STRK-003", today.minusMonths(14), today.minusDays(32), "reg_model3_expired.pdf", null, "application/pdf", 215000L, "Expired registration on decommissioned sedan"));
        candidates.add(new VehicleDocument(v3, "TAX_TOKEN", "TAX-STRK-201", today.minusMonths(4), today.plusMonths(8), "tax_q7_2026.pdf", null, "application/pdf", 174000L, "Valid commercial SUV road tax"));
        candidates.add(new VehicleDocument(v3, "OTHER", "PRM-STRK-201", today.minusMonths(2), null, "executive_pass_q7.pdf", null, "application/pdf", 128000L, "Permanent Corporate Campus Access Permit (No Expiry)"));

        candidates.add(new VehicleDocument(v4, "FITNESS_CERTIFICATE", "FIT-EXPIRED-99", today.minusMonths(13), today.minusDays(14), "fitness_expired.pdf", null, "application/pdf", 290000L, "Expired Fitness Certificate - Needs re-inspection at workshop"));
        candidates.add(new VehicleDocument(v4, "TAX_TOKEN", "TAX-STRK-402", today.minusMonths(11), today.plusDays(8), "tax_token_urgent.pdf", null, "application/pdf", 195000L, "Road Tax Expiring in 8 days"));

        candidates.add(new VehicleDocument(v5, "INSURANCE", "INS-STRK-203", today.minusMonths(11), today.plusDays(22), "insurance_explorer.pdf", null, "application/pdf", 410000L, "Annual commercial liability coverage expiring soon"));
        candidates.add(new VehicleDocument(v6, "REGISTRATION", "REG-TRK-301", today.minusMonths(4), today.plusMonths(20), "reg_cascadia.pdf", null, "application/pdf", 340000L, "Heavy Vehicle Commercial Registration"));
        candidates.add(new VehicleDocument(v6, "INSURANCE", "INS-TRK-771", today.minusMonths(2), today.plusMonths(10), "insurance_truck.pdf", null, "application/pdf", 620000L, "Heavy Cargo Transport Insurance"));
        candidates.add(new VehicleDocument(v7, "OTHER", "RTE-TRK-302", today.minusMonths(10), today.plusDays(5), "interstate_route_permit.pdf", null, "application/pdf", 275000L, "Interstate Freight Route Permit - Urgent renewal"));
        candidates.add(new VehicleDocument(v8, "FITNESS_CERTIFICATE", "FIT-VN-401", today.minusMonths(3), today.plusMonths(9), "fitness_transit.pdf", null, "application/pdf", 298000L, "Annual Van Safety & Emissions Inspection"));
        candidates.add(new VehicleDocument(v10, "INSURANCE", "INS-BUS-501", today.minusMonths(1), today.plusMonths(11), "coach_passenger_ins.pdf", null, "application/pdf", 740000L, "Passenger Coach Commercial Liability Insurance"));
        candidates.add(new VehicleDocument(v11, "TAX_TOKEN", "TAX-BUS-502", today.minusMonths(13), today.minusDays(6), "tax_scania_expired.pdf", null, "application/pdf", 205000L, "Expired coach road tax - grounded for repair & renewal"));
        candidates.add(new VehicleDocument(v12, "OTHER", "WAR-EV-601", today.minusMonths(6), null, "ev_battery_warranty.pdf", null, "application/pdf", 360000L, "Factory EV Fleet Compliance Dossier"));

        int added = 0;
        for (VehicleDocument doc : candidates) {
            if (doc.getDocumentNumber() != null && !existingDocNumbers.contains(doc.getDocumentNumber())) {
                documentRepository.save(doc);
                existingDocNumbers.add(doc.getDocumentNumber());
                added++;
            }
        }
        if (added > 0) {
            log.info("Initialized {} vehicle documents across all types and expiry states.", added);
        }
    }

    private void initMaintenanceRecords() {
        List<Vehicle> vehicles = vehicleRepository.findAll();
        if (vehicles.isEmpty()) return;

        Set<String> existingKeys = new HashSet<>();
        for (MaintenanceRecord r : maintenanceRepository.findRecentMaintenanceRecords()) {
            if (r.getVehicle() != null) {
                existingKeys.add(r.getVehicle().getVehicleNumber() + "|" + r.getMaintenanceType() + "|" + r.getWorkshop());
            }
        }

        LocalDate today = LocalDate.now();
        List<MaintenanceRecord> candidates = new ArrayList<>();

        Vehicle v0 = vehicles.get(0);
        Vehicle v1 = vehicles.size() > 1 ? vehicles.get(1) : v0;
        Vehicle v2 = vehicles.size() > 2 ? vehicles.get(2) : v0;
        Vehicle v3 = vehicles.size() > 3 ? vehicles.get(3) : v0;
        Vehicle v4 = vehicles.size() > 4 ? vehicles.get(4) : v0;
        Vehicle v5 = vehicles.size() > 5 ? vehicles.get(5) : v0;
        Vehicle v6 = vehicles.size() > 6 ? vehicles.get(6) : v0;
        Vehicle v7 = vehicles.size() > 7 ? vehicles.get(7) : v0;
        Vehicle v8 = vehicles.size() > 8 ? vehicles.get(8) : v0;
        Vehicle v9 = vehicles.size() > 9 ? vehicles.get(9) : v0;
        Vehicle v10 = vehicles.size() > 10 ? vehicles.get(10) : v0;
        Vehicle v11 = vehicles.size() > 11 ? vehicles.get(11) : v0;
        Vehicle v12 = vehicles.size() > 12 ? vehicles.get(12) : v0;
        Vehicle v15 = vehicles.size() > 15 ? vehicles.get(15) : v0;

        candidates.add(new MaintenanceRecord(v0, today.minusMonths(2), "OIL_CHANGE", new BigDecimal("120.00"), "Stark Central Garage", "Synthetic oil change, new OEM filter installed.", "COMPLETED"));
        candidates.add(new MaintenanceRecord(v0, today.minusMonths(5), "SCHEDULED_SERVICE", new BigDecimal("350.00"), "Toyota Authorized Center", "20,000 km full factory maintenance & tire rotation.", "COMPLETED"));
        candidates.add(new MaintenanceRecord(v1, today.minusDays(18), "INSPECTION", new BigDecimal("95.00"), "Apex Safety Inspection Hub", "Pre-winter multi-point brake, suspension, and lighting check.", "COMPLETED"));
        candidates.add(new MaintenanceRecord(v2, today.minusDays(25), "BATTERY_ELECTRICAL", new BigDecimal("210.00"), "EV Diagnostics Lab", "12V auxiliary battery check prior to storage.", "CANCELLED"));
        candidates.add(new MaintenanceRecord(v3, today.plusDays(5), "SCHEDULED_SERVICE", new BigDecimal("420.00"), "Audi Fleet Service", "30,000 km Quattro drivetrain inspection booked.", "SCHEDULED"));
        candidates.add(new MaintenanceRecord(v4, today.minusDays(2), "BRAKE_REPAIR", new BigDecimal("480.00"), "Apex Performance Brakes", "Front and rear ceramic brake pads replacement and rotor machining.", "IN_PROGRESS"));
        candidates.add(new MaintenanceRecord(v4, today.minusMonths(4), "ENGINE_TUNE", new BigDecimal("650.00"), "Bavarian Motors Workshop", "Fuel injector cleaning and ignition coil overhaul.", "COMPLETED"));
        candidates.add(new MaintenanceRecord(v5, today.minusDays(10), "BODY_WORK", new BigDecimal("740.00"), "Metro Collision & Paint", "Rear bumper dent repair and protective clear coat.", "COMPLETED"));
        candidates.add(new MaintenanceRecord(v6, today.minusMonths(1), "TIRE_REPLACEMENT", new BigDecimal("1450.00"), "Goodyear Commercial Center", "Replaced 4 rear drive tires with high-mileage commercial tires.", "COMPLETED"));
        candidates.add(new MaintenanceRecord(v7, today.plusDays(12), "INSPECTION", new BigDecimal("310.00"), "Pacific Heavy Fleet Center", "Annual DOT heavy cargo safety certification.", "SCHEDULED"));
        candidates.add(new MaintenanceRecord(v8, today.minusDays(14), "OIL_CHANGE", new BigDecimal("165.00"), "Metro Express Garage", "Diesel synthetic oil & fuel water separator filter.", "COMPLETED"));
        candidates.add(new MaintenanceRecord(v9, today.minusDays(8), "OTHER", new BigDecimal("290.00"), "Cargo Upfitters Ltd", "Cargo bay shelving anchor reinforcement and LED strip upgrade.", "COMPLETED"));
        candidates.add(new MaintenanceRecord(v10, today.minusMonths(3), "TIRE_REPLACEMENT", new BigDecimal("1890.00"), "Bridgestone Coach Center", "Heavy coach steer-axle tire pair replacement & alignment.", "COMPLETED"));
        candidates.add(new MaintenanceRecord(v11, today.minusDays(1), "BATTERY_ELECTRICAL", new BigDecimal("820.00"), "Scania Fleet Workshop", "Alternator diagnostic and dual heavy-duty battery bank replacement.", "IN_PROGRESS"));
        candidates.add(new MaintenanceRecord(v12, today.plusDays(7), "ENGINE_TUNE", new BigDecimal("260.00"), "Prime EV Fleet Center", "High-voltage thermal coolant loop flush scheduled.", "SCHEDULED"));
        candidates.add(new MaintenanceRecord(v15, today.minusDays(20), "BRAKE_REPAIR", new BigDecimal("110.00"), "MotoCare Dispatch Bay", "Front caliper bleed and sintered pad replacement.", "COMPLETED"));

        int added = 0;
        for (MaintenanceRecord rec : candidates) {
            String key = rec.getVehicle().getVehicleNumber() + "|" + rec.getMaintenanceType() + "|" + rec.getWorkshop();
            if (!existingKeys.contains(key)) {
                maintenanceRepository.save(rec);
                existingKeys.add(key);
                added++;
            }
        }
        if (added > 0) {
            log.info("Initialized {} maintenance records across all types and statuses.", added);
        }
    }
}
