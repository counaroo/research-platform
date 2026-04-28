package com.esmt.researchplatform.controller;

import com.esmt.researchplatform.service.CsvImportService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.Map;

@RestController
@RequestMapping("/api/import")
@Tag(name = "Import CSV")
@SecurityRequirement(name = "bearerAuth")
public class ImportController {

    private final CsvImportService csvImportService;

    public ImportController(CsvImportService csvImportService) {
        this.csvImportService = csvImportService;
    }

    @PostMapping("/csv")
    @PreAuthorize("hasAnyRole('ADMIN','MANAGER')")
    @Operation(summary = "Importer depuis CSV")
    public Map<String, Object> importCsv(
            @RequestParam("file") MultipartFile file) {
        try {
            int count = csvImportService.importFromFile(file);
            return Map.of(
                    "success", true,
                    "imported", count,
                    "message", count + " projets importés avec succès"
            );
        } catch (Exception e) {
            return Map.of(
                    "success", false,
                    "message", "Erreur : " + e.getMessage()
            );
        }
    }
}