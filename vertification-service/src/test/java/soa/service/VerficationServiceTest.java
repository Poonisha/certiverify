
package soa.service;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import soa.model.Verification;
import soa.repo.VerificationRepository;

@ExtendWith(MockitoExtension.class)
class VerficationServiceTest {

    @Mock
    private VerificationRepository verificationRepository;

    @InjectMocks
    private VerficationService verficationService;

    private Verification verification;

    @BeforeEach
    void setUp() {
        verification = new Verification();
        verification.setId(1L);
        verification.setCertificateNumber("CERT-2026-001");
        verification.setRecipientName("Shaik Poonisha");
        verification.setCourseName("Computer Science Engineering");
        verification.setVerificationStatus("VALID");
    }

    // Test 1: Save verification successfully
    @Test
    void testSaveVerification() {

        when(verificationRepository.save(any(Verification.class)))
            .thenAnswer(invocation -> invocation.getArgument(0));

        Verification result =
            verficationService.saveVerification(verification);

        assertNotNull(result);
        assertNotNull(result.getVerifiedAt());
        assertEquals("CERT-2026-001",
                     result.getCertificateNumber());

        verify(verificationRepository).save(verification);
    }

    // Test 2: Get all verifications
    @Test
    void testGetAllVerifications() {

        when(verificationRepository.findAll())
            .thenReturn(Arrays.asList(verification));

        var result = verficationService.getAllVerifications();

        assertEquals(1, result.size());
        assertEquals("VALID",
                     result.get(0).getVerificationStatus());
    }

    // Test 3: Get verification by ID
    @Test
    void testGetVerificationById() {

        when(verificationRepository.findById(1L))
            .thenReturn(Optional.of(verification));

        Optional<Verification> result =
            verficationService.getVerificationById(1L);

        assertTrue(result.isPresent());
        assertEquals(1L, result.get().getId());
    }

    // Test 4: Verification ID not found
    @Test
    void testGetVerificationByIdNotFound() {

        when(verificationRepository.findById(99L))
            .thenReturn(Optional.empty());

        Optional<Verification> result =
            verficationService.getVerificationById(99L);

        assertTrue(result.isEmpty());
    }

    // Test 5: Search by certificate number
    @Test
    void testGetByCertificateNumber() {

        when(verificationRepository.findByCertificateNumber(
            "CERT-2026-001"))
            .thenReturn(verification);

        Verification result =
            verficationService.getByCertificateNumber(
                "CERT-2026-001");

        assertNotNull(result);
        assertEquals("CERT-2026-001",
                     result.getCertificateNumber());
    }

    // Test 6: Delete verification
    @Test
    void testDeleteVerification() {

        doNothing().when(verificationRepository).deleteById(1L);

        verficationService.deleteVerification(1L);

        verify(verificationRepository).deleteById(1L);
    }
}
