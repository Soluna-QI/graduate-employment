package com.employment.repository;

import com.employment.entity.Position;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface PositionRepository extends JpaRepository<Position, Integer> {
    List<Position> findByCompanyId(Integer companyId);
    List<Position> findByStatus(Integer status);
}
