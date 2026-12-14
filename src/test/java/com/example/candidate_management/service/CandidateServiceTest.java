
package com.example.candidate_management.service;

import com.example.candidate_management.dto.CandidateRequest;
import com.example.candidate_management.dto.CandidateResponse;
import com.example.candidate_management.entity.Candidate;
import com.example.candidate_management.exception.CandidateNotFoundException;
import com.example.candidate_management.exception.DuplicateEmailException;
import com.example.candidate_management.repository.CandidateRepository;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;
import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import static org.mockito.ArgumentMatchers.any;

@ExtendWith(MockitoExtension.class)
class CandidateServiceTest {

    @Mock
    private CandidateRepository candidateRepository;

    @InjectMocks
    private CandidateService candidateService;

    private Candidate candidate;

    @BeforeEach
    void setUp() {

        candidate = new Candidate();

        candidate.setName("Rahul Sharma");
        candidate.setEmail("rahul@example.com");
        candidate.setPhone("9876543210");
        candidate.setSkills("Java, Spring Boot");
        candidate.setExperience(3);
        candidate.setLocation("Gurgaon");
        candidate.setStatus("ACTIVE");
    }

    // Test 1: Create candidate successfully
    @Test
    void createCandidateSuccessfully() {

        CandidateRequest request = mock(CandidateRequest.class);

        when(request.getName()).thenReturn("Rahul Sharma");
        when(request.getEmail()).thenReturn("rahul@example.com");
        when(request.getPhone()).thenReturn("9876543210");
        when(request.getSkills()).thenReturn("Java, Spring Boot");
        when(request.getExperience()).thenReturn(3);
        when(request.getLocation()).thenReturn("Gurgaon");
        when(request.getStatus()).thenReturn("ACTIVE");

        when(candidateRepository
                .existsByEmailIgnoreCase("rahul@example.com"))
                .thenReturn(false);

        when(candidateRepository.saveAndFlush(any(Candidate.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        CandidateResponse response =
                candidateService.createCandidate(request);

        assertNotNull(response);
        assertEquals("Rahul Sharma", response.getName());
        assertEquals("rahul@example.com", response.getEmail());

        verify(candidateRepository, times(1))
                .saveAndFlush(any(Candidate.class));
    }

    // Test 2: Duplicate email
    @Test
    void createCandidateWithDuplicateEmail() {

        CandidateRequest request = mock(CandidateRequest.class);

        when(request.getEmail())
                .thenReturn("rahul@example.com");

        when(candidateRepository
                .existsByEmailIgnoreCase("rahul@example.com"))
                .thenReturn(true);

        assertThrows(
                DuplicateEmailException.class,
                () -> candidateService.createCandidate(request)
        );

        verify(candidateRepository, never())
                .saveAndFlush(any(Candidate.class));
    }

    // Test 3: Get candidate by ID
    @Test
    void getCandidateByIdSuccessfully() {

        when(candidateRepository.findById(1L))
                .thenReturn(Optional.of(candidate));

        CandidateResponse response =
                candidateService.getCandidateById(1L);

        assertNotNull(response);
        assertEquals("Rahul Sharma", response.getName());
        assertEquals("rahul@example.com", response.getEmail());

        verify(candidateRepository).findById(1L);
    }

    // Test 4: Candidate not found
    @Test
    void getCandidateByIdNotFound() {

        when(candidateRepository.findById(999L))
                .thenReturn(Optional.empty());

        assertThrows(
                CandidateNotFoundException.class,
                () -> candidateService.getCandidateById(999L)
        );
    }

    // Test 5: Get all candidates
    @Test
    void getAllCandidatesSuccessfully() {

        Pageable pageable = PageRequest.of(0, 10);

        Page<Candidate> candidatePage =
                new PageImpl<>(List.of(candidate), pageable, 1);

        when(candidateRepository.findAll(pageable))
                .thenReturn(candidatePage);

        Page<CandidateResponse> response =
                candidateService.getAllCandidates(pageable);

        assertEquals(1L, response.getTotalElements());

        assertEquals(
                "Rahul Sharma",
                response.getContent().get(0).getName()
        );
    }

    // Test 6: Delete candidate successfully
    @Test
    void deleteCandidateSuccessfully() {

        when(candidateRepository.findById(1L))
                .thenReturn(Optional.of(candidate));

        candidateService.deleteCandidate(1L);

        verify(candidateRepository, times(1))
                .delete(candidate);
    }

    // Test 7: Delete non-existing candidate
    @Test
    void deleteCandidateNotFound() {

        when(candidateRepository.findById(999L))
                .thenReturn(Optional.empty());

        assertThrows(
                CandidateNotFoundException.class,
                () -> candidateService.deleteCandidate(999L)
        );

        verify(candidateRepository, never())
                .delete(any(Candidate.class));
    }

    // Test 8: Invalid experience range
    @Test
    void searchWithInvalidExperienceRange() {

        Pageable pageable = PageRequest.of(0, 10);

        assertThrows(
                IllegalArgumentException.class,
                () -> candidateService.searchCandidates(
                        null,
                        null,
                        null,
                        10,
                        2,
                        null,
                        pageable
                )
        );
    }

    // Test 9: Invalid status filter
    @Test
    void searchWithInvalidStatus() {

        Pageable pageable = PageRequest.of(0, 10);

        assertThrows(
                IllegalArgumentException.class,
                () -> candidateService.searchCandidates(
                        null,
                        null,
                        null,
                        null,
                        null,
                        "UNKNOWN",
                        pageable
                )
        );
    }


    // Test 10: Update candidate successfully
    @Test
    void updateCandidateSuccessfully() {

        CandidateRequest request = mock(CandidateRequest.class);

        when(request.getName()).thenReturn("Rahul Sharma");
        when(request.getEmail()).thenReturn("rahul@example.com");
        when(request.getPhone()).thenReturn("9876543210");
        when(request.getSkills()).thenReturn("Java, Spring Boot, Docker");
        when(request.getExperience()).thenReturn(4);
        when(request.getLocation()).thenReturn("Delhi");
        when(request.getStatus()).thenReturn("ACTIVE");

        when(candidateRepository.findById(1L))
                .thenReturn(Optional.of(candidate));

        when(candidateRepository.saveAndFlush(any(Candidate.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        CandidateResponse response =
                candidateService.updateCandidate(1L, request);

        assertNotNull(response);
        assertEquals("Rahul Sharma", response.getName());
        assertEquals(4, response.getExperience());
        assertEquals("Delhi", response.getLocation());
        assertEquals("Java, Spring Boot, Docker", response.getSkills());

        verify(candidateRepository, times(1))
                .saveAndFlush(any(Candidate.class));
    }

    // Test 11: Update non-existing candidate
    @Test
    void updateCandidateNotFound() {

        CandidateRequest request = mock(CandidateRequest.class);

        when(candidateRepository.findById(999L))
                .thenReturn(Optional.empty());

        assertThrows(
                CandidateNotFoundException.class,
                () -> candidateService.updateCandidate(999L, request)
        );

        verify(candidateRepository, never())
                .saveAndFlush(any(Candidate.class));
    }

    // Test 12: Get all candidates when database is empty
    @Test
    void getAllCandidatesWhenEmpty() {

        Pageable pageable = PageRequest.of(0, 10);

        when(candidateRepository.findAll(pageable))
                .thenReturn(Page.empty(pageable));

        Page<CandidateResponse> response =
                candidateService.getAllCandidates(pageable);

        assertNotNull(response);
        assertTrue(response.isEmpty());
        assertEquals(0L, response.getTotalElements());
    }
}

