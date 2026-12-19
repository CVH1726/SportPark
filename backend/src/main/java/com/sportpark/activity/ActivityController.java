package com.sportpark.activity;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * API công khai (không cần đăng nhập) về hoạt động. Chỉ có GET; quyền được mở ở SecurityConfig cho đúng hai
 * đường dẫn /api/activities và /api/activities/{id}. Các đường dẫn con sau này (đăng ký, duyệt...) mặc định yêu cầu đăng nhập.
 */
@RestController
@RequestMapping("/api/activities")
public class ActivityController {

    private final ActivityService activityService;

    public ActivityController(ActivityService activityService) {
        this.activityService = activityService;
    }

    /** GET /api/activities: toàn bộ hoạt động đang hiển thị, xếp theo thời gian bắt đầu. */
    @GetMapping
    public List<ActivityDto> list() {
        return activityService.list();
    }

    /** GET /api/activities/{id} */
    @GetMapping("/{id}")
    public ActivityDto get(@PathVariable Long id) {
        return activityService.get(id);
    }
}
