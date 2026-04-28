package com.esmt.researchplatform;

import com.esmt.researchplatform.dto.DashboardDTO;
import com.esmt.researchplatform.repository.ProjectRepository;
import com.esmt.researchplatform.service.StatisticsService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class StatisticsServiceTest {

    @Mock
    private ProjectRepository projectRepository;

    @InjectMocks
    private StatisticsService statisticsService;

    @Test
    void totalProjetsSiAucunProjet() {
        when(projectRepository.count()).thenReturn(0L);
        when(projectRepository.countProjectsByDomain())
                .thenReturn(List.of());
        when(projectRepository.countByStatus())
                .thenReturn(List.of());
        when(projectRepository.projectCountByParticipant())
                .thenReturn(List.of());
        when(projectRepository.totalBudgetByDomain())
                .thenReturn(List.of());
        when(projectRepository.projectsByYear())
                .thenReturn(List.of());
        when(projectRepository.averageProgress())
                .thenReturn(null);
        when(projectRepository.totalBudget())
                .thenReturn(null);

        DashboardDTO result = statisticsService.getDashboard();

        assertEquals(0L, result.totalProjects());
        assertEquals(0.0, result.averageProgress());
        assertEquals(0.0, result.totalBudget());
    }

    @Test
    void avancementMoyenArrondi() {
        when(projectRepository.count()).thenReturn(2L);
        when(projectRepository.averageProgress())
                .thenReturn(67.666666);
        when(projectRepository.totalBudget())
                .thenReturn(100000.0);
        when(projectRepository.countProjectsByDomain())
                .thenReturn(List.of());
        when(projectRepository.countByStatus())
                .thenReturn(List.of());
        when(projectRepository.projectCountByParticipant())
                .thenReturn(List.of());
        when(projectRepository.totalBudgetByDomain())
                .thenReturn(List.of());
        when(projectRepository.projectsByYear())
                .thenReturn(List.of());

        DashboardDTO result = statisticsService.getDashboard();

        assertEquals(67.67, result.averageProgress());
    }

    @Test
    void statistiquesParDomaine() {
        when(projectRepository.count()).thenReturn(3L);
        when(projectRepository.countProjectsByDomain())
                .thenReturn(List.of(
                        new Object[]{"Intelligence Artificielle", 2L},
                        new Object[]{"Santé", 1L}
                ));
        when(projectRepository.countByStatus())
                .thenReturn(List.of());
        when(projectRepository.projectCountByParticipant())
                .thenReturn(List.of());
        when(projectRepository.totalBudgetByDomain())
                .thenReturn(List.of());
        when(projectRepository.projectsByYear())
                .thenReturn(List.of());
        when(projectRepository.averageProgress())
                .thenReturn(50.0);
        when(projectRepository.totalBudget())
                .thenReturn(500000.0);

        DashboardDTO result = statisticsService.getDashboard();

        assertEquals(2,
                result.projectsByDomain().size());
        assertEquals(2L,
                result.projectsByDomain()
                        .get("Intelligence Artificielle"));
        assertEquals(1L,
                result.projectsByDomain().get("Santé"));
    }
}