package com.employment.repository;

import com.employment.entity.Post;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface PostRepository extends JpaRepository<Post, Integer> {
    List<Post> findByUserIdAndUserTypeOrderByCreateTimeDesc(Integer userId, String userType);
    List<Post> findByPostTypeAndStatusOrderByCreateTimeDesc(String postType, Integer status);
}
