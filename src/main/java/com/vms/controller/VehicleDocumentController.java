package com.vms.controller;

import com.vms.dto.VehicleDocumentRequest;
import com.vms.dto.VehicleDocumentResponse;
import com.vms.service.VehicleDocumentService;
import jakarta.validation.Valid;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping
public class VehicleDocumentController {

    private final VehicleDocumentService documentService;

    public VehicleDocumentController(VehicleDocumentService documentService) {
        this.documentService = documentService;
    }

    // Vehicle specific document list
    @GetMapping({"/vehicles/{vehicleId}/documents", "/api/v1/vehicles/{vehicleId}/documents"})
    public ResponseEntity<List<VehicleDocumentResponse>> getDocumentsByVehicle(@PathVariable Long vehicleId) {
        return ResponseEntity.ok(documentService.getDocumentsByVehicle(vehicleId));
    }

    // JSON creation endpoint
    @PostMapping({"/vehicles/{vehicleId}/documents", "/api/v1/vehicles/{vehicleId}/documents"})
    public ResponseEntity<VehicleDocumentResponse> createDocument(
            @PathVariable Long vehicleId,
            @Valid @RequestBody VehicleDocumentRequest request
    ) {
        VehicleDocumentResponse created = documentService.createDocument(vehicleId, request, null);
        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(created.getId())
                .toUri();
        return ResponseEntity.created(location).body(created);
    }

    // Multipart upload endpoint
    @PostMapping(
            value = {"/vehicles/{vehicleId}/documents/upload", "/api/v1/vehicles/{vehicleId}/documents/upload"},
            consumes = MediaType.MULTIPART_FORM_DATA_VALUE
    )
    public ResponseEntity<VehicleDocumentResponse> uploadDocument(
            @PathVariable Long vehicleId,
            @RequestParam("documentType") String documentType,
            @RequestParam(value = "documentNumber", required = false) String documentNumber,
            @RequestParam(value = "issueDate", required = false) String issueDate,
            @RequestParam(value = "expiryDate", required = false) String expiryDate,
            @RequestParam(value = "notes", required = false) String notes,
            @RequestPart(value = "file", required = false) MultipartFile file
    ) {
        VehicleDocumentRequest req = new VehicleDocumentRequest();
        req.setDocumentType(documentType);
        req.setDocumentNumber(documentNumber);
        if (issueDate != null && !issueDate.isBlank()) {
            req.setIssueDate(LocalDate.parse(issueDate));
        }
        if (expiryDate != null && !expiryDate.isBlank()) {
            req.setExpiryDate(LocalDate.parse(expiryDate));
        }
        req.setNotes(notes);

        VehicleDocumentResponse created = documentService.createDocument(vehicleId, req, file);
        return ResponseEntity.ok(created);
    }

    // Fleet-wide documents
    @GetMapping({"/documents", "/api/v1/documents"})
    public ResponseEntity<List<VehicleDocumentResponse>> getAllDocuments() {
        return ResponseEntity.ok(documentService.getAllDocuments());
    }

    // Urgent / Expiring documents
    @GetMapping({"/documents/expiring", "/api/v1/documents/expiring"})
    public ResponseEntity<List<VehicleDocumentResponse>> getExpiringDocuments(
            @RequestParam(name = "days", defaultValue = "30") int days
    ) {
        return ResponseEntity.ok(documentService.getUrgentExpiringDocuments(days));
    }

    // Document expiry statistics summary
    @GetMapping({"/documents/expiry-summary", "/api/v1/documents/expiry-summary"})
    public ResponseEntity<Map<String, Object>> getExpirySummary() {
        return ResponseEntity.ok(documentService.getDocumentExpirySummary());
    }

    // Get document by ID
    @GetMapping({"/documents/{id}", "/api/v1/documents/{id}"})
    public ResponseEntity<VehicleDocumentResponse> getDocumentById(@PathVariable Long id) {
        return ResponseEntity.ok(documentService.getDocumentById(id));
    }

    // Download/serve file
    @GetMapping({"/documents/{id}/file", "/api/v1/documents/{id}/file"})
    public ResponseEntity<Resource> downloadFile(@PathVariable Long id) {
        VehicleDocumentResponse doc = documentService.getDocumentById(id);
        Resource resource = documentService.loadFileAsResource(id);

        String contentType = doc.getFileType() != null ? doc.getFileType() : "application/octet-stream";
        String filename = doc.getFileName() != null ? doc.getFileName() : "document";

        return ResponseEntity.ok()
                .contentType(MediaType.parseMediaType(contentType))
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + filename + "\"")
                .body(resource);
    }

    @DeleteMapping({"/documents/{id}", "/api/v1/documents/{id}"})
    public ResponseEntity<Void> deleteDocument(@PathVariable Long id) {
        documentService.deleteDocument(id);
        return ResponseEntity.noContent().build();
    }
}
