
package soa.service;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import java.util.Arrays;
import java.util.Collections;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import soa.model.Application;
import soa.repo.ApplicationRepository;

@ExtendWith(MockitoExtension.class)
class ApplicationServiceTest {

    @Mock
    private ApplicationRepository repository;

    @InjectMocks
    private ApplicationService applicationService;

    private Application application;

    @BeforeEach
    void setUp() {
        application = new Application();
        application.setApplicationId(1L);
        application.setUserId(101L);
        application.setInstitutionName("KL University");
        application.setCourseName("Computer Science Engineering");
        application.setStatus("APPROVED");
    }

    // Test 1: Create application successfully
    @Test
    void testCreateApplication() {

        when(repository.save(any(Application.class)))
            .thenAnswer(invocation -> invocation.getArgument(0));

        Application result =
            applicationService.createApplication(application);

        assertNotNull(result);
        assertNull(result.getApplicationId());
        assertEquals("PENDING", result.getStatus());
        assertEquals("KL University", result.getInstitutionName());

        verify(repository).save(application);
    }

    // Test 2: Get all applications
    @Test
    void testGetAllApplications() {

        when(repository.findAll())
            .thenReturn(Arrays.asList(application));

        var result = applicationService.getAllApplications();

        assertEquals(1, result.size());
        assertEquals(101L, result.get(0).getUserId());
    }

    // Test 3: Get application by ID successfully
    @Test
    void testGetApplicationById() {

        when(repository.findById(1L))
            .thenReturn(Optional.of(application));

        Application result =
            applicationService.getApplicationById(1L);

        assertNotNull(result);
        assertEquals(1L, result.getApplicationId());
    }

    // Test 4: Get application with invalid ID
    @Test
    void testGetApplicationByIdNotFound() {

        when(repository.findById(99L))
            .thenReturn(Optional.empty());

        Application result =
            applicationService.getApplicationById(99L);

        assertNull(result);
    }

    // Test 5: Update application successfully
    @Test
    void testUpdateApplication() {

        Application updated = new Application();
        updated.setUserId(102L);
        updated.setInstitutionName("ABC University");
        updated.setCourseName("Information Technology");
        updated.setStatus("APPROVED");

        when(repository.findById(1L))
            .thenReturn(Optional.of(application));

        when(repository.save(any(Application.class)))
            .thenAnswer(invocation -> invocation.getArgument(0));

        Application result =
            applicationService.updateApplication(1L, updated);

        assertNotNull(result);
        assertEquals(102L, result.getUserId());
        assertEquals("ABC University", result.getInstitutionName());
        assertEquals("Information Technology", result.getCourseName());
        assertEquals("APPROVED", result.getStatus());

        verify(repository).save(application);
    }

    // Test 6: Update application with invalid ID
    @Test
    void testUpdateApplicationNotFound() {

        when(repository.findById(99L))
            .thenReturn(Optional.empty());

        Application result =
            applicationService.updateApplication(99L, application);

        assertNull(result);

        verify(repository, never()).save(any(Application.class));
    }

    // Test 7: Delete application
    @Test
    void testDeleteApplication() {

        doNothing().when(repository).deleteById(1L);

        applicationService.deleteApplication(1L);

        verify(repository).deleteById(1L);
    }
}
