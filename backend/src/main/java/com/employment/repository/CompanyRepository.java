package com.employment.repository;

import com.employment.entity.Company;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.Optional;
import java.util.List;

@Repository
public interface CompanyRepository extends JpaRepository<Company, Integer> {
    Optional<Company> findByUsername(String username);
    Optional<Company> findByEmail(String email);
    List<Company> findByAuditStatus(Integer auditStatus);
}
