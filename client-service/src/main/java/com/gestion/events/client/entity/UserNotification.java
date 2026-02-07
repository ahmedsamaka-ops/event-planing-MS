package com.gestion.events.client.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.util.UUID;

/**
 * Entity representing user notifications.
 * Stores notifications sent to users about events, reservations, and system
 * updates.
 */
@Entity
@Table(name = "user_notifications", indexes = {
        @Index(name = "idx_notifications_user_id", columnList = "user_id"),
        @Index(name = "idx_notifications_is_read", columnList = "is_read"),
        @Index(name = "idx_notifications_created_at", columnList = "created_at"),
        @Index(name = "idx_notifications_user_unread", columnList = "user_id, is_read, created_at")
})
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UserNotification {

    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    private UUID id;

    /**
     * ID of the user who receives this notification.
     * References user in auth-service (cross-database reference, no FK).
     */
    @Column(name = "user_id", nullable = false)
    private UUID userId;

    /**
     * Notification title (short summary).
     */
    @Column(nullable = false, length = 255)
    private String title;

    /**
     * Detailed notification message.
     */
    @Column(columnDefinition = "TEXT", nullable = false)
    private String message;

    /**
     * Type of notification (INFO, WARNING, SUCCESS, ERROR).
     */
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 50)
    private NotificationType type;

    /**
     * Whether the notification has been read by the user.
     */
    @Column(name = "is_read")
    @Builder.Default
    private Boolean isRead = false;

    /**
     * Timestamp when the notification was created.
     */
    @Column(name = "created_at")
    @Builder.Default
    private Instant createdAt = Instant.now();

    /**
     * Timestamp when the notification was marked as read.
     */
    @Column(name = "read_at")
    private Instant readAt;

    /**
     * Mark this notification as read.
     */
    public void markAsRead() {
        this.isRead = true;
        this.readAt = Instant.now();
    }

    /**
     * Notification type enumeration.
     */
    public enum NotificationType {
        INFO,
        WARNING,
        SUCCESS,
        ERROR
    }
}
