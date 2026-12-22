package com.workanalytics.backend.repository;

import com.workanalytics.backend.entity.Tag;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface TagRepository extends JpaRepository<Tag, Long> {

    Optional<Tag> findByNameIgnoreCase(String name);

    boolean existsByNameIgnoreCase(String name);

    // Fetch all tags by name list — used when creating/updating task tags
    List<Tag> findByNameInIgnoreCase(List<String> names);
}
