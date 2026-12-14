
package com.example.candidate_management.controller;

import com.example.candidate_management.dto.CandidateResponse;
import com.example.candidate_management.dto.CandidateRequest;
import org.springframework.http.MediaType;
import com.example.candidate_management.service.CandidateService;
import com.example.candidate_management.exception.CandidateNotFoundException;
import com.example.candidate_management.exception.DuplicateEmailException;
import com.example.candidate_management.exception.GlobalExceptionHandler;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.web.PageableHandlerMethodArgumentResolver;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.PageRequest;

import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.util.List;

import static org.mockito.Mockito.*;
import static org.mockito.ArgumentMatchers.any;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
import static org.springframework.test.web.servlet.result.MockMvcResultHandlers.print;

@ExtendWith(MockitoExtension.class)
class CandidateControllerTest {

    @Mock
    private CandidateService candidateService;

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {

        mockMvc = MockMvcBuilders
                .standaloneSetup(
                        new CandidateController(candidateService)
                )
                .setControllerAdvice(new GlobalExceptionHandler())
                .setCustomArgumentResolvers(
                        new PageableHandlerMethodArgumentResolver()
                )
                .build();
    }

    // Test 1: Get all candidates
    @Test
    void getAllCandidatesSuccessfully() throws Exception {

        CandidateResponse response =
                mock(CandidateResponse.class);

        when(response.getName())
                .thenReturn("Rahul Sharma");

        when(response.getEmail())
                .thenReturn("rahul@example.com");

        when(candidateService.getAllCandidates(any(Pageable.class)))
                .thenReturn(new PageImpl<>(
                        List.of(response),
                        PageRequest.of(0, 10),
                        1
                ));

        mockMvc.perform(get("/api/candidates"))
                .andDo(print())
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].name")
                        .value("Rahul Sharma"))
                .andExpect(jsonPath("$.content[0].email")
                        .value("rahul@example.com"));
    }

    // Test 2: Get candidate by ID
    @Test
    void getCandidateByIdSuccessfully() throws Exception {

        CandidateResponse response =
                mock(CandidateResponse.class);

        when(response.getName())
                .thenReturn("Rahul Sharma");

        when(candidateService.getCandidateById(1L))
                .thenReturn(response);

        mockMvc.perform(get("/api/candidates/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name")
                        .value("Rahul Sharma"));

        verify(candidateService).getCandidateById(1L);
    }

    // Test 3: Get empty candidate list
    @Test
    void getEmptyCandidateList() throws Exception {

        when(candidateService.getAllCandidates(any(Pageable.class)))
                .thenReturn(Page.empty(PageRequest.of(0, 10)));

        mockMvc.perform(get("/api/candidates"))
                .andDo(print())
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content").isEmpty());
    }

    // Test 4: Delete candidate
    @Test
    void deleteCandidateSuccessfully() throws Exception {

        doNothing()
                .when(candidateService)
                .deleteCandidate(1L);

        mockMvc.perform(delete("/api/candidates/1"))
                .andExpect(status().isNoContent());

        verify(candidateService).deleteCandidate(1L);
    }

    // Test 5: Create candidate successfully
    @Test
    void createCandidateSuccessfully() throws Exception {

        CandidateResponse response =
                mock(CandidateResponse.class);

        when(response.getName())
                .thenReturn("Rahul Sharma");

        when(response.getEmail())
                .thenReturn("rahul@example.com");

        when(candidateService.createCandidate(
                any(CandidateRequest.class)))
                .thenReturn(response);

        String requestBody = """
                {
                    "name": "Rahul Sharma",
                    "email": "rahul@example.com",
                    "phone": "9876543210",
                    "skills": "Java, Spring Boot",
                    "experience": 3,
                    "location": "Gurgaon",
                    "status": "ACTIVE"
                }
                """;

        mockMvc.perform(post("/api/candidates")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody))
                .andDo(print())
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.name")
                        .value("Rahul Sharma"))
                .andExpect(jsonPath("$.email")
                        .value("rahul@example.com"));

        verify(candidateService)
                .createCandidate(any(CandidateRequest.class));
    }

    // Test 6: Update candidate successfully
    @Test
    void updateCandidateSuccessfully() throws Exception {

        CandidateResponse response =
                mock(CandidateResponse.class);

        when(response.getName())
                .thenReturn("Rahul Sharma");

        when(response.getLocation())
                .thenReturn("Delhi");

        when(response.getExperience())
                .thenReturn(4);

        when(candidateService.updateCandidate(
                eq(1L), any(CandidateRequest.class)))
                .thenReturn(response);

        String requestBody = """
                {
                    "name": "Rahul Sharma",
                    "email": "rahul@example.com",
                    "phone": "9876543210",
                    "skills": "Java, Spring Boot, Docker",
                    "experience": 4,
                    "location": "Delhi",
                    "status": "ACTIVE"
                }
                """;

        mockMvc.perform(put("/api/candidates/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody))
                .andDo(print())
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name")
                        .value("Rahul Sharma"))
                .andExpect(jsonPath("$.location")
                        .value("Delhi"))
                .andExpect(jsonPath("$.experience")
                        .value(4));

        verify(candidateService)
                .updateCandidate(
                        eq(1L), any(CandidateRequest.class));
    }

    // Test 7: Create candidate with missing name
    @Test
    void createCandidateWithMissingName() throws Exception {

        String requestBody = """
                {
                    "email": "rahul@example.com",
                    "phone": "9876543210",
                    "skills": "Java, Spring Boot",
                    "experience": 3,
                    "location": "Gurgaon",
                    "status": "ACTIVE"
                }
                """;

        mockMvc.perform(post("/api/candidates")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody))
                .andDo(print())
                .andExpect(status().isBadRequest());

        verify(candidateService, never())
                .createCandidate(any(CandidateRequest.class));
    }

    // Test 8: Create candidate with invalid email
    @Test
    void createCandidateWithInvalidEmail() throws Exception {

        String requestBody = """
                {
                    "name": "Rahul Sharma",
                    "email": "invalid-email",
                    "phone": "9876543210",
                    "skills": "Java, Spring Boot",
                    "experience": 3,
                    "location": "Gurgaon",
                    "status": "ACTIVE"
                }
                """;

        mockMvc.perform(post("/api/candidates")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody))
                .andDo(print())
                .andExpect(status().isBadRequest());

        verify(candidateService, never())
                .createCandidate(any(CandidateRequest.class));
    }

    // Test 9: Create candidate with negative experience
    @Test
    void createCandidateWithNegativeExperience() throws Exception {

        String requestBody = """
                {
                    "name": "Rahul Sharma",
                    "email": "rahul@example.com",
                    "phone": "9876543210",
                    "skills": "Java, Spring Boot",
                    "experience": -5,
                    "location": "Gurgaon",
                    "status": "ACTIVE"
                }
                """;

        mockMvc.perform(post("/api/candidates")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody))
                .andDo(print())
                .andExpect(status().isBadRequest());

        verify(candidateService, never())
                .createCandidate(any(CandidateRequest.class));
    }

    // Test 10: Get non-existing candidate
    @Test
    void getCandidateNotFound() throws Exception {

        when(candidateService.getCandidateById(999L))
                .thenThrow(new CandidateNotFoundException(
                        "Candidate not found"));

        mockMvc.perform(get("/api/candidates/999"))
                .andDo(print())
                .andExpect(status().isNotFound());

        verify(candidateService)
                .getCandidateById(999L);
    }

    // Test 11: Create candidate with duplicate email
    @Test
    void createCandidateWithDuplicateEmail() throws Exception {

        when(candidateService.createCandidate(
                any(CandidateRequest.class)))
                .thenThrow(new DuplicateEmailException(
                        "Candidate with this email already exists"));

        String requestBody = """
                {
                    "name": "Rahul Sharma",
                    "email": "rahul@example.com",
                    "phone": "9876543210",
                    "skills": "Java, Spring Boot",
                    "experience": 3,
                    "location": "Gurgaon",
                    "status": "ACTIVE"
                }
                """;

        mockMvc.perform(post("/api/candidates")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody))
                .andDo(print())
                .andExpect(status().isConflict());
    }

    // Test 12: Update non-existing candidate
    @Test
    void updateCandidateNotFound() throws Exception {

        when(candidateService.updateCandidate(
                eq(999L), any(CandidateRequest.class)))
                .thenThrow(new CandidateNotFoundException(
                        "Candidate not found"));

        String requestBody = """
                {
                    "name": "Rahul Sharma",
                    "email": "rahul@example.com",
                    "phone": "9876543210",
                    "skills": "Java, Spring Boot",
                    "experience": 4,
                    "location": "Delhi",
                    "status": "ACTIVE"
                }
                """;

        mockMvc.perform(put("/api/candidates/999")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody))
                .andDo(print())
                .andExpect(status().isNotFound());
    }

    // Test 13: Delete non-existing candidate
    @Test
    void deleteCandidateNotFound() throws Exception {

        doThrow(new CandidateNotFoundException(
                "Candidate not found"))
                .when(candidateService)
                .deleteCandidate(999L);

        mockMvc.perform(delete("/api/candidates/999"))
                .andDo(print())
                .andExpect(status().isNotFound());

        verify(candidateService)
                .deleteCandidate(999L);
    }


}
