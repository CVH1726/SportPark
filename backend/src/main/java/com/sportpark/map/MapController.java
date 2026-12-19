package com.sportpark.map;

import com.sportpark.activity.ActivityFilter;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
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

    /**
     * GET /api/map/markers
     * Cùng bộ lọc với GET /api/activities (q, sport, park, district, level, minCost, maxCost, from, to,
     * timeFrom, timeTo, minPeople, maxPeople, upcoming) nhưng không phân trang; công viên chưa có tọa độ bị bỏ qua.
     */
    @GetMapping("/markers")
    public MapMarkersResponse markers(@RequestParam(required = false) String q,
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
                                      @RequestParam(defaultValue = "false") boolean upcoming) {
        ActivityFilter filter = ActivityFilter.of(q, sports, parks, district, level, minCost, maxCost,
                from, to, timeFrom, timeTo, minPeople, maxPeople, upcoming);
        return mapService.markers(filter);
    }
}
