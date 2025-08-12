package com.example.screenwriting.screenplay.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.example.screenwriting.screenplay.entity.Like;

@Repository
public interface LikeRepository extends JpaRepository<Like, Long> {
    boolean existsByUserIdAndScreenplayId(Long userId, Long screenplayId);
    void deleteByUserIdAndScreenplayId(Long userId, Long screenplayId);
    int countByScreenplayId(Long screenplayId);
    Optional<Like> findByUserIdAndScreenplayId(Long userId, Long screenplayId);

}

