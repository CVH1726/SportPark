package com.sportpark.notification;

import com.sportpark.common.web.ApiException;
import com.sportpark.user.User;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;

/** Tạo và đọc thông báo. Người dùng chỉ thấy và sửa được thông báo của chính mình. */
@Service
@Transactional
public class NotificationService {

    public record Item(Long id, String title, String message, String icon, String category,
                       boolean unread, Instant createdAt) {
    }

    private final NotificationRepository repository;

    public NotificationService(NotificationRepository repository) {
        this.repository = repository;
    }

    public void send(User user, String category, String icon, String title, String message) {
        Notification n = new Notification();
        n.setUser(user);
        n.setCategory(category);
        n.setIcon(icon);
        n.setTitle(title.length() > 200 ? title.substring(0, 200) : title);
        n.setMessage(message);
        repository.save(n);
    }

    @Transactional(readOnly = true)
    public List<Item> list(Long userId) {
        return repository.findByUserIdOrderByCreatedAtDesc(userId).stream()
                .limit(30)
                .map(n -> new Item(n.getId(), n.getTitle(), n.getMessage(), n.getIcon(), n.getCategory(),
                        !n.isRead(), n.getCreatedAt()))
                .toList();
    }

    public void markRead(Long userId, Long id) {
        Notification n = repository.findById(id)
                .filter(x -> x.getUser().getId().equals(userId))
                .orElseThrow(() -> ApiException.notFound("Không tìm thấy thông báo."));
        if (!n.isRead()) {
            n.setReadAt(Instant.now());
        }
    }

    public void markAllRead(Long userId) {
        Instant now = Instant.now();
        repository.findByUserIdOrderByCreatedAtDesc(userId).stream()
                .filter(n -> !n.isRead())
                .forEach(n -> n.setReadAt(now));
    }
}
