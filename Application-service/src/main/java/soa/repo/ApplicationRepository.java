package soa.repo;




import org.springframework.data.jpa.repository.JpaRepository;
import soa.model.Application;

public interface ApplicationRepository
        extends JpaRepository<Application, Long> {
}