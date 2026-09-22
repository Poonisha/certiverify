package soa.repo;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import soa.model.Verification;

@Repository
public interface VerificationRepository
        extends JpaRepository<Verification, Long> {

    Verification findByCertificateNumber(String certificateNumber);
}