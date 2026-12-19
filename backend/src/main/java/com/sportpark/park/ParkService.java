package com.sportpark.park;

import com.sportpark.common.PublishStatus;
import com.sportpark.common.web.ApiException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/** Đọc công viên cho khách (chỉ VISIBLE). Chuyển sang DTO trong transaction vì open-in-view đang tắt. */
@Service
@Transactional(readOnly = true)
public class ParkService {

    private final ParkRepository parkRepository;

    public ParkService(ParkRepository parkRepository) {
        this.parkRepository = parkRepository;
    }

    public List<ParkDto> list() {
        return parkRepository.findByStatusOrderByNameAsc(PublishStatus.VISIBLE).stream()
                .map(ParkDto::from)
                .toList();
    }

    public ParkDto get(String slug) {
        return parkRepository.findBySlugAndStatus(slug, PublishStatus.VISIBLE)
                .map(ParkDto::from)
                .orElseThrow(() -> ApiException.notFound("Không tìm thấy công viên."));
    }
}
