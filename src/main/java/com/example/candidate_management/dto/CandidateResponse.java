
package com.example.candidate_management.dto;

public class CandidateResponse {

    private Long id;
    private String name;
    private String email;
    private String phone;
    private String skills;
    private Integer experience;
    private String location;
    private String status;

    public CandidateResponse(
            Long id,
            String name,
            String email,
            String phone,
            String skills,
            Integer experience,
            String location,
            String status) {

        this.id = id;
        this.name = name;
        this.email = email;
        this.phone = phone;
        this.skills = skills;
        this.experience = experience;
        this.location = location;
        this.status = status;
    }

    public Long getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getEmail() {
        return email;
    }

    public String getPhone() {
        return phone;
    }

    public String getSkills() {
        return skills;
    }

    public Integer getExperience() {
        return experience;
    }

    public String getLocation() {
        return location;
    }

    public String getStatus() {
        return status;
    }
}
