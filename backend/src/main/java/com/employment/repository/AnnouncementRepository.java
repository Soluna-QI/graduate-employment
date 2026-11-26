package com.employment.repository;

import com.employment.entity.Announcement;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface AnnouncementRepository extends JpaRepository<Announcement, Integer> {
    List<Announcement> findByStatusOrderByCreateTimeDesc(Integer status);
    List<Announcement> findByCategoryAndStatusOrderByCreateTimeDesc(String category, Integer status);
}
