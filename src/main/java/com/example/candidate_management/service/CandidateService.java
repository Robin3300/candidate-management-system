
package com.example.candidate_management.service;

import com.example.candidate_management.dto.CandidateRequest;
import com.example.candidate_management.dto.CandidateResponse;
import com.example.candidate_management.entity.Candidate;
import com.example.candidate_management.exception.CandidateNotFoundException;
import com.example.candidate_management.exception.DuplicateEmailException;
import com.example.candidate_management.repository.CandidateRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import jakarta.persistence.criteria.Predicate;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

@Service
@Transactional
public class CandidateService {

    private final CandidateRepository candidateRepository;

    public CandidateService(
            CandidateRepository candidateRepository) {
        this.candidateRepository = candidateRepository;
    }

    // 1. Create candidate
    public CandidateResponse createCandidate(
            CandidateRequest request) {

        String email = normalizeEmail(request.getEmail());

        if (candidateRepository.existsByEmailIgnoreCase(email)) {
            throw new DuplicateEmailException(
                    "Candidate with this email already exists");
        }

        Candidate candidate = new Candidate();

        mapRequestToCandidate(request, candidate);

        Candidate savedCandidate =
                candidateRepository.saveAndFlush(candidate);

        return mapToResponse(savedCandidate);
    }

    // 2. Get candidate by ID
    @Transactional(readOnly = true)
    public CandidateResponse getCandidateById(Long id) {

        Candidate candidate = findCandidate(id);

        return mapToResponse(candidate);
    }

    // 3. Get all candidates with pagination
    @Transactional(readOnly = true)
    public Page<CandidateResponse> getAllCandidates(
            Pageable pageable) {

        return candidateRepository.findAll(pageable)
                .map(this::mapToResponse);
    }

    // 4. Update candidate
    public CandidateResponse updateCandidate(
            Long id, CandidateRequest request) {

        Candidate candidate = findCandidate(id);

        String email = normalizeEmail(request.getEmail());

        if (candidateRepository
                .existsByEmailIgnoreCaseAndIdNot(email, id)) {

            throw new DuplicateEmailException(
                    "Candidate with this email already exists");
        }

        mapRequestToCandidate(request, candidate);

        Candidate updatedCandidate =
                candidateRepository.saveAndFlush(candidate);

        return mapToResponse(updatedCandidate);
    }

    // 5. Delete candidate
    public void deleteCandidate(Long id) {

        Candidate candidate = findCandidate(id);

        candidateRepository.delete(candidate);
    }

    // 6. Search and filter candidates
    @Transactional(readOnly = true)
    public Page<CandidateResponse> searchCandidates(
            String keyword,
            String skills,
            String location,
            Integer minExperience,
            Integer maxExperience,
            String status,
            Pageable pageable) {

        if (minExperience != null && minExperience < 0) {
            throw new IllegalArgumentException(
                    "Minimum experience cannot be negative");
        }

        if (maxExperience != null && maxExperience < 0) {
            throw new IllegalArgumentException(
                    "Maximum experience cannot be negative");
        }

        if (minExperience != null && maxExperience != null
                && minExperience > maxExperience) {

            throw new IllegalArgumentException(
                    "Minimum experience cannot exceed maximum experience");
        }

        if (status != null && !status.isBlank()
                && !List.of("ACTIVE", "INACTIVE", "HIRED", "REJECTED")
                .contains(status.trim().toUpperCase(Locale.ROOT))) {

            throw new IllegalArgumentException(
                    "Invalid candidate status");
        }

        Specification<Candidate> specification =
                (root, query, cb) -> {

                    List<Predicate> predicates = new ArrayList<>();

                    if (keyword != null && !keyword.isBlank()) {

                        String pattern = containsPattern(keyword);

                        predicates.add(cb.or(
                                cb.like(cb.lower(root.<String>get("name")),
                                        pattern, '\\'),
                                cb.like(cb.lower(root.<String>get("email")),
                                        pattern, '\\'),
                                cb.like(cb.lower(root.<String>get("skills")),
                                        pattern, '\\'),
                                cb.like(cb.lower(root.<String>get("location")),
                                        pattern, '\\')
                        ));
                    }

                    if (skills != null && !skills.isBlank()) {

                        predicates.add(cb.like(
                                cb.lower(root.<String>get("skills")),
                                containsPattern(skills), '\\'));
                    }

                    if (location != null && !location.isBlank()) {

                        predicates.add(cb.equal(
                                cb.lower(root.<String>get("location")),
                                location.trim().toLowerCase(Locale.ROOT)));
                    }

                    if (minExperience != null) {

                        predicates.add(cb.greaterThanOrEqualTo(
                                root.<Integer>get("experience"),
                                minExperience));
                    }

                    if (maxExperience != null) {

                        predicates.add(cb.lessThanOrEqualTo(
                                root.<Integer>get("experience"),
                                maxExperience));
                    }

                    if (status != null && !status.isBlank()) {

                        predicates.add(cb.equal(
                                root.<String>get("status"),
                                status.trim().toUpperCase(Locale.ROOT)));
                    }

                    return cb.and(
                            predicates.toArray(new Predicate[0]));
                };

        return candidateRepository
                .findAll(specification, pageable)
                .map(this::mapToResponse);
    }

    // Find candidate or throw exception
    private Candidate findCandidate(Long id) {

        return candidateRepository.findById(id)
                .orElseThrow(() ->
                        new CandidateNotFoundException(
                                "Candidate not found with ID: " + id));
    }

    // Normalize email
    private String normalizeEmail(String email) {

        return email.trim().toLowerCase(Locale.ROOT);
    }

    // Prepare safe LIKE search pattern
    private String containsPattern(String value) {

        return "%" + value.trim()
                .toLowerCase(Locale.ROOT)
                .replace("\\", "\\\\")
                .replace("%", "\\%")
                .replace("_", "\\_") + "%";
    }

    // Convert Request DTO to Entity
    private void mapRequestToCandidate(
            CandidateRequest request,
            Candidate candidate) {

        candidate.setName(request.getName().trim());
        candidate.setEmail(normalizeEmail(request.getEmail()));
        candidate.setPhone(request.getPhone());
        candidate.setSkills(request.getSkills());
        candidate.setExperience(request.getExperience());
        candidate.setLocation(request.getLocation() == null
                ? null : request.getLocation().trim());
        candidate.setStatus(request.getStatus());
    }

    // Convert Entity to Response DTO
    private CandidateResponse mapToResponse(
            Candidate candidate) {

        return new CandidateResponse(
                candidate.getId(),
                candidate.getName(),
                candidate.getEmail(),
                candidate.getPhone(),
                candidate.getSkills(),
                candidate.getExperience(),
                candidate.getLocation(),
                candidate.getStatus()
        );
    }
}
