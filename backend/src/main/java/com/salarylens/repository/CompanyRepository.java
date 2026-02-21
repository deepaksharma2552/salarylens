package com.salarylens.repository;

import com.salarylens.entity.Company;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface CompanyRepository extends JpaRepository<Company, Long> {

    Optional<Company> findByNameIgnoreCase(String name);

    boolean existsByNameIgnoreCase(String name);

    List<Company> findAllByOrderByNameAsc();

    @Query("SELECT c FROM Company c LEFT JOIN FETCH c.salaries s WHERE s.approved = true AND c.id = :id")
    Optional<Company> findByIdWithApprovedSalaries(Long id);
}
