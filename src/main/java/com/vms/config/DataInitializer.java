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

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * Initializes default system user accounts, seed fleet vehicles, drivers,
 * documents with expiry dates, and maintenance records if database is fresh.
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
        if (driverRepository.count() == 0) {
            log.info("Initializing default fleet drivers...");
            List<Driver> drivers = List.of(
                    new Driver("James Rhodes", "DL-STRK-9001", "+1 (555) 019-2831", "rhodes@starkfleet.com", "ACTIVE", 12, LocalDate.now().plusYears(3), "Stark Tower Logistics, New York"),
                    new Driver("Harold Hogan", "DL-STRK-9002", "+1 (555) 014-9922", "happy@starkfleet.com", "ACTIVE", 15, LocalDate.now().plusYears(2), "10880 Malibu Point, CA"),
                    new Driver("Natasha Romanoff", "DL-STRK-9003", "+1 (555) 018-7744", "natasha@starkfleet.com", "ACTIVE", 9, LocalDate.now().plusYears(4), "Metro Operations, Brooklyn"),
                    new Driver("Sam Wilson", "DL-STRK-9004", "+1 (555) 017-3311", "sam@starkfleet.com", "ACTIVE", 7, LocalDate.now().plusYears(1), "Delacroix Terminal, LA"),
                    new Driver("Peter Parker", "DL-STRK-9005", "+1 (555) 012-5566", "peter@starkfleet.com", "ACTIVE", 3, LocalDate.now().plusYears(2), "Forest Hills, Queens, NY")
            );
            driverRepository.saveAll(drivers);
            log.info("5 default fleet drivers initialized.");
        }
    }

    private void initVehiclesAndAssignments() {
        if (vehicleRepository.count() == 0) {
            log.info("No vehicles found. Initializing fleet vehicles...");
            List<Driver> drivers = driverRepository.findAll();
            Driver d1 = drivers.size() > 0 ? drivers.get(0) : null;
            Driver d2 = drivers.size() > 1 ? drivers.get(1) : null;
            Driver d3 = drivers.size() > 2 ? drivers.get(2) : null;

            List<Vehicle> vehicles = List.of(
                    new Vehicle("STRK-SD-101", "Stark Industries", "Sedan", "Toyota", "Camry Hybrid", "Active", d1),
                    new Vehicle("STRK-SD-102", "Apex Logistics", "Sedan", "Honda", "Accord Touring", "Active", d2),
                    new Vehicle("STRK-SD-103", "Global Transit", "Sedan", "Tesla", "Model 3 Long Range", "Inactive"),
                    new Vehicle("STRK-SUV-201", "Stark Industries", "SUV", "Audi", "Q7 Quattro", "Active", d3),
                    new Vehicle("STRK-SUV-202", "Prime Fleet", "SUV", "BMW", "X5 xDrive40i", "Under Maintenance"),
                    new Vehicle("STRK-SUV-203", "City Dispatch", "SUV", "Ford", "Explorer Limited", "Active"),
                    new Vehicle("STRK-TR-301", "Apex Logistics", "Truck", "Freightliner", "Cascadia Evolution", "Active"),
                    new Vehicle("STRK-TR-302", "Pacific Freight", "Truck", "Volvo", "FH16 Globetrotter", "Active"),
                    new Vehicle("STRK-VN-401", "Metro Express", "Van", "Ford", "Transit 350 High Roof", "Active"),
                    new Vehicle("STRK-VN-402", "Stark Industries", "Van", "Mercedes-Benz", "Sprinter 2500 Cargo", "Active"),
                    new Vehicle("STRK-BS-501", "Global Transit", "Bus", "Volvo", "9700 Luxury Coach", "Active"),
                    new Vehicle("STRK-BS-502", "Metro Express", "Bus", "Scania", "Interlink HD", "Under Maintenance"),
                    new Vehicle("STRK-PK-601", "Prime Fleet", "Pickup", "Ford", "F-150 Lightning Pro", "Active"),
                    new Vehicle("STRK-PK-602", "Stark Industries", "Pickup", "Chevrolet", "Silverado 1500 RST", "Active"),
                    new Vehicle("STRK-PK-603", "Apex Logistics", "Pickup", "Toyota", "Hilux GR Sport", "Inactive"),
                    new Vehicle("STRK-MC-701", "Eco Courier", "Motorcycle", "Honda", "CB500X Dispatch", "Active"),
                    new Vehicle("STRK-MC-702", "City Dispatch", "Motorcycle", "Yamaha", "MT-07 Rapid Courier", "Active")
            );
            vehicleRepository.saveAll(vehicles);
            log.info("Default fleet vehicles initialized with driver assignments.");
        } else {
            // Assign drivers to existing vehicles if they don't have one
            List<Vehicle> vehicles = vehicleRepository.findAll();
            List<Driver> drivers = driverRepository.findAll();
            if (!drivers.isEmpty() && vehicles.stream().noneMatch(v -> v.getDriver() != null)) {
                for (int i = 0; i < Math.min(drivers.size(), vehicles.size()); i++) {
                    vehicles.get(i).setDriver(drivers.get(i));
                }
                vehicleRepository.saveAll(vehicles);
                log.info("Assigned drivers to existing fleet vehicles.");
            }
        }
    }

    private void initDocuments() {
        if (documentRepository.count() == 0) {
            log.info("Initializing fleet documents and expiry tracking data...");
            List<Vehicle> vehicles = vehicleRepository.findAll();
            if (vehicles.isEmpty()) return;

            LocalDate today = LocalDate.now();
            List<VehicleDocument> docs = new ArrayList<>();

            // 1. Vehicle 0: All valid documents
            Vehicle v0 = vehicles.get(0);
            docs.add(new VehicleDocument(v0, "REGISTRATION", "REG-STRK-001", today.minusMonths(6), today.plusMonths(18), "reg_strk_sd101.pdf", null, "application/pdf", 245000L, "Official BRTA Vehicle Registration"));
            docs.add(new VehicleDocument(v0, "INSURANCE", "INS-AIG-9921", today.minusMonths(3), today.plusMonths(9), "insurance_policy.pdf", null, "application/pdf", 512000L, "Comprehensive Commercial Fleet Policy"));
            docs.add(new VehicleDocument(v0, "TAX_TOKEN", "TAX-2026-881", today.minusMonths(11), today.plusMonths(1), "tax_token_2026.pdf", null, "application/pdf", 182000L, "Annual Road Tax Token"));
            docs.add(new VehicleDocument(v0, "FITNESS_CERTIFICATE", "FIT-BRTA-551", today.minusMonths(5), today.plusMonths(7), "fitness_cert.pdf", null, "application/pdf", 310000L, "Annual Fitness Inspection Certificate"));

            // 2. Vehicle 1: Expiring Soon document (within 30 days)
            if (vehicles.size() > 1) {
                Vehicle v1 = vehicles.get(1);
                docs.add(new VehicleDocument(v1, "INSURANCE", "INS-MET-4410", today.minusMonths(11), today.plusDays(12), "insurance_expiring.pdf", null, "application/pdf", 480000L, "Commercial Fleet Policy - Renewal Notice Pending"));
                docs.add(new VehicleDocument(v1, "REGISTRATION", "REG-STRK-002", today.minusMonths(8), today.plusMonths(16), "reg_accord.pdf", null, "application/pdf", 260000L, "Vehicle Registration Certificate"));
            }

            // 3. Vehicle 4 (Under Maintenance): Expired document + Expiring soon
            if (vehicles.size() > 4) {
                Vehicle v4 = vehicles.get(4);
                docs.add(new VehicleDocument(v4, "FITNESS_CERTIFICATE", "FIT-EXPIRED-99", today.minusMonths(13), today.minusDays(14), "fitness_expired.pdf", null, "application/pdf", 290000L, "Expired Fitness Certificate - Needs re-inspection at workshop"));
                docs.add(new VehicleDocument(v4, "TAX_TOKEN", "TAX-STRK-402", today.minusMonths(11), today.plusDays(8), "tax_token_urgent.pdf", null, "application/pdf", 195000L, "Road Tax Expiring in 8 days"));
            }

            // 4. Vehicle 6 (Truck): Valid documents
            if (vehicles.size() > 6) {
                Vehicle v6 = vehicles.get(6);
                docs.add(new VehicleDocument(v6, "REGISTRATION", "REG-TRK-301", today.minusMonths(4), today.plusMonths(20), "reg_cascadia.pdf", null, "application/pdf", 340000L, "Heavy Vehicle Commercial Registration"));
                docs.add(new VehicleDocument(v6, "INSURANCE", "INS-TRK-771", today.minusMonths(2), today.plusMonths(10), "insurance_truck.pdf", null, "application/pdf", 620000L, "Heavy Cargo Transport Insurance"));
            }

            documentRepository.saveAll(docs);
            log.info("Initialized {} vehicle documents across fleet (valid, expiring soon, expired).", docs.size());
        }
    }

    private void initMaintenanceRecords() {
        if (maintenanceRepository.count() == 0) {
            log.info("Initializing fleet maintenance records and service history...");
            List<Vehicle> vehicles = vehicleRepository.findAll();
            if (vehicles.isEmpty()) return;

            LocalDate today = LocalDate.now();
            List<MaintenanceRecord> records = new ArrayList<>();

            // Maintenance on vehicle 0 (Completed)
            Vehicle v0 = vehicles.get(0);
            records.add(new MaintenanceRecord(v0, today.minusMonths(2), "OIL_CHANGE", new BigDecimal("120.00"), "Stark Central Garage", "Synthetic oil change, new OEM filter installed.", "COMPLETED"));
            records.add(new MaintenanceRecord(v0, today.minusMonths(5), "SCHEDULED_SERVICE", new BigDecimal("350.00"), "Toyota Authorized Center", "20,000 km full factory maintenance & tire rotation.", "COMPLETED"));

            // Maintenance on vehicle 4 (In Progress -> Vehicle in Under Maintenance)
            if (vehicles.size() > 4) {
                Vehicle v4 = vehicles.get(4);
                records.add(new MaintenanceRecord(v4, today.minusDays(2), "BRAKE_REPAIR", new BigDecimal("480.00"), "Apex Performance Brakes", "Front and rear ceramic brake pads replacement and rotor machining.", "IN_PROGRESS"));
                records.add(new MaintenanceRecord(v4, today.minusMonths(4), "ENGINE_TUNE", new BigDecimal("650.00"), "Bavarian Motors Workshop", "Fuel injector cleaning and ignition coil overhaul.", "COMPLETED"));
            }

            // Maintenance on vehicle 6 (Truck - Scheduled Service)
            if (vehicles.size() > 6) {
                Vehicle v6 = vehicles.get(6);
                records.add(new MaintenanceRecord(v6, today.minusMonths(1), "TIRE_REPLACEMENT", new BigDecimal("1450.00"), "Goodyear Commercial Center", "Replaced 4 rear drive tires with high-mileage commercial tires.", "COMPLETED"));
            }

            // Maintenance on vehicle 11 (Bus - Under Maintenance)
            if (vehicles.size() > 11) {
                Vehicle v11 = vehicles.get(11);
                records.add(new MaintenanceRecord(v11, today.minusDays(1), "BATTERY_ELECTRICAL", new BigDecimal("820.00"), "Scania Fleet Workshop", "Alternator diagnostic and dual heavy-duty battery bank replacement.", "IN_PROGRESS"));
            }

            maintenanceRepository.saveAll(records);
            log.info("Initialized {} maintenance records across fleet.", records.size());
        }
    }
}
