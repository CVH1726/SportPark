package com.sportpark.map;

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
    public List<MapMarkerDto> markers() {
        return mapService.markers();
    }
}
