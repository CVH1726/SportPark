package com.sportpark.activity;

import com.sportpark.common.web.PageResponse;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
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

    /**
     * GET /api/activities
     * Lọc: q, sport (lặp được), park (slug, lặp được), district, level, minCost, maxCost, from, to (yyyy-MM-dd),
     * timeFrom, timeTo (HH:mm), minPeople, maxPeople, upcoming (true: chỉ hoạt động chưa kết thúc).
     * Sắp xếp: sort = startTime (mặc định) | cost | title | maxParticipants, order = asc (mặc định) | desc.
     * Phân trang: page (từ 0), size (mặc định 12, tối đa 100).
     */
    @GetMapping
    public PageResponse<ActivityDto> list(@RequestParam(required = false) String q,
                                          @RequestParam(name = "sport", required = false) List<String> sports,
                                          @RequestParam(name = "park", required = false) List<String> parks,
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
                                          @RequestParam(required = false) String sort,
                                          @RequestParam(required = false) String order,
                                          @RequestParam(required = false) Integer page,
                                          @RequestParam(required = false) Integer size) {
        ActivityFilter filter = ActivityFilter.of(q, sports, parks, district, level, minCost, maxCost,
                from, to, timeFrom, timeTo, minPeople, maxPeople, upcoming);
        return activityService.search(filter, sort, order, page, size);
    }

    /** GET /api/activities/{id} */
    @GetMapping("/{id}")
    public ActivityDto get(@PathVariable Long id) {
        return activityService.get(id);
    }
}
