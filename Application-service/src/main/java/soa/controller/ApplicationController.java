package soa.controller;


import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import soa.model.Application;
import soa.service.ApplicationService;

@RestController
@RequestMapping("/applications")
public class ApplicationController {

    private final ApplicationService service;

    public ApplicationController(ApplicationService service) {
        this.service = service;
    }

    @PostMapping
    public ResponseEntity<Application> createApplication(
            @RequestBody Application application) {
        return ResponseEntity.ok(service.createApplication(application));
    }

    @GetMapping
    public List<Application> getAllApplications() {
        return service.getAllApplications();
    }

    @GetMapping("/{id}")
    public ResponseEntity<Application> getApplicationById(
            @PathVariable Long id) {
        Application application = service.getApplicationById(id);
        return application != null
                ? ResponseEntity.ok(application)
                : ResponseEntity.notFound().build();
    }

    @PutMapping("/{id}")
    public ResponseEntity<Application> updateApplication(
            @PathVariable Long id,
            @RequestBody Application application) {
        Application updated = service.updateApplication(id, application);
        return updated != null
                ? ResponseEntity.ok(updated)
                : ResponseEntity.notFound().build();
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteApplication(
            @PathVariable Long id) {
        if (!service.getAllApplications().stream()
                .anyMatch(a -> a.getApplicationId().equals(id))) {
            return ResponseEntity.notFound().build();
        }

        service.deleteApplication(id);
        return ResponseEntity.noContent().build();
    }
}
