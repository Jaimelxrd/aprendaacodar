package mz.co.aprendaacodar.notification;

import mz.co.aprendaacodar.common.response.PageResponse;
import org.springframework.data.domain.Pageable;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/notifications")
@PreAuthorize("isAuthenticated()")
public class UserNotificationController {
    private final UserNotificationService service;
    public UserNotificationController(UserNotificationService service) { this.service = service; }
    @GetMapping("/me") public PageResponse<UserNotificationService.Response> mine(Authentication auth, Pageable pageable) {
        return service.mine((UUID) auth.getPrincipal(), pageable);
    }
    @GetMapping("/me/unread-count") public UserNotificationService.UnreadCount unreadCount(Authentication auth) {
        return service.unreadCount((UUID) auth.getPrincipal());
    }
    @PatchMapping("/{id}/read") public void markRead(Authentication auth, @PathVariable UUID id) {
        service.markRead((UUID) auth.getPrincipal(), id);
    }
    @PatchMapping("/me/read-all") public void markAllRead(Authentication auth) {
        service.markAllRead((UUID) auth.getPrincipal());
    }
}