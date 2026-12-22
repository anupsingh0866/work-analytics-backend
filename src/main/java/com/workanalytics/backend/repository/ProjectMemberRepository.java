package com.workanalytics.backend.repository;

import com.workanalytics.backend.entity.ProjectMember;
import com.workanalytics.backend.enums.ProjectMemberRole;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ProjectMemberRepository extends JpaRepository<ProjectMember, Long> {

    // Check membership before allowing access
    boolean existsByProjectIdAndUserId(Long projectId, Long userId);

    Optional<ProjectMember> findByProjectIdAndUserId(Long projectId, Long userId);

    // All members of a project (for team list, project detail)
    List<ProjectMember> findByProjectIdOrderByJoinedAtAsc(Long projectId);

    // All projects a user is a member of (for employee project listing)
    List<ProjectMember> findByUserId(Long userId);

    // Remove a member from a project (DELETE /projects/{id}/members/{userId})
    void deleteByProjectIdAndUserId(Long projectId, Long userId);

    // Count members per project (for project stats)
    long countByProjectId(Long projectId);

    // All non-owner members (for display in team section)
    @Query("""
        SELECT pm FROM ProjectMember pm
        WHERE pm.project.id = :projectId
          AND pm.role <> :ownerRole
        ORDER BY pm.joinedAt ASC
    """)
    List<ProjectMember> findNonOwnersByProjectId(
        @Param("projectId")  Long              projectId,
        @Param("ownerRole")  ProjectMemberRole ownerRole
    );
}
