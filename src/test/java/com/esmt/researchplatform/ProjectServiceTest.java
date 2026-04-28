package com.esmt.researchplatform;

import com.esmt.researchplatform.dto.ProjectDTO;
import com.esmt.researchplatform.model.*;
import com.esmt.researchplatform.repository.*;
import com.esmt.researchplatform.service.ProjectService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class ProjectServiceTest {

    @Mock private ProjectRepository projectRepository;
    @Mock private UserRepository    userRepository;
    @Mock private DomainRepository  domainRepository;

    @InjectMocks
    private ProjectService projectService;

    private User adminUser;
    private User candidatUser;
    private Role adminRole;
    private Role userRole;

    @BeforeEach
    void setUp() {
        adminRole  = Role.builder().name("ADMIN").build();
        userRole   = Role.builder().name("USER").build();

        adminUser = User.builder()
                .username("admin").role(adminRole).build();

        candidatUser = User.builder()
                .username("candidat").role(userRole).build();
    }

    @Test
    void adminVoitTousLesProjets() {
        // Un ADMIN doit voir tous les projets
        Project p1 = Project.builder().title("Projet IA")
                .responsible(adminUser).build();
        Project p2 = Project.builder().title("Projet Santé")
                .responsible(candidatUser).build();

        when(userRepository.findByUsername("admin"))
                .thenReturn(Optional.of(adminUser));
        when(projectRepository.findAll())
                .thenReturn(List.of(p1, p2));

        List<ProjectDTO> result =
                projectService.getProjectsForUser("admin");

        assertEquals(2, result.size());
        verify(projectRepository, times(1)).findAll();
        verify(projectRepository, never()).findProjectsByUser(any());
    }

    @Test
    void candidatVoitSesProjets() {
        // Un candidat (USER) ne voit que ses propres projets
        Project p1 = Project.builder().title("Mon Projet")
                .responsible(candidatUser).build();

        when(userRepository.findByUsername("candidat"))
                .thenReturn(Optional.of(candidatUser));
        when(projectRepository.findProjectsByUser(candidatUser))
                .thenReturn(List.of(p1));

        List<ProjectDTO> result =
                projectService.getProjectsForUser("candidat");

        assertEquals(1, result.size());
        assertEquals("Mon Projet", result.get(0).title());
        verify(projectRepository, never()).findAll();
    }

    @Test
    void candidatNePeutPasVoirProjetDAutrui() {
        // Un candidat ne peut pas accéder au projet d'un autre
        Project projet = Project.builder()
                .title("Projet Privé")
                .responsible(adminUser)
                .build();

        when(projectRepository.findById(1L))
                .thenReturn(Optional.of(projet));
        when(userRepository.findByUsername("candidat"))
                .thenReturn(Optional.of(candidatUser));

        // Doit lever une exception
        assertThrows(RuntimeException.class, () ->
                projectService.getProjectById(1L, "candidat"));
    }
}