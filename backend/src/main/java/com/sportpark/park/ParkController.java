package com.sportpark.park;

import com.sportpark.common.web.QueryParams;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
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

    /** GET /api/parks: toàn bộ công viên đang hiển thị, xếp theo tên. */
    @GetMapping
    public List<ParkDto> list(@RequestParam(required = false) String q,
                              @RequestParam(required = false) List<String> sport,
                              @RequestParam(required = false) String district,
                              @RequestParam(required = false) String ward,
                              @RequestParam(required = false) Double lat,
                              @RequestParam(required = false) Double lng,
                              @RequestParam(defaultValue = "name") String sort) {
        return parkService.list(QueryParams.text(q), QueryParams.list(sport), QueryParams.text(district),
                QueryParams.text(ward), lat, lng, sort);
    }

    /** GET /api/parks/{slug} */
    @GetMapping("/{slug}")
    public ParkDto get(@PathVariable String slug) {
        return parkService.get(slug);
    }
}
