package com.sportpark.activity;

import com.sportpark.common.web.PageResponse;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import com.sportpark.common.web.ApiException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/** Đọc hoạt động cho khách (chỉ VISIBLE). Chuyển sang DTO trong transaction vì open-in-view đang tắt. */
@Service
@Transactional(readOnly = true)
public class ActivityService {

    private final ActivityRepository activityRepository;
    private final ActivityRegistrationRepository registrationRepository;

    public ActivityService(ActivityRepository activityRepository,
                           ActivityRegistrationRepository registrationRepository) {
        this.activityRepository = activityRepository;
        this.registrationRepository = registrationRepository;
    }

    public PageResponse<ActivityDto> search(ActivityFilter filter, Pageable pageable) {
        Page<Activity> page = activityRepository.findAll(ActivitySpecifications.publicSearch(filter), pageable);
        Map<Long, Long> counts = approvedCounts(page.stream().map(Activity::getId).toList());
        return PageResponse.of(page.map(a -> ActivityDto.from(a, counts.getOrDefault(a.getId(), 0L))));
    }

    /** Hoạt động đã bị admin ẩn (HIDDEN) coi như không tồn tại; hoạt động đã hủy (CANCELLED) vẫn xem được chi tiết. */
    public ActivityDto get(Long id) {
        Activity activity = activityRepository.findWithDetailsById(id)
                .filter(a -> a.getStatus() != ActivityStatus.HIDDEN)
                .orElseThrow(() -> ApiException.notFound("Không tìm thấy hoạt động."));
        long approved = registrationRepository.countByActivityIdAndStatus(id, RegistrationStatus.APPROVED);
        return ActivityDto.from(activity, approved);
    }

    /** Số đăng ký APPROVED theo hoạt động, trong một truy vấn; hoạt động không có ai không xuất hiện trong map. */
    public Map<Long, Long> approvedCounts(Collection<Long> activityIds) {
        Map<Long, Long> counts = new HashMap<>();
        if (activityIds.isEmpty()) {
            return counts;
        }
        for (ActivityRegistrationRepository.ApprovedCount row : registrationRepository.countApprovedByActivityIds(activityIds)) {
            counts.put(row.getActivityId(), row.getTotal());
        }
        return counts;
    }
}
