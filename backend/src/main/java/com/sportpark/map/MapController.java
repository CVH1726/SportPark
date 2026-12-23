package com.sportpark.map;

import com.sportpark.activity.ActivityFilter;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/** API công khai (không cần đăng nhập) cho trang bản đồ. Chỉ có GET. */
@RestController
@RequestMapping("/api/map")
public class MapController {

    private final MapService mapService;

    public MapController(MapService mapService) {
        this.mapService = mapService;
    }

    /** GET /api/map/markers: mọi hoạt động đang hiển thị có công viên đã có tọa độ. */
    @GetMapping("/markers")
    public MapMarkersResponse markers(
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
            @RequestParam(defaultValue = "false") boolean upcoming) {
        return mapService.markers(ActivityFilter.of(q, sport, park, district, level, minCost, maxCost,
                from, to, timeFrom, timeTo, minPeople, maxPeople, upcoming));
    }
}
