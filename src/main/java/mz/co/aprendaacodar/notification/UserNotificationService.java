package mz.co.aprendaacodar.notification;

import mz.co.aprendaacodar.common.enums.Enums.UserRole;
import mz.co.aprendaacodar.common.enums.Enums.UserStatus;
import mz.co.aprendaacodar.common.exception.ResourceNotFoundException;
import mz.co.aprendaacodar.common.response.PageResponse;
import mz.co.aprendaacodar.course.entity.Course;
import mz.co.aprendaacodar.user.entity.User;
import mz.co.aprendaacodar.user.repository.UserRepository;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

@Service
public class UserNotificationService {
    public record Response(UUID id, String type, String title, String message, String link, Instant createdAt, Instant readAt) {}
    public record UnreadCount(long count) {}
    private final UserNotificationRepository notifications;
    private final UserRepository users;

    public UserNotificationService(UserNotificationRepository notifications, UserRepository users) {
        this.notifications = notifications; this.users = users;
    }

    @Transactional
    public void notifyPublishedCourse(Course course) {
        List<User> students = users.findAllByRoleAndStatus(UserRole.STUDENT, UserStatus.ACTIVE);
        String message = "O curso " + course.getTitle() + " já está disponível para inscrição.";
        notifications.saveAll(students.stream().map(student -> new UserNotification(student, "COURSE_PUBLISHED",
                "Novo curso disponível", message, "/estudante/explorar")).toList());
    }

    @Transactional(readOnly = true)
    public PageResponse<Response> mine(UUID userId, Pageable pageable) {
        return PageResponse.from(notifications.findAllByUserIdOrderByCreatedAtDesc(userId, pageable), this::map);
    }

    @Transactional(readOnly = true)
    public UnreadCount unreadCount(UUID userId) { return new UnreadCount(notifications.countByUserIdAndReadAtIsNull(userId)); }

    @Transactional
    public void markRead(UUID userId, UUID notificationId) {
        UserNotification item = notifications.findById(notificationId).orElseThrow(() -> new ResourceNotFoundException("Notificação não encontrada."));
        if (!item.getUser().getId().equals(userId)) throw new ResourceNotFoundException("Notificação não encontrada.");
        item.markRead();
    }

    @Transactional
    public void markAllRead(UUID userId) { notifications.findAllByUserIdAndReadAtIsNull(userId).forEach(UserNotification::markRead); }

    private Response map(UserNotification item) {
        return new Response(item.getId(), item.getType(), item.getTitle(), item.getMessage(), item.getLink(), item.getCreatedAt(), item.getReadAt());
    }
}