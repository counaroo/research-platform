package com.esmt.researchplatform.dto;

import com.esmt.researchplatform.model.ProjectStatus;
import jakarta.validation.constraints.*;
import java.time.LocalDate;
import java.util.List;

public record ProjectRequest(
        @NotBlank(message = "Le titre est obligatoire")
        String        title,
        String        description,
        LocalDate     startDate,
        LocalDate     endDate,
        ProjectStatus status,
        @Min(0) @Max(100)
        Double        progressPercentage,
        @Min(0)
        Double        estimatedBudget,
        String        institution,
        Long          domainId,
        Long          responsibleId,
        List<Long>    participantIds
) {}