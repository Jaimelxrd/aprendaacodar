package mz.co.aprendaacodar.notification;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import mz.co.aprendaacodar.common.entity.BaseEntity;
import mz.co.aprendaacodar.user.entity.User;
import java.time.Instant;

@Entity
@Table(name = "user_notifications")
public class UserNotification extends BaseEntity {
    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;
    @Column(nullable = false, length = 40)
    private String type;
    @Column(nullable = false, length = 180)
    private String title;
    @Column(nullable = false, length = 500)
    private String message;
    @Column(length = 500)
    private String link;
    @Column(name = "read_at")
    private Instant readAt;
    protected UserNotification() {}
    public UserNotification(User user, String type, String title, String message, String link) {
        this.user = user; this.type = type; this.title = title; this.message = message; this.link = link;
    }
    public User getUser() { return user; }
    public String getType() { return type; }
    public String getTitle() { return title; }
    public String getMessage() { return message; }
    public String getLink() { return link; }
    public Instant getReadAt() { return readAt; }
    public void markRead() { if (readAt == null) readAt = Instant.now(); }
}