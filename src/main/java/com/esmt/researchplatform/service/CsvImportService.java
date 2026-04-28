package com.esmt.researchplatform.service;

import com.esmt.researchplatform.model.*;
import com.esmt.researchplatform.repository.*;
import com.opencsv.CSVReader;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.InputStreamReader;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Service
public class CsvImportService {

    private static final Logger log =
            LoggerFactory.getLogger(CsvImportService.class);

    private final ProjectRepository projectRepository;
    private final DomainRepository  domainRepository;
    private final UserRepository    userRepository;
    private final RoleRepository    roleRepository;

    public CsvImportService(ProjectRepository projectRepository,
                            DomainRepository domainRepository,
                            UserRepository userRepository,
                            RoleRepository roleRepository) {
        this.projectRepository = projectRepository;
        this.domainRepository  = domainRepository;
        this.userRepository    = userRepository;
        this.roleRepository    = roleRepository;
    }

    public int importFromFile(MultipartFile file) throws Exception {
        List<Project> projects = new ArrayList<>();
        try (CSVReader reader = new CSVReader(
                new InputStreamReader(file.getInputStream()))) {
            String[] line;
            boolean firstLine = true;
            while ((line = reader.readNext()) != null) {
                if (firstLine) { firstLine = false; continue; }
                if (line.length < 10) continue;
                try {
                    Project p = parseLine(line);
                    if (p != null) projects.add(p);
                } catch (Exception e) {
                    log.warn("Ligne ignorée : {}", e.getMessage());
                }
            }
        }
        projectRepository.saveAll(projects);
        return projects.size();
    }

    private Project parseLine(String[] cols) {
        String title = cols[1].trim();
        if (title.isEmpty()) return null;

        Domain domain      = getOrCreateDomain(cols[2].trim());
        User   responsible = getOrCreateUser(cols[9].trim());

        ProjectStatus status;
        try {
            status = ProjectStatus.valueOf(cols[6].trim()
                    .toUpperCase().replace(" ", "_"));
        } catch (Exception e) { status = ProjectStatus.EN_COURS; }

        double budget = 0.0;
        try { budget = Double.parseDouble(
                cols[7].trim().replace(",", ".")); }
        catch (Exception ignored) {}

        double progress = 0.0;
        try { progress = Double.parseDouble(
                cols[11].trim().replace("%", "").trim()); }
        catch (Exception ignored) {}

        return Project.builder()
                .title(title)
                .description(cols[3].trim())
                .startDate(parseDate(cols[4].trim()))
                .endDate(parseDate(cols[5].trim()))
                .status(status)
                .estimatedBudget(budget)
                .institution(cols[8].trim())
                .progressPercentage(progress)
                .domain(domain)
                .responsible(responsible)
                .build();
    }

    private Domain getOrCreateDomain(String name) {
        if (name == null || name.isEmpty()) return null;
        return domainRepository.findByName(name).orElseGet(() ->
                domainRepository.save(
                        Domain.builder().name(name).build()));
    }

    private User getOrCreateUser(String username) {
        if (username == null || username.isEmpty()) return null;
        return userRepository.findByUsername(username).orElseGet(() -> {
            Role role = roleRepository.findByName("USER")
                    .orElse(roleRepository.save(
                            Role.builder().name("USER").build()));
            return userRepository.save(User.builder()
                    .username(username).fullName(username)
                    .role(role).build());
        });
    }

    private LocalDate parseDate(String date) {
        if (date == null || date.isEmpty()) return null;
        try { return LocalDate.parse(date); }
        catch (Exception e) {
            try { return LocalDate.parse(date.replace("/", "-")); }
            catch (Exception ex) { return null; }
        }
    }
}