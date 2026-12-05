package com.vms.service;

import com.vms.dto.VehicleDocumentRequest;
import com.vms.dto.VehicleDocumentResponse;
import com.vms.entity.Vehicle;
import com.vms.entity.VehicleDocument;
import com.vms.exception.ResourceNotFoundException;
import com.vms.repository.VehicleDocumentRepository;
import com.vms.repository.VehicleRepository;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@Transactional
public class VehicleDocumentService {

    private static final String UPLOAD_DIR = "./uploads/documents";

    private final VehicleDocumentRepository documentRepository;
    private final VehicleRepository vehicleRepository;

    public VehicleDocumentService(VehicleDocumentRepository documentRepository, VehicleRepository vehicleRepository) {
        this.documentRepository = documentRepository;
        this.vehicleRepository = vehicleRepository;
    }

    public VehicleDocumentResponse createDocument(Long vehicleId, VehicleDocumentRequest request, MultipartFile file) {
        Vehicle vehicle = vehicleRepository.findById(vehicleId)
                .orElseThrow(() -> new ResourceNotFoundException("Vehicle not found with ID: " + vehicleId));

        String fileName = null;
        String filePath = null;
        String fileType = null;
        Long fileSize = null;

        if (file != null && !file.isEmpty()) {
            try {
                Path uploadPath = resolveUploadDirectory();

                String originalFilename = file.getOriginalFilename();
                String ext = originalFilename != null && originalFilename.contains(".")
                        ? originalFilename.substring(originalFilename.lastIndexOf("."))
                        : "";
                String storedName = "doc_" + vehicleId + "_" + UUID.randomUUID().toString().substring(0, 8) + ext;
                Path targetLocation = uploadPath.resolve(storedName).normalize();
                Files.copy(file.getInputStream(), targetLocation, StandardCopyOption.REPLACE_EXISTING);

                fileName = originalFilename != null ? originalFilename : storedName;
                filePath = targetLocation.toString();
                fileType = resolveContentType(fileName, file.getContentType());
                fileSize = file.getSize();
            } catch (IOException ex) {
                throw new RuntimeException("Could not store uploaded document file: " + ex.getMessage(), ex);
            }
        } else if (request.getFileName() != null) {
            fileName = request.getFileName();
            filePath = request.getFilePath();
            fileType = request.getFileType();
            fileSize = request.getFileSize();
        }

        VehicleDocument document = new VehicleDocument(
                vehicle,
                sanitize(request.getDocumentType().toUpperCase()),
                sanitize(request.getDocumentNumber()),
                request.getIssueDate(),
                request.getExpiryDate(),
                fileName,
                filePath,
                fileType,
                fileSize,
                sanitize(request.getNotes())
        );

        VehicleDocument saved = documentRepository.save(document);
        return VehicleDocumentResponse.fromEntity(saved);
    }

    @Transactional(readOnly = true)
    public List<VehicleDocumentResponse> getDocumentsByVehicle(Long vehicleId) {
        if (!vehicleRepository.existsById(vehicleId)) {
            throw new ResourceNotFoundException("Vehicle not found with ID: " + vehicleId);
        }
        return documentRepository.findByVehicleIdOrderByExpiryDateAsc(vehicleId).stream()
                .map(VehicleDocumentResponse::fromEntity)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public VehicleDocumentResponse getDocumentById(Long id) {
        VehicleDocument doc = documentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Vehicle document not found with ID: " + id));
        return VehicleDocumentResponse.fromEntity(doc);
    }

    @Transactional(readOnly = true)
    public List<VehicleDocumentResponse> getAllDocuments() {
        return documentRepository.findAll().stream()
                .map(VehicleDocumentResponse::fromEntity)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<VehicleDocumentResponse> getUrgentExpiringDocuments(int withinDays) {
        LocalDate cutoff = LocalDate.now().plusDays(withinDays);
        return documentRepository.findUrgentDocuments(cutoff).stream()
                .map(VehicleDocumentResponse::fromEntity)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public Map<String, Object> getDocumentExpirySummary() {
        LocalDate today = LocalDate.now();
        LocalDate soonCutoff = today.plusDays(30);

        long expiredCount = documentRepository.countByExpiryDateBefore(today);
        long expiringSoonCount = documentRepository.countByExpiryDateBetween(today, soonCutoff);
        long validCount = documentRepository.countByExpiryDateAfter(soonCutoff);
        long totalCount = documentRepository.count();

        Map<String, Object> summary = new HashMap<>();
        summary.put("totalDocuments", totalCount);
        summary.put("expiredCount", expiredCount);
        summary.put("expiringSoonCount", expiringSoonCount);
        summary.put("validCount", validCount);
        return summary;
    }

    public Resource loadFileAsResource(Long documentId) {
        VehicleDocument doc = documentRepository.findById(documentId)
                .orElseThrow(() -> new ResourceNotFoundException("Document not found with ID: " + documentId));

        if (doc.getFilePath() == null) {
            throw new ResourceNotFoundException("No file attached to document ID: " + documentId);
        }

        try {
            Path filePath = Paths.get(doc.getFilePath());
            Resource resource = new UrlResource(filePath.toUri());
            if (resource.exists() && resource.isReadable()) {
                return resource;
            } else {
                throw new ResourceNotFoundException("File not found on server for document ID: " + documentId);
            }
        } catch (Exception ex) {
            throw new ResourceNotFoundException("Could not read file for document ID: " + documentId);
        }
    }

    public void deleteDocument(Long id) {
        VehicleDocument doc = documentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Document not found with ID: " + id));

        if (doc.getFilePath() != null) {
            try {
                Files.deleteIfExists(Paths.get(doc.getFilePath()));
            } catch (IOException ignored) {
            }
        }
        documentRepository.delete(doc);
    }

    private String sanitize(String value) {
        return value != null ? value.trim() : null;
    }

    private Path resolveUploadDirectory() throws IOException {
        Path primary = Paths.get(UPLOAD_DIR).toAbsolutePath().normalize();
        try {
            Files.createDirectories(primary);
            if (Files.isWritable(primary)) {
                return primary;
            }
        } catch (IOException ignored) {
        }

        Path fallback = Paths.get(System.getProperty("java.io.tmpdir"), "vms-uploads", "documents")
                .toAbsolutePath()
                .normalize();
        Files.createDirectories(fallback);
        return fallback;
    }

    private String resolveContentType(String fileName, String providedContentType) {
        if (providedContentType != null && !providedContentType.isBlank()
                && !"application/octet-stream".equalsIgnoreCase(providedContentType)) {
            return providedContentType;
        }
        String lower = fileName != null ? fileName.toLowerCase() : "";
        if (lower.endsWith(".pdf")) return "application/pdf";
        if (lower.endsWith(".png")) return "image/png";
        if (lower.endsWith(".jpg") || lower.endsWith(".jpeg")) return "image/jpeg";
        if (lower.endsWith(".webp")) return "image/webp";
        return providedContentType != null && !providedContentType.isBlank()
                ? providedContentType
                : "application/octet-stream";
    }
}
