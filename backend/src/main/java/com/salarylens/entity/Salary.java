package com.salarylens.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.*;
import java.time.LocalDateTime;

/**
 * Salary entity — core data model.
 * Hibernate maps this to the "salaries" table with a FK to companies.
 */
@Entity
@Table(name = "salaries", indexes = {
    @Index(name = "idx_salary_company", columnList = "company_id"),
    @Index(name = "idx_salary_level",   columnList = "level"),
    @Index(name = "idx_salary_role",    columnList = "role"),
    @Index(name = "idx_salary_approved",columnList = "approved")
})
@Getter @Setter
@NoArgsConstructor @AllArgsConstructor
@Builder
public class Salary {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * Many salaries belong to one company.
     * EAGER load company so it's always available when serializing a salary response.
     */
    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "company_id", nullable = false)
    private Company company;

    @NotBlank
    @Column(nullable = false, length = 50)
    private String level;           // e.g. L3, L5, Senior, Staff, Principal

    @NotBlank
    @Column(nullable = false, length = 100)
    private String role;            // e.g. SDE, DevOps, Data Scientist

    @NotBlank
    @Column(nullable = false, length = 100)
    private String location;

    @Min(0) @Max(50)
    @Column(nullable = false)
    private Integer experience;     // years of experience

    @Min(0)
    @Column(name = "base_salary", nullable = false)
    private Integer baseSalary;

    @Min(0)
    @Column(nullable = false)
    private Integer bonus;

    @Min(0)
    @Column(nullable = false)
    private Integer stock;          // total 4-year vesting grant

    @Column(name = "total_compensation", nullable = false)
    private Integer totalCompensation;  // computed: base + bonus + stock/4

    @Column(nullable = false)
    @Builder.Default
    private Boolean approved = false;   // pending admin review

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    /** Auto-compute totalCompensation before saving. */
    @PrePersist
    @PreUpdate
    protected void computeAndTimestamp() {
        this.totalCompensation = this.baseSalary
            + (this.bonus != null ? this.bonus : 0)
            + (this.stock != null ? Math.round(this.stock / 4f) : 0);
        if (this.createdAt == null) this.createdAt = LocalDateTime.now();
    }
}
