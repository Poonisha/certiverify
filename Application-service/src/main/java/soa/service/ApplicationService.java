package soa.service;

import java.util.List;

import org.springframework.stereotype.Service;

import soa.model.Application;
import soa.repo.ApplicationRepository;

@Service
public class ApplicationService {

    private final ApplicationRepository repository;

    public ApplicationService(ApplicationRepository repository) {
        this.repository = repository;
    }

    public Application createApplication(Application application) {
        application.setApplicationId(null);
        application.setStatus("PENDING");
        return repository.save(application);
    }

    public List<Application> getAllApplications() {
        return repository.findAll();
    }

    public Application getApplicationById(Long id) {
        return repository.findById(id).orElse(null);
    }

    public Application updateApplication(Long id, Application updated) {
        return repository.findById(id).map(application -> {
            application.setUserId(updated.getUserId());
            application.setInstitutionName(updated.getInstitutionName());
            application.setCourseName(updated.getCourseName());
            application.setStatus(updated.getStatus());
            return repository.save(application);
        }).orElse(null);
    }

    public void deleteApplication(Long id) {
        repository.deleteById(id);
    }
}