package soa.controller;

import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import soa.model.Verification;
import soa.service.VerficationService;

@RestController
@RequestMapping("/verifications")
@CrossOrigin
public class VerificationController {

    @Autowired
    private VerficationService verficationService;

    // Create verification record
    @PostMapping
    public Verification createVerification(
            @RequestBody Verification verification) {
        return verficationService.saveVerification(verification);
    }

    // Get all verification records
    @GetMapping
    public List<Verification> getAllVerifications() {
        return verficationService.getAllVerifications();
    }

    // Get verification by ID
    @GetMapping("/{id}")
    public ResponseEntity<Verification> getVerificationById(
            @PathVariable Long id) {

        Optional<Verification> verification =
                verficationService.getVerificationById(id);

        return verification.map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    // Search by certificate number
    @GetMapping("/search/{certificateNumber}")
    public ResponseEntity<Verification> getByCertificateNumber(
            @PathVariable String certificateNumber) {

        Verification verification =
                verficationService.getByCertificateNumber(certificateNumber);

        if (verification == null) {
            return ResponseEntity.notFound().build();
        }

        return ResponseEntity.ok(verification);
    }

    // Delete verification record
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteVerification(
            @PathVariable Long id) {

        if (!verficationService.getVerificationById(id).isPresent()) {
            return ResponseEntity.notFound().build();
        }

        verficationService.deleteVerification(id);
        return ResponseEntity.noContent().build();
    }
}