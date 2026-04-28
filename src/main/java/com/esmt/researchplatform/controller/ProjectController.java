package com.esmt.researchplatform.controller;

import com.esmt.researchplatform.dto.ProjectDTO;
import com.esmt.researchplatform.dto.ProjectRequest;
import com.esmt.researchplatform.service.ProjectService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/projects")
@Tag(name = "Projets")
@SecurityRequirement(name = "bearerAuth")
public class ProjectController {

    private final ProjectService projectService;

    public ProjectController(ProjectService projectService) {
        this.projectService = projectService;
    }

    @GetMapping
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "Lister les projets")
    public List<ProjectDTO> getAll(
            @AuthenticationPrincipal UserDetails user) {
        return projectService.getProjectsForUser(user.getUsername());
    }

    @GetMapping("/{id}")
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "Obtenir un projet par ID")
    public ProjectDTO getById(
            @PathVariable Long id,
            @AuthenticationPrincipal UserDetails user) {
        return projectService.getProjectById(id, user.getUsername());
    }

    @PostMapping
    @PreAuthorize("isAuthenticated()")
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Créer un projet")
    public ProjectDTO create(
            @Valid @RequestBody ProjectRequest req,
            @AuthenticationPrincipal UserDetails user) {
        return projectService.createProject(req, user.getUsername());
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN','MANAGER')")
    @Operation(summary = "Modifier un projet")
    public ProjectDTO update(
            @PathVariable Long id,
            @Valid @RequestBody ProjectRequest req,
            @AuthenticationPrincipal UserDetails user) {
        return projectService.updateProject(id, req, user.getUsername());
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Supprimer un projet")
    public void delete(@PathVariable Long id) {
        projectService.deleteProject(id);
    }
}