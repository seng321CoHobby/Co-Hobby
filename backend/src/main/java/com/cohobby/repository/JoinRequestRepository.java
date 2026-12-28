package com.cohobby.repository;

import com.cohobby.domain.JoinRequest;
import com.cohobby.domain.JoinRequestStatus;
import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface JoinRequestRepository extends JpaRepository<JoinRequest, UUID> {

    /** The group of a request, without loading the request: it may change until the group is locked. */
    @Query("SELECT r.group.id FROM JoinRequest r WHERE r.id = :id")
    Optional<UUID> findGroupIdById(@Param("id") UUID id);

    List<JoinRequest> findByGroupIdAndStatus(UUID groupId, JoinRequestStatus status);

    /** The pending requests for every group this user owns, oldest first. */
    @Query("""
            SELECT r FROM JoinRequest r JOIN FETCH r.group g JOIN FETCH g.category JOIN FETCH r.skillRole
            WHERE r.status = com.cohobby.domain.JoinRequestStatus.PENDING
              AND EXISTS (SELECT 1 FROM GroupMember m WHERE m.group = g AND m.userId = :ownerId
                          AND m.memberRole = com.cohobby.domain.MemberRole.OWNER)
            ORDER BY r.createdAt, r.id""")
    List<JoinRequest> findPendingForOwner(@Param("ownerId") UUID ownerId);

    @Query("""
            SELECT count(r) FROM JoinRequest r
            WHERE r.status = com.cohobby.domain.JoinRequestStatus.PENDING
              AND EXISTS (SELECT 1 FROM GroupMember m WHERE m.group = r.group AND m.userId = :ownerId
                          AND m.memberRole = com.cohobby.domain.MemberRole.OWNER)""")
    long countPendingForOwner(@Param("ownerId") UUID ownerId);

    /** The requests this user sent, newest first. */
    @Query("""
            SELECT r FROM JoinRequest r JOIN FETCH r.group g JOIN FETCH g.category JOIN FETCH r.skillRole
            WHERE r.userId = :userId
            ORDER BY r.createdAt DESC, r.id""")
    List<JoinRequest> findSentBy(@Param("userId") UUID userId);

    @Query("SELECT count(r) FROM JoinRequest r WHERE r.userId = :userId AND r.answeredAt IS NOT NULL AND r.readAt IS NULL")
    long countUnreadAnswers(@Param("userId") UUID userId);

    @Modifying
    @Query("UPDATE JoinRequest r SET r.readAt = :now WHERE r.userId = :userId AND r.answeredAt IS NOT NULL AND r.readAt IS NULL")
    void markAnswersRead(@Param("userId") UUID userId, @Param("now") Instant now);
}
