package com.sportpark.contact;

import com.sportpark.common.web.ApiException;
import org.springframework.stereotype.Component;

import java.time.Duration;
import java.time.Instant;
import java.util.ArrayDeque;
import java.util.Deque;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Chống gửi liên hệ hàng loạt (endpoint này không cần đăng nhập): tối đa 5 tin / 10 phút cho mỗi địa chỉ IP.
 * Đếm trong bộ nhớ (đủ cho một máy chủ; chạy nhiều máy chủ thì chuyển sang Redis hoặc CSDL).
 * Nếu đặt sau reverse proxy, cấu hình server.forward-headers-strategy để getRemoteAddr trả IP thật của người dùng.
 */
@Component
public class ContactRateLimiter {

    private static final Duration WINDOW = Duration.ofMinutes(10);
    private static final int MAX_PER_WINDOW = 5;
    private static final int PRUNE_THRESHOLD = 10_000;

    private final Map<String, Deque<Instant>> sends = new ConcurrentHashMap<>();

    /** Ghi nhận một lần gửi; ném 429 nếu IP đã gửi quá nhiều trong cửa sổ thời gian. */
    public void acquire(String ip) {
        if (sends.size() > PRUNE_THRESHOLD) {
            prune();
        }
        Deque<Instant> deque = sends.computeIfAbsent(ip, k -> new ArrayDeque<>());
        synchronized (deque) {
            evictExpired(deque);
            if (deque.size() >= MAX_PER_WINDOW) {
                throw ApiException.tooManyRequests("Bạn đã gửi quá nhiều liên hệ. Vui lòng thử lại sau ít phút.");
            }
            deque.addLast(Instant.now());
        }
    }

    private void prune() {
        sends.entrySet().removeIf(entry -> {
            synchronized (entry.getValue()) {
                evictExpired(entry.getValue());
                return entry.getValue().isEmpty();
            }
        });
    }

    private static void evictExpired(Deque<Instant> deque) {
        Instant cutoff = Instant.now().minus(WINDOW);
        while (!deque.isEmpty() && deque.peekFirst().isBefore(cutoff)) {
            deque.pollFirst();
        }
    }
}
