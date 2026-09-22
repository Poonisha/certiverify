package soa.service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import soa.model.Verification;
import soa.repo.VerificationRepository;

@Service
public class VerficationService {

    @Autowired
    private VerificationRepository verificationRepository;

    // Save verification
    public Verification saveVerification(Verification verification) {
        verification.setVerifiedAt(LocalDateTime.now());
        return verificationRepository.save(verification);
    }

    // Get all verifications
    public List<Verification> getAllVerifications() {
        return verificationRepository.findAll();
    }

    // Get verification by ID
    public Optional<Verification> getVerificationById(Long id) {
        return verificationRepository.findById(id);
    }

    // Search by certificate number
    public Verification getByCertificateNumber(String certificateNumber) {
        return verificationRepository
                .findByCertificateNumber(certificateNumber);
    }

    // Delete verification
    public void deleteVerification(Long id) {
        verificationRepository.deleteById(id);
    }
}