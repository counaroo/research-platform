package com.esmt.researchplatform.service;

import com.esmt.researchplatform.dto.ProjectDTO;
import com.esmt.researchplatform.dto.ProjectRequest;
import com.esmt.researchplatform.dto.UserDTO;
import com.esmt.researchplatform.model.*;
import com.esmt.researchplatform.repository.*;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ProjectService {

    private final ProjectRepository projectRepository;
    private final UserRepository    userRepository;
    private final DomainRepository  domainRepository;

    public ProjectService(ProjectRepository projectRepository,
                          UserRepository userRepository,
                          DomainRepository domainRepository) {
        this.projectRepository = projectRepository;
        this.userRepository    = userRepository;
        this.domainRepository  = domainRepository;
    }

    public List<ProjectDTO> getProjectsForUser(String username) {
        User user = getUser(username);
        String role = getRole(user);
        List<Project> projects =
                ("ADMIN".equals(role) || "MANAGER".equals(role))
                        ? projectRepository.findAll()
                        : projectRepository.findProjectsByUser(user);
        return projects.stream().map(this::toDTO).toList();
    }

    public ProjectDTO getProjectById(Long id, String username) {
        Project project = projectRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Projet introuvable"));
        User user = getUser(username);
        String role = getRole(user);
        if (!"ADMIN".equals(role) && !"MANAGER".equals(role)) {
            boolean isResponsible = project.getResponsible() != null
                    && project.getResponsible().getId().equals(user.getId());
            boolean isParticipant = project.getParticipants().stream()
                    .anyMatch(p -> p.getId().equals(user.getId()));
            if (!isResponsible && !isParticipant)
                throw new RuntimeException("Accès refusé à ce projet");
        }
        return toDTO(project);
    }

    public ProjectDTO createProject(ProjectRequest req, String username) {
        Project project = buildProject(new Project(), req, username);
        return toDTO(projectRepository.save(project));
    }

    public ProjectDTO updateProject(Long id, ProjectRequest req,
                                    String username) {
        Project project = projectRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Projet introuvable"));
        buildProject(project, req, username);
        return toDTO(projectRepository.save(project));
    }

    public void deleteProject(Long id) {
        projectRepository.deleteById(id);
    }

    private Project buildProject(Project p, ProjectRequest req,
                                 String creatorUsername) {
        p.setTitle(req.title());
        p.setDescription(req.description());
        p.setStartDate(req.startDate());
        p.setEndDate(req.endDate());
        p.setStatus(req.status() != null
                ? req.status() : ProjectStatus.EN_COURS);
        p.setProgressPercentage(req.progressPercentage());
        p.setEstimatedBudget(req.estimatedBudget());
        p.setInstitution(req.institution());

        if (req.domainId() != null)
            p.setDomain(domainRepository.findById(req.domainId())
                    .orElse(null));

        if (req.responsibleId() != null)
            p.setResponsible(userRepository.findById(req.responsibleId())
                    .orElse(null));
        else if (p.getResponsible() == null)
            p.setResponsible(userRepository
                    .findByUsername(creatorUsername).orElse(null));

        if (req.participantIds() != null)
            p.setParticipants(
                    userRepository.findAllById(req.participantIds()));
        return p;
    }

    private User getUser(String username) {
        return userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException(
                        "Utilisateur introuvable"));
    }

    private String getRole(User user) {
        return user.getRole() != null
                ? user.getRole().getName() : "USER";
    }

    public ProjectDTO toDTO(Project p) {
        return new ProjectDTO(
                p.getId(), p.getTitle(), p.getDescription(),
                p.getStartDate(), p.getEndDate(), p.getStatus(),
                p.getProgressPercentage(), p.getEstimatedBudget(),
                p.getInstitution(),
                p.getDomain() != null ? p.getDomain().getName() : null,
                p.getDomain() != null ? p.getDomain().getId()   : null,
                p.getResponsible() != null
                        ? (p.getResponsible().getFullName() != null
                        ? p.getResponsible().getFullName()
                        : p.getResponsible().getUsername()) : null,
                p.getResponsible() != null
                        ? p.getResponsible().getId() : null,
                p.getParticipants().stream().map(u -> new UserDTO(
                        u.getId(), u.getUsername(), u.getEmail(),
                        u.getFullName(),
                        u.getRole() != null ? u.getRole().getName() : null
                )).toList()
        );
    }
}