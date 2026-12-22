package com.workanalytics.backend.repository;

import com.workanalytics.backend.entity.XpTransaction;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface XpTransactionRepository extends JpaRepository<XpTransaction, Long> {

    // Full XP history for a user — paginated (future admin panel)
    Page<XpTransaction> findByUserIdOrderByCreatedAtDesc(Long userId, Pageable pageable);

    // Verify users.xp cache — sum of all transactions is source of truth
    @Query("SELECT COALESCE(SUM(xt.amount), 0) FROM XpTransaction xt WHERE xt.user.id = :userId")
    Integer sumXpByUserId(@Param("userId") Long userId);

    // Recent XP events for profile activity feed
    List<XpTransaction> findTop10ByUserIdOrderByCreatedAtDesc(Long userId);

    // How much XP earned from a specific reason type
    @Query("""
        SELECT COALESCE(SUM(xt.amount), 0) FROM XpTransaction xt
        WHERE xt.user.id = :userId AND xt.reason = :reason
    """)
    Integer sumXpByUserIdAndReason(
        @Param("userId") Long   userId,
        @Param("reason") String reason
    );
}
