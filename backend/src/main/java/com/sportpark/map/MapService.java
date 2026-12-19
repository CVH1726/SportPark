package com.sportpark.map;

import com.sportpark.activity.Activity;
import com.sportpark.activity.ActivityFilter;
import com.sportpark.activity.ActivityRepository;
import com.sportpark.activity.ActivityService;
import com.sportpark.activity.ActivitySpecifications;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Map;

/** Dựng marker bản đồ từ hoạt động công khai + tọa độ công viên (dùng chung bộ lọc với danh sách hoạt động). */
@Service
@Transactional(readOnly = true)
public class MapService {

    /** Giới hạn an toàn cho một lần gọi; dữ liệu hiện tại (~50 hoạt động) còn xa mức này. */
    static final int MAX_MARKERS = 500;

    private final ActivityRepository activityRepository;
    private final ActivityService activityService;

    public MapService(ActivityRepository activityRepository, ActivityService activityService) {
        this.activityRepository = activityRepository;
        this.activityService = activityService;
    }

    public MapMarkersResponse markers(ActivityFilter filter) {
        Specification<Activity> spec = ActivitySpecifications.publicSearch(filter)
                .and(ActivitySpecifications.parkHasCoordinates());
        Page<Activity> page = activityRepository.findAll(spec,
                PageRequest.of(0, MAX_MARKERS, Sort.by("startTime").and(Sort.by("id"))));

        Map<Long, Long> counts = activityService.approvedCounts(page.getContent().stream().map(Activity::getId).toList());
        var markers = page.getContent().stream()
                .map(a -> MapMarkerDto.from(a, counts.getOrDefault(a.getId(), 0L)))
                .toList();
        return new MapMarkersResponse(markers, page.getTotalElements(), page.getTotalElements() > markers.size());
    }
}
