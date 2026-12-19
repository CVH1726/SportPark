package com.sportpark.map;

import com.sportpark.activity.Activity;
import com.sportpark.activity.ActivityRepository;
import com.sportpark.activity.ActivityService;
import com.sportpark.activity.ActivityStatus;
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

    public List<MapMarkerDto> markers() {
        List<Activity> activities = activityRepository
                .findByStatusAndParkLatitudeIsNotNullAndParkLongitudeIsNotNullOrderByStartTimeAscIdAsc(ActivityStatus.VISIBLE);
        Map<Long, Long> counts = activityService.approvedCounts(activities.stream().map(Activity::getId).toList());
        return activities.stream()
                .map(a -> MapMarkerDto.from(a, counts.getOrDefault(a.getId(), 0L)))
                .toList();
    }
}
