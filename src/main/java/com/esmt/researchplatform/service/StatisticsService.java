package com.esmt.researchplatform.service;

import com.esmt.researchplatform.dto.DashboardDTO;
import com.esmt.researchplatform.repository.ProjectRepository;
import org.springframework.stereotype.Service;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class StatisticsService {

    private final ProjectRepository projectRepository;

    public StatisticsService(ProjectRepository projectRepository) {
        this.projectRepository = projectRepository;
    }

    public DashboardDTO getDashboard() {
        return new DashboardDTO(
                projectRepository.count(),
                projectsByDomain(),
                projectsByStatus(),
                projectsByParticipant(),
                budgetByDomain(),
                projectsByYear(),
                averageProgress(),
                totalBudget()
        );
    }

    public Map<String, Long> projectsByDomain() {
        return projectRepository.countProjectsByDomain().stream()
                .collect(Collectors.toMap(
                        r -> (String) r[0], r -> (Long) r[1],
                        (a, b) -> a, LinkedHashMap::new));
    }

    public Map<String, Long> projectsByStatus() {
        return projectRepository.countByStatus().stream()
                .collect(Collectors.toMap(
                        r -> r[0].toString(), r -> (Long) r[1],
                        (a, b) -> a, LinkedHashMap::new));
    }

    public Map<String, Long> projectsByParticipant() {
        return projectRepository.projectCountByParticipant().stream()
                .collect(Collectors.toMap(
                        r -> (String) r[0], r -> (Long) r[1],
                        (a, b) -> a, LinkedHashMap::new));
    }

    public Map<String, Double> budgetByDomain() {
        return projectRepository.totalBudgetByDomain().stream()
                .collect(Collectors.toMap(
                        r -> (String) r[0],
                        r -> r[1] != null ? ((Number) r[1]).doubleValue() : 0.0,
                        (a, b) -> a, LinkedHashMap::new));
    }

    public Map<Integer, Long> projectsByYear() {
        return projectRepository.projectsByYear().stream()
                .collect(Collectors.toMap(
                        r -> ((Number) r[0]).intValue(), r -> (Long) r[1],
                        (a, b) -> a, LinkedHashMap::new));
    }

    public double averageProgress() {
        Double avg = projectRepository.averageProgress();
        return avg != null ? Math.round(avg * 100.0) / 100.0 : 0.0;
    }

    public double totalBudget() {
        Double total = projectRepository.totalBudget();
        return total != null ? total : 0.0;
    }
}