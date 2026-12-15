package com.devconnect.DevConnectB.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "developers", uniqueConstraints = {
        @UniqueConstraint(name = "uk_developer_email", columnNames = "email"),
        @UniqueConstraint(name = "uk_developer_phone", columnNames = "phone")
})
public class Developer {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String firstName;
    private String lastName;
    @Column(nullable = false)
    private String email;
    private String phone;
    @Column(length = 4000)
    private String bio;
    private String city;
    private String linkedinURL;
    private String githubURL;
    @ElementCollection
    @CollectionTable(name = "developer_skills", joinColumns = @JoinColumn(name = "developer_id"))
    @Column(name = "skill")
    private List<String> skills = new ArrayList<>();
    private String organisation;
    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @PrePersist void onCreate() { if (createdAt == null) createdAt = LocalDateTime.now(); }
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getFirstName() { return firstName; }
    public void setFirstName(String v) { firstName = v; }
    public String getLastName() { return lastName; }
    public void setLastName(String v) { lastName = v; }
    public String getEmail() { return email; }
    public void setEmail(String v) { email = v; }
    public String getPhone() { return phone; }
    public void setPhone(String v) { phone = v; }
    public String getBio() { return bio; }
    public void setBio(String v) { bio = v; }
    public String getCity() { return city; }
    public void setCity(String v) { city = v; }
    public String getLinkedinURL() { return linkedinURL; }
    public void setLinkedinURL(String v) { linkedinURL = v; }
    public String getGithubURL() { return githubURL; }
    public void setGithubURL(String v) { githubURL = v; }
    public List<String> getSkills() { return skills; }
    public void setSkills(List<String> v) { skills = v == null ? new ArrayList<>() : new ArrayList<>(v); }
    public String getOrganisation() { return organisation; }
    public void setOrganisation(String v) { organisation = v; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime v) { createdAt = v; }
}
