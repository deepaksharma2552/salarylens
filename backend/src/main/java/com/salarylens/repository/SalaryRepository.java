package com.salarylens.repository;

import com.salarylens.entity.Salary;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * Salary repository — Spring Data JPA with Hibernate under the hood.
 * Custom JPQL queries for filtering, aggregation, and stats.
 */
@Repository
public interface SalaryRepository extends JpaRepository<Salary, Long> {

    // ── Filtered list (dashboard) ─────────────────────────────────────────────

    @Query("""
        SELECT s FROM Salary s
        WHERE s.approved = true
          AND (:companyName IS NULL OR LOWER(s.company.name) LIKE LOWER(CONCAT('%', :companyName, '%')))
          AND (:level    IS NULL OR s.level    = :level)
          AND (:role     IS NULL OR s.role     = :role)
          AND (:location IS NULL OR s.location = :location)
        """)
    Page<Salary> findFiltered(
        @Param("companyName") String companyName,
        @Param("level")       String level,
        @Param("role")        String role,
        @Param("location")    String location,
        Pageable pageable
    );

    // ── Per-company breakdown ─────────────────────────────────────────────────

    List<Salary> findByCompanyIdAndApprovedTrueOrderByExperienceAsc(Long companyId);

    // ── Admin: pending submissions ────────────────────────────────────────────

    List<Salary> findByApprovedFalseOrderByCreatedAtDesc();

    // ── Aggregated stats ──────────────────────────────────────────────────────

    @Query("""
        SELECT AVG(s.baseSalary), AVG(s.totalCompensation),
               MAX(s.baseSalary), MAX(s.totalCompensation),
               AVG(s.experience), COUNT(s)
        FROM Salary s WHERE s.approved = true
        """)
    Object[] globalStats();

    // ── Distinct filter options ───────────────────────────────────────────────

    @Query("SELECT DISTINCT s.level    FROM Salary s WHERE s.approved = true ORDER BY s.level")
    List<String> findDistinctLevels();

    @Query("SELECT DISTINCT s.role     FROM Salary s WHERE s.approved = true ORDER BY s.role")
    List<String> findDistinctRoles();

    @Query("SELECT DISTINCT s.location FROM Salary s WHERE s.approved = true ORDER BY s.location")
    List<String> findDistinctLocations();

    // ── CSV export ────────────────────────────────────────────────────────────

    @Query("SELECT s FROM Salary s WHERE s.approved = true ORDER BY s.company.name, s.level")
    List<Salary> findAllApprovedForExport();

    // ── Comparison: avg total comp per company ────────────────────────────────

    @Query("""
        SELECT s.company.id, s.company.name, s.level,
               AVG(s.baseSalary), AVG(s.bonus), AVG(s.totalCompensation)
        FROM Salary s
        WHERE s.approved = true AND s.company.id IN :companyIds
        GROUP BY s.company.id, s.company.name, s.level
        ORDER BY s.company.name, s.level
        """)
    List<Object[]> findComparisonData(@Param("companyIds") List<Long> companyIds);
}
