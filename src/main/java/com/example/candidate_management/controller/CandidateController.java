
package com.example.candidate_management.controller;

import com.example.candidate_management.dto.CandidateRequest;
import com.example.candidate_management.dto.CandidateResponse;
import com.example.candidate_management.service.CandidateService;

import jakarta.validation.Valid;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/candidates")
public class CandidateController {

    private final CandidateService candidateService;

    public CandidateController(
            CandidateService candidateService) {
        this.candidateService = candidateService;
    }

    // 1. Create candidate
    @PostMapping
    public ResponseEntity<CandidateResponse> createCandidate(
            @Valid @RequestBody CandidateRequest request) {

        CandidateResponse response =
                candidateService.createCandidate(request);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(response);
    }

    // 2. Get candidate by ID
    @GetMapping("/{id}")
    public ResponseEntity<CandidateResponse> getCandidateById(
            @PathVariable Long id) {

        return ResponseEntity.ok(
                candidateService.getCandidateById(id));
    }

    // 3. Get all candidates
    @GetMapping
    public ResponseEntity<Page<CandidateResponse>> getAllCandidates(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {

        Pageable pageable = createPageable(page, size);

        return ResponseEntity.ok(
                candidateService.getAllCandidates(pageable));
    }

    // 4. Update candidate
    @PutMapping("/{id}")
    public ResponseEntity<CandidateResponse> updateCandidate(
            @PathVariable Long id,
            @Valid @RequestBody CandidateRequest request) {

        return ResponseEntity.ok(
                candidateService.updateCandidate(id, request));
    }

    // 5. Delete candidate
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteCandidate(
            @PathVariable Long id) {

        candidateService.deleteCandidate(id);

        return ResponseEntity.noContent().build();
    }

    // 6. Search and filter candidates
    @GetMapping("/search")
    public ResponseEntity<Page<CandidateResponse>> searchCandidates(

            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) String skills,
            @RequestParam(required = false) String location,
            @RequestParam(required = false) Integer minExperience,
            @RequestParam(required = false) Integer maxExperience,
            @RequestParam(required = false) String status,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {

        Pageable pageable = createPageable(page, size);

        return ResponseEntity.ok(
                candidateService.searchCandidates(
                        keyword,
                        skills,
                        location,
                        minExperience,
                        maxExperience,
                        status,
                        pageable));
    }

    // Validate pagination
    private Pageable createPageable(int page, int size) {

        if (page < 0) {
            throw new IllegalArgumentException(
                    "Page number cannot be negative");
        }

        if (size < 1 || size > 100) {
            throw new IllegalArgumentException(
                    "Page size must be between 1 and 100");
        }

        return PageRequest.of(
                page, size, Sort.by("id").ascending());
    }
}
