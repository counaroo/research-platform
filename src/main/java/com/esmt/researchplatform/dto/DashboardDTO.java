package com.esmt.researchplatform.dto;

import java.util.Map;

public record DashboardDTO(
        long                 totalProjects,
        Map<String, Long>    projectsByDomain,
        Map<String, Long>    projectsByStatus,
        Map<String, Long>    projectsByParticipant,
        Map<String, Double>  budgetByDomain,
        Map<Integer, Long>   projectsByYear,
        double               averageProgress,
        double               totalBudget
) {}