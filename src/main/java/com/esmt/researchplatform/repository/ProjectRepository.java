package com.esmt.researchplatform.repository;

import com.esmt.researchplatform.model.Project;
import com.esmt.researchplatform.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import java.util.List;

public interface ProjectRepository extends JpaRepository<Project, Long> {

    // Projets d'un candidat : ceux dont il est responsable OU participant
    @Query("SELECT DISTINCT p FROM Project p LEFT JOIN p.participants pa " +
            "WHERE p.responsible = :user OR pa = :user")
    List<Project> findProjectsByUser(User user);

    // ===== Statistiques =====

    @Query("SELECT p.domain.name, COUNT(p) FROM Project p " +
            "WHERE p.domain IS NOT NULL GROUP BY p.domain.name")
    List<Object[]> countProjectsByDomain();

    @Query("SELECT p.status, COUNT(p) FROM Project p GROUP BY p.status")
    List<Object[]> countByStatus();

    @Query("SELECT AVG(p.progressPercentage) FROM Project p " +
            "WHERE p.progressPercentage IS NOT NULL")
    Double averageProgress();

    @Query("SELECT SUM(p.estimatedBudget) FROM Project p " +
            "WHERE p.estimatedBudget IS NOT NULL")
    Double totalBudget();

    @Query("SELECT u.username, COUNT(p) FROM Project p JOIN p.participants u " +
            "GROUP BY u.username ORDER BY COUNT(p) DESC")
    List<Object[]> projectCountByParticipant();

    @Query("SELECT p.domain.name, SUM(p.estimatedBudget) FROM Project p " +
            "WHERE p.domain IS NOT NULL GROUP BY p.domain.name")
    List<Object[]> totalBudgetByDomain();

    @Query("SELECT YEAR(p.startDate), COUNT(p) FROM Project p " +
            "WHERE p.startDate IS NOT NULL " +
            "GROUP BY YEAR(p.startDate) ORDER BY YEAR(p.startDate)")
    List<Object[]> projectsByYear();
}