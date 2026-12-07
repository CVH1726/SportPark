package com.sportpark.group;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface GroupAnnouncementRepository extends JpaRepository<GroupAnnouncement, Long> {

    List<GroupAnnouncement> findByGroupIdOrderByPinnedDescCreatedAtDesc(Long groupId);
}
