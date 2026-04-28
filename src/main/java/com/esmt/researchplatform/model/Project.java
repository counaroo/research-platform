package com.esmt.researchplatform.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.*;
import jakarta.validation.constraints.*;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "projects")
public class Project {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "Le titre est obligatoire")
    @Column(nullable = false)
    private String title;

    @Column(length = 3000)
    private String description;

    private LocalDate startDate;
    private LocalDate endDate;

    @Enumerated(EnumType.STRING)
    private ProjectStatus status;

    @Min(0) @Max(100)
    private Double progressPercentage;

    @Min(0)
    private Double estimatedBudget;

    private String institution;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "domain_id")
    private Domain domain;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "responsible_id")
    @JsonIgnoreProperties({"responsibleProjects","participantProjects",
            "password","authorities"})
    private User responsible;

    @ManyToMany(fetch = FetchType.EAGER)
    @JoinTable(
            name = "project_participants",
            joinColumns = @JoinColumn(name = "project_id"),
            inverseJoinColumns = @JoinColumn(name = "user_id")
    )
    @JsonIgnoreProperties({"responsibleProjects","participantProjects",
            "password","authorities"})
    private List<User> participants = new ArrayList<>();

    public Project() {}

    // ===== Getters & Setters =====
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public LocalDate getStartDate() { return startDate; }
    public void setStartDate(LocalDate startDate) { this.startDate = startDate; }

    public LocalDate getEndDate() { return endDate; }
    public void setEndDate(LocalDate endDate) { this.endDate = endDate; }

    public ProjectStatus getStatus() { return status; }
    public void setStatus(ProjectStatus status) { this.status = status; }

    public Double getProgressPercentage() { return progressPercentage; }
    public void setProgressPercentage(Double p) { this.progressPercentage = p; }

    public Double getEstimatedBudget() { return estimatedBudget; }
    public void setEstimatedBudget(Double estimatedBudget) { this.estimatedBudget = estimatedBudget; }

    public String getInstitution() { return institution; }
    public void setInstitution(String institution) { this.institution = institution; }

    public Domain getDomain() { return domain; }
    public void setDomain(Domain domain) { this.domain = domain; }

    public User getResponsible() { return responsible; }
    public void setResponsible(User responsible) { this.responsible = responsible; }

    public List<User> getParticipants() { return participants; }
    public void setParticipants(List<User> participants) { this.participants = participants; }

    // ===== Builder =====
    public static ProjectBuilder builder() { return new ProjectBuilder(); }

    public static class ProjectBuilder {
        private String title;
        private String description;
        private LocalDate startDate;
        private LocalDate endDate;
        private ProjectStatus status;
        private Double progressPercentage;
        private Double estimatedBudget;
        private String institution;
        private Domain domain;
        private User responsible;

        public ProjectBuilder title(String t) { this.title = t; return this; }
        public ProjectBuilder description(String d) { this.description = d; return this; }
        public ProjectBuilder startDate(LocalDate d) { this.startDate = d; return this; }
        public ProjectBuilder endDate(LocalDate d) { this.endDate = d; return this; }
        public ProjectBuilder status(ProjectStatus s) { this.status = s; return this; }
        public ProjectBuilder progressPercentage(Double p) { this.progressPercentage = p; return this; }
        public ProjectBuilder estimatedBudget(Double b) { this.estimatedBudget = b; return this; }
        public ProjectBuilder institution(String i) { this.institution = i; return this; }
        public ProjectBuilder domain(Domain d) { this.domain = d; return this; }
        public ProjectBuilder responsible(User u) { this.responsible = u; return this; }

        public Project build() {
            Project p = new Project();
            p.title = this.title;
            p.description = this.description;
            p.startDate = this.startDate;
            p.endDate = this.endDate;
            p.status = this.status;
            p.progressPercentage = this.progressPercentage;
            p.estimatedBudget = this.estimatedBudget;
            p.institution = this.institution;
            p.domain = this.domain;
            p.responsible = this.responsible;
            return p;
        }
    }
}