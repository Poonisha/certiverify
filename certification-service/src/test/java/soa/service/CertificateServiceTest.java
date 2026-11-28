
package soa.service;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import java.time.LocalDate;
import java.util.Arrays;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import soa.model.Certificate;
import soa.repo.CertificateRepository;

@ExtendWith(MockitoExtension.class)
class CertificateServiceTest {

    @Mock
    private CertificateRepository certificateRepository;

    @InjectMocks
    private CertificateService certificateService;

    private Certificate certificate;

    @BeforeEach
    void setUp() {
        certificate = new Certificate();
        certificate.setId(1L);
        certificate.setApplicationId(101L);
        certificate.setCertificateNumber("CERT-2026-001");
        certificate.setRecipientName("Shaik Poonisha");
        certificate.setCourseName("Computer Science Engineering");
        certificate.setIssueDate(LocalDate.of(2026, 10, 30));
        certificate.setStatus("ACTIVE");
    }

    // Test 1: Save certificate successfully
    @Test
    void testSaveCertificate() {

        when(certificateRepository.save(certificate))
            .thenReturn(certificate);

        Certificate result =
            certificateService.saveCertificate(certificate);

        assertNotNull(result);
        assertEquals("CERT-2026-001", result.getCertificateNumber());
        assertEquals("ACTIVE", result.getStatus());

        verify(certificateRepository).save(certificate);
    }

    // Test 2: Get all certificates
    @Test
    void testGetAllCertificates() {

        when(certificateRepository.findAll())
            .thenReturn(Arrays.asList(certificate));

        var result = certificateService.getAllCertificates();

        assertEquals(1, result.size());
        assertEquals("Shaik Poonisha",
                     result.get(0).getRecipientName());
    }

    // Test 3: Get certificate by ID
    @Test
    void testGetCertificateById() {

        when(certificateRepository.findById(1L))
            .thenReturn(Optional.of(certificate));

        Optional<Certificate> result =
            certificateService.getCertificateById(1L);

        assertTrue(result.isPresent());
        assertEquals(1L, result.get().getId());
    }

    // Test 4: Certificate ID not found
    @Test
    void testGetCertificateByIdNotFound() {

        when(certificateRepository.findById(99L))
            .thenReturn(Optional.empty());

        Optional<Certificate> result =
            certificateService.getCertificateById(99L);

        assertTrue(result.isEmpty());
    }

    // Test 5: Find certificate by certificate number
    @Test
    void testGetByCertificateNumber() {

        when(certificateRepository.findByCertificateNumber(
            "CERT-2026-001"))
            .thenReturn(certificate);

        Certificate result =
            certificateService.getByCertificateNumber(
                "CERT-2026-001");

        assertNotNull(result);
        assertEquals("CERT-2026-001",
                     result.getCertificateNumber());
    }

    // Test 6: Update certificate successfully
    @Test
    void testUpdateCertificate() {

        Certificate updated = new Certificate();
        updated.setApplicationId(102L);
        updated.setCertificateNumber("CERT-2026-002");
        updated.setRecipientName("Poonisha Shaik");
        updated.setCourseName("Information Technology");
        updated.setIssueDate(LocalDate.of(2026, 10, 31));
        updated.setStatus("ISSUED");

        when(certificateRepository.findById(1L))
            .thenReturn(Optional.of(certificate));

        when(certificateRepository.save(any(Certificate.class)))
            .thenAnswer(invocation -> invocation.getArgument(0));

        Certificate result =
            certificateService.updateCertificate(1L, updated);

        assertNotNull(result);
        assertEquals("CERT-2026-002",
                     result.getCertificateNumber());
        assertEquals("Poonisha Shaik", result.getRecipientName());
        assertEquals("ISSUED", result.getStatus());

        verify(certificateRepository).save(certificate);
    }

    // Test 7: Update certificate when ID does not exist
    @Test
    void testUpdateCertificateNotFound() {

        when(certificateRepository.findById(99L))
            .thenReturn(Optional.empty());

        RuntimeException exception = assertThrows(
            RuntimeException.class,
            () -> certificateService.updateCertificate(
                99L, certificate)
        );

        assertEquals("Certificate not found",
                     exception.getMessage());

        verify(certificateRepository, never())
            .save(any(Certificate.class));
    }

    // Test 8: Delete certificate
    @Test
    void testDeleteCertificate() {

        doNothing().when(certificateRepository).deleteById(1L);

        certificateService.deleteCertificate(1L);

        verify(certificateRepository).deleteById(1L);
    }
}
