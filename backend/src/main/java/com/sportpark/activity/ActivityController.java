package com.sportpark.activity;

import com.sportpark.common.web.ApiException;
import com.sportpark.common.web.PageResponse;
import com.sportpark.common.web.QueryParams;
import org.springframework.data.domain.Sort;
import org.springframework.web.bind.annotation.RequestParam;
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

    /** GET /api/activities: lọc và phân trang. */
    @GetMapping
    public PageResponse<ActivityDto> list(
            @RequestParam(required = false) String q,
            @RequestParam(required = false) List<String> sport,
            @RequestParam(required = false) List<String> park,
            @RequestParam(required = false) String district,
            @RequestParam(required = false) String level,
            @RequestParam(required = false) Integer minCost,
            @RequestParam(required = false) Integer maxCost,
            @RequestParam(required = false) String from,
            @RequestParam(required = false) String to,
            @RequestParam(required = false) String timeFrom,
            @RequestParam(required = false) String timeTo,
            @RequestParam(required = false) Integer minPeople,
            @RequestParam(required = false) Integer maxPeople,
            @RequestParam(defaultValue = "false") boolean upcoming,
            @RequestParam(defaultValue = "startTime") String sort,
            @RequestParam(required = false) String order,
            @RequestParam(required = false) Integer page,
            @RequestParam(required = false) Integer size) {
        ActivityFilter filter = ActivityFilter.of(q, sport, park, district, level, minCost, maxCost,
                from, to, timeFrom, timeTo, minPeople, maxPeople, upcoming);
        String property = switch (sort) {
            case "startTime" -> "startTime";
            case "cost" -> "costAmount";
            case "title" -> "title";
            case "maxParticipants" -> "maxParticipants";
            default -> throw ApiException.badRequest("Tham số 'sort' không hợp lệ.");
        };
        Sort by = Sort.by(QueryParams.direction(order), property).and(Sort.by("id"));
        return activityService.search(filter, QueryParams.page(page, size, by));
    }

    /** GET /api/activities/{id} */
    @GetMapping("/{id}")
    public ActivityDto get(@PathVariable Long id) {
        return activityService.get(id);
    }
}
