package com.esmt.researchplatform.dto;

import com.esmt.researchplatform.model.ProjectStatus;
import java.time.LocalDate;
import java.util.List;

public record ProjectDTO(
        Long          id,
        String        title,
        String        description,
        LocalDate     startDate,
        LocalDate     endDate,
        ProjectStatus status,
        Double        progressPercentage,
        Double        estimatedBudget,
        String        institution,
        String        domainName,
        Long          domainId,
        String        responsibleName,
        Long          responsibleId,
        List<UserDTO> participants
) {}