package com.workanalytics.backend.repository;

import com.workanalytics.backend.entity.Achievement;
import com.workanalytics.backend.enums.AchievementRarity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface AchievementRepository extends JpaRepository<Achievement, Long> {

    // All achievements ordered by rarity for profile achievements tab
    // Order: LEGENDARY → EPIC → RARE → COMMON
    List<Achievement> findAllByOrderByRarityDescNameAsc();

    // Filter by criteria_type — used by achievement evaluation service
    List<Achievement> findByCriteriaType(String criteriaType);

    // Filter by rarity — useful for admin or future filtering
    List<Achievement> findByRarity(AchievementRarity rarity);
}
