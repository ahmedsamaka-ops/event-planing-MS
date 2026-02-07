package com.gestion.events.client.service;

import com.gestion.events.client.entity.UserNotification;
import com.gestion.events.client.entity.UserNotification.NotificationType;
import com.gestion.events.client.repository.UserNotificationRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

/**
 * Service for managing user notifications.
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class NotificationService {

    private final UserNotificationRepository notificationRepository;

    /**
     * Create and save a new notification.
     *
     * @param userId  user ID
     * @param title   notification title
     * @param message notification message
     * @param type    notification type
     * @return created notification
     */
    @Transactional
    public UserNotification createNotification(UUID userId, String title, String message, NotificationType type) {
        log.info("Creating notification for user {}: {}", userId, title);

        UserNotification notification = UserNotification.builder()
                .userId(userId)
                .title(title)
                .message(message)
                .type(type)
                .build();

        return notificationRepository.save(notification);
    }

    /**
     * Get all notifications for a user.
     *
     * @param userId user ID
     * @return list of notifications
     */
    public List<UserNotification> getUserNotifications(UUID userId) {
        return notificationRepository.findByUserIdOrderByCreatedAtDesc(userId);
    }

    /**
     * Get unread notifications for a user.
     *
     * @param userId user ID
     * @return list of unread notifications
     */
    public List<UserNotification> getUnreadNotifications(UUID userId) {
        return notificationRepository.findByUserIdAndIsReadOrderByCreatedAtDesc(userId, false);
    }

    /**
     * Get count of unread notifications.
     *
     * @param userId user ID
     * @return count of unread notifications
     */
    public Long getUnreadCount(UUID userId) {
        return notificationRepository.countByUserIdAndIsRead(userId, false);
    }

    /**
     * Mark a notification as read.
     *
     * @param notificationId notification ID
     */
    @Transactional
    public void markAsRead(UUID notificationId) {
        notificationRepository.findById(notificationId).ifPresent(notification -> {
            notification.markAsRead();
            notificationRepository.save(notification);
            log.info("Marked notification {} as read", notificationId);
        });
    }

    /**
     * Mark all notifications for a user as read.
     *
     * @param userId user ID
     */
    @Transactional
    public void markAllAsRead(UUID userId) {
        List<UserNotification> unreadNotifications = getUnreadNotifications(userId);
        unreadNotifications.forEach(UserNotification::markAsRead);
        notificationRepository.saveAll(unreadNotifications);
        log.info("Marked {} notifications as read for user {}", unreadNotifications.size(), userId);
    }

    /**
     * Delete a notification.
     *
     * @param notificationId notification ID
     */
    @Transactional
    public void deleteNotification(UUID notificationId) {
        notificationRepository.deleteById(notificationId);
        log.info("Deleted notification {}", notificationId);
    }

    /**
     * Delete all read notifications for a user.
     *
     * @param userId user ID
     */
    @Transactional
    public void deleteReadNotifications(UUID userId) {
        notificationRepository.deleteByUserIdAndIsRead(userId, true);
        log.info("Deleted read notifications for user {}", userId);
    }

    /**
     * Get recent notifications (last N) for a user.
     *
     * @param userId user ID
     * @param limit  maximum number of notifications
     * @return list of recent notifications
     */
    public List<UserNotification> getRecentNotifications(UUID userId, int limit) {
        return notificationRepository.findRecentByUserId(userId, limit);
    }

    /**
     * Send a reservation confirmation notification.
     *
     * @param userId        user ID
     * @param eventTitle    event title
     * @param reservationId reservation ID
     */
    public void sendReservationConfirmation(UUID userId, String eventTitle, UUID reservationId) {
        createNotification(
                userId,
                "Reservation Confirmed",
                String.format("Your reservation for '%s' has been confirmed. Reservation ID: %s",
                        eventTitle, reservationId),
                NotificationType.SUCCESS);
    }

    /**
     * Send a reservation cancellation notification.
     *
     * @param userId     user ID
     * @param eventTitle event title
     */
    public void sendReservationCancellation(UUID userId, String eventTitle) {
        createNotification(
                userId,
                "Reservation Cancelled",
                String.format("Your reservation for '%s' has been cancelled.", eventTitle),
                NotificationType.INFO);
    }

    /**
     * Send an event reminder notification.
     *
     * @param userId         user ID
     * @param eventTitle     event title
     * @param daysUntilEvent days until event
     */
    public void sendEventReminder(UUID userId, String eventTitle, int daysUntilEvent) {
        createNotification(
                userId,
                "Event Reminder",
                String.format("Reminder: '%s' is in %d days!", eventTitle, daysUntilEvent),
                NotificationType.INFO);
    }
}
