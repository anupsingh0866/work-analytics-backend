package com.workanalytics.backend.repository;

import com.workanalytics.backend.entity.UserSettings;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface UserSettingsRepository extends JpaRepository<UserSettings, Long> {

    // Primary lookup — always by userId
    Optional<UserSettings> findByUserId(Long userId);

    // Existence check before auto-create on user approval
    boolean existsByUserId(Long userId);

    // Delete cascades from user delete, but explicit delete available if needed
    void deleteByUserId(Long userId);
}
