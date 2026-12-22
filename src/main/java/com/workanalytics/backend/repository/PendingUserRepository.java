package com.workanalytics.backend.repository;

import com.workanalytics.backend.entity.PendingUser;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface PendingUserRepository extends JpaRepository<PendingUser, Long> {

    // Auth check — block re-registration while pending
    boolean existsByEmail(String email);

    Optional<PendingUser> findByEmail(String email);

    // User Management screen — "Approve New Users" section
    List<PendingUser> findAllByOrderByRequestDateDesc();

    // Count for badge on User Management screen header
    long count();
}
