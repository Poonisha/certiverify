package soa.repo;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import soa.model.Certificate;

@Repository
public interface CertificateRepository
        extends JpaRepository<Certificate, Long> {

    Certificate findByCertificateNumber(String certificateNumber);
}