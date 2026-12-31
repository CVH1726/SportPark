package com.sportpark.park;

import com.sportpark.common.PublishStatus;
import com.sportpark.common.web.QueryParams;
import com.sportpark.sport.Sport;
import jakarta.persistence.criteria.Join;
import jakarta.persistence.criteria.Predicate;
import org.springframework.data.jpa.domain.Specification;

import java.util.ArrayList;
import java.util.List;

/** Điều kiện lọc công viên cho khách: chỉ công viên VISIBLE, cộng các bộ lọc tùy chọn. */
final class ParkSpecifications {

    private ParkSpecifications() {
    }

    static Specification<Park> publicSearch(String keyword, List<String> sportCodes, String ward) {
        return (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();
            predicates.add(cb.equal(root.get("status"), PublishStatus.VISIBLE));

            if (keyword != null) {
                String pattern = QueryParams.likePattern(keyword);
                predicates.add(cb.or(
                        cb.like(QueryParams.unaccent(cb, root.<String>get("name")), pattern, '\\'),
                        cb.like(QueryParams.unaccent(cb, root.<String>get("address")), pattern, '\\'),
                        cb.like(QueryParams.unaccent(cb, root.<String>get("ward")), pattern, '\\'),
                        cb.like(QueryParams.unaccent(cb, root.<String>get("description")), pattern, '\\')));
            }
            if (ward != null) {
                predicates.add(cb.equal(cb.lower(root.<String>get("ward")), ward.toLowerCase()));
            }
            if (!sportCodes.isEmpty()) {
                // Công viên có ÍT NHẤT MỘT trong các môn được chọn
                Join<Park, Sport> sport = root.join("sports");
                predicates.add(sport.<String>get("code").in(sportCodes));
                query.distinct(true);
            }
            return cb.and(predicates.toArray(Predicate[]::new));
        };
    }
}
