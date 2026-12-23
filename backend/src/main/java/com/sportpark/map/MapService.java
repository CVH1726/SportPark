package com.sportpark.map;

import com.sportpark.activity.Activity;
import com.sportpark.activity.ActivityRepository;
import com.sportpark.activity.ActivityService;
import com.sportpark.activity.ActivityFilter;
import com.sportpark.activity.ActivitySpecifications;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;

/** Dựng marker bản đồ từ hoạt động công khai + tọa độ công viên của hoạt động đó. */
@Service
@Transactional(readOnly = true)
public class MapService {

    private final ActivityRepository activityRepository;
    private final ActivityService activityService;

    public MapService(ActivityRepository activityRepository, ActivityService activityService) {
        this.activityRepository = activityRepository;
        this.activityService = activityService;
    }

    private static final int MAX_MARKERS = 500;

    public MapMarkersResponse markers(ActivityFilter filter) {
        Page<Activity> page = activityRepository.findAll(
                ActivitySpecifications.publicSearch(filter).and(ActivitySpecifications.parkHasCoordinates()),
                PageRequest.of(0, MAX_MARKERS, Sort.by("startTime", "id")));
        Map<Long, Long> counts = activityService.approvedCounts(page.stream().map(Activity::getId).toList());
        List<MapMarkerDto> markers = page.stream()
                .map(a -> MapMarkerDto.from(a, counts.getOrDefault(a.getId(), 0L)))
                .toList();
        return new MapMarkersResponse(markers, page.getTotalElements(), page.getTotalElements() > MAX_MARKERS);
    }
}
