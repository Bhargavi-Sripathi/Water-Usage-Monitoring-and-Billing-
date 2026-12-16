package com.wm.wm.repository;

import com.wm.wm.entity.Recommendation;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface RecommendationRepository
        extends JpaRepository<Recommendation, Long> {

    List<Recommendation>
    findTop3ByResidentIdOrderByCreatedAtDescIdDesc(Long residentId);

    void deleteByResidentId(Long residentId);
}