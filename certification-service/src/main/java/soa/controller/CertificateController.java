package soa.controller;

import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import soa.model.Certificate;
import soa.service.CertificateService;

@RestController
@RequestMapping("/certificates")
@CrossOrigin
public class CertificateController {

    @Autowired
    private CertificateService certificateService;

    // Create certificate
    @PostMapping
    public Certificate createCertificate(
            @RequestBody Certificate certificate) {
        return certificateService.saveCertificate(certificate);
    }

    // Get all certificates
    @GetMapping
    public List<Certificate> getAllCertificates() {
        return certificateService.getAllCertificates();
    }

    // Get certificate by ID
    @GetMapping("/{id}")
    public ResponseEntity<Certificate> getCertificateById(
            @PathVariable Long id) {

        Optional<Certificate> certificate =
                certificateService.getCertificateById(id);

        return certificate.map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    // Verify certificate by certificate number
    @GetMapping("/verify/{certificateNumber}")
    public ResponseEntity<Certificate> verifyCertificate(
            @PathVariable String certificateNumber) {

        Certificate certificate =
                certificateService.getByCertificateNumber(certificateNumber);

        if (certificate == null) {
            return ResponseEntity.notFound().build();
        }

        return ResponseEntity.ok(certificate);
    }

    // Update certificate
    @PutMapping("/{id}")
    public ResponseEntity<Certificate> updateCertificate(
            @PathVariable Long id,
            @RequestBody Certificate certificate) {

        try {
            return ResponseEntity.ok(
                    certificateService.updateCertificate(id, certificate));
        } catch (RuntimeException e) {
            return ResponseEntity.notFound().build();
        }
    }

    // Delete certificate
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteCertificate(
            @PathVariable Long id) {

        certificateService.deleteCertificate(id);
        return ResponseEntity.noContent().build();
    }
}