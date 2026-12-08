package com.sportpark.auth;

import com.sportpark.common.web.ApiException;
import org.springframework.stereotype.Component;

import java.time.Duration;
import java.time.Instant;
import java.util.ArrayDeque;
import java.util.Deque;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Chặn dò mật khẩu: tối đa 5 lần sai / 15 phút cho mỗi email và 20 lần sai / 15 phút cho mỗi địa chỉ IP.
 * Đếm trong bộ nhớ (đủ cho một máy chủ; khi chạy nhiều máy chủ cần chuyển sang Redis hoặc CSDL).
 */
@Component
public class LoginAttemptService {

    private static final Duration WINDOW = Duration.ofMinutes(15);
    private static final int MAX_PER_EMAIL = 5;
    private static final int MAX_PER_IP = 20;
    private static final int PRUNE_THRESHOLD = 10_000;

    private final Map<String, Deque<Instant>> failures = new ConcurrentHashMap<>();

    public void checkAllowed(String email, String ip) {
        if (count("email:" + email) >= MAX_PER_EMAIL || count("ip:" + ip) >= MAX_PER_IP) {
            throw ApiException.tooManyRequests("Bạn đã đăng nhập sai quá nhiều lần. Vui lòng thử lại sau 15 phút.");
        }
    }

    public void recordFailure(String email, String ip) {
        add("email:" + email);
        add("ip:" + ip);
    }

    /** Đăng nhập đúng thì xóa bộ đếm của email (bộ đếm IP vẫn giữ để chống dò nhiều tài khoản). */
    public void recordSuccess(String email) {
        failures.remove("email:" + email);
    }

    private int count(String key) {
        Deque<Instant> deque = failures.get(key);
        if (deque == null) {
            return 0;
        }
        synchronized (deque) {
            evictExpired(deque);
            return deque.size();
        }
    }

    private void add(String key) {
        if (failures.size() > PRUNE_THRESHOLD) {
            prune();
        }
        Deque<Instant> deque = failures.computeIfAbsent(key, k -> new ArrayDeque<>());
        synchronized (deque) {
            deque.addLast(Instant.now());
        }
    }

    private void prune() {
        failures.entrySet().removeIf(entry -> {
            synchronized (entry.getValue()) {
                evictExpired(entry.getValue());
                return entry.getValue().isEmpty();
            }
        });
    }

    private void evictExpired(Deque<Instant> deque) {
        Instant cutoff = Instant.now().minus(WINDOW);
        while (!deque.isEmpty() && deque.peekFirst().isBefore(cutoff)) {
            deque.pollFirst();
        }
    }
}
