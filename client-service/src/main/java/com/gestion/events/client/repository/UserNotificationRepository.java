package com.gestion.events.client.repository;

import com.gestion.events.client.entity.UserNotification;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

/**
 * Repository interface for UserNotification entity.
 * Provides CRUD operations and custom queries for user notifications.
 */
@Repository
public interface UserNotificationRepository extends JpaRepository<UserNotification, UUID> {

    /**
     * Find all notifications for a specific user, ordered by creation date (newest
     * first).
     *
     * @param userId the user ID
     * @return list of notifications
     */
    List<UserNotification> findByUserIdOrderByCreatedAtDesc(UUID userId);

    /**
     * Find unread notifications for a specific user.
     *
     * @param userId the user ID
     * @param isRead read status (false for unread)
     * @return list of unread notifications
     */
    List<UserNotification> findByUserIdAndIsReadOrderByCreatedAtDesc(UUID userId, Boolean isRead);

    /**
     * Count unread notifications for a user.
     *
     * @param userId the user ID
     * @param isRead read status (false for unread)
     * @return count of unread notifications
     */
    Long countByUserIdAndIsRead(UUID userId, Boolean isRead);

    /**
     * Find notifications by user and type.
     *
     * @param userId the user ID
     * @param type   notification type
     * @return list of notifications
     */
    List<UserNotification> findByUserIdAndTypeOrderByCreatedAtDesc(
            UUID userId,
            UserNotification.NotificationType type);

    /**
     * Delete all read notifications for a user.
     *
     * @param userId the user ID
     * @param isRead read status (true for read)
     */
    void deleteByUserIdAndIsRead(UUID userId, Boolean isRead);

    /**
     * Find recent notifications (last N) for a user.
     *
     * @param userId the user ID
     * @param limit  maximum number of notifications
     * @return list of recent notifications
     */
    @Query("SELECT n FROM UserNotification n WHERE n.userId = :userId " +
            "ORDER BY n.createdAt DESC LIMIT :limit")
    List<UserNotification> findRecentByUserId(@Param("userId") UUID userId, @Param("limit") int limit);
}
