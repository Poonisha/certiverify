package soa.service;

import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import soa.model.Certificate;
import soa.repo.CertificateRepository;

@Service
public class CertificateService {

    @Autowired
    private CertificateRepository certificateRepository;

    // Create certificate
    public Certificate saveCertificate(Certificate certificate) {
        return certificateRepository.save(certificate);
    }

    // Get all certificates
    public List<Certificate> getAllCertificates() {
        return certificateRepository.findAll();
    }

    // Get certificate by ID
    public Optional<Certificate> getCertificateById(Long id) {
        return certificateRepository.findById(id);
    }

    // Get certificate by certificate number
    public Certificate getByCertificateNumber(String certificateNumber) {
        return certificateRepository
                .findByCertificateNumber(certificateNumber);
    }

    // Update certificate
    public Certificate updateCertificate(Long id, Certificate certificate) {
        Certificate existing = certificateRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Certificate not found"));

        existing.setApplicationId(certificate.getApplicationId());
        existing.setCertificateNumber(certificate.getCertificateNumber());
        existing.setRecipientName(certificate.getRecipientName());
        existing.setCourseName(certificate.getCourseName());
        existing.setIssueDate(certificate.getIssueDate());
        existing.setStatus(certificate.getStatus());

        return certificateRepository.save(existing);
    }

    // Delete certificate
    public void deleteCertificate(Long id) {
        certificateRepository.deleteById(id);
    }
}