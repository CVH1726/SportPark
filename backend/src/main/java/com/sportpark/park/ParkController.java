package com.sportpark.park;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/** API công khai (không cần đăng nhập) về công viên. Chỉ có GET; quyền được mở ở SecurityConfig. */
@RestController
@RequestMapping("/api/parks")
public class ParkController {

    private final ParkService parkService;

    public ParkController(ParkService parkService) {
        this.parkService = parkService;
    }

    /**
     * GET /api/parks?q=&sport=&district=&ward=&lat=&lng=&sort=
     * sport lặp được (?sport=cầu lông&sport=chạy bộ). lat/lng (cùng nhau) để nhận distanceKm và sort=distance.
     */
    @GetMapping
    public List<ParkDto> list(@RequestParam(required = false) String q,
                              @RequestParam(name = "sport", required = false) List<String> sports,
                              @RequestParam(required = false) String district,
                              @RequestParam(required = false) String ward,
                              @RequestParam(required = false) Double lat,
                              @RequestParam(required = false) Double lng,
                              @RequestParam(required = false) String sort) {
        return parkService.list(q, sports, district, ward, lat, lng, sort);
    }

    /** GET /api/parks/{slug}?lat=&lng= */
    @GetMapping("/{slug}")
    public ParkDto get(@PathVariable String slug,
                       @RequestParam(required = false) Double lat,
                       @RequestParam(required = false) Double lng) {
        return parkService.get(slug, lat, lng);
    }
}
