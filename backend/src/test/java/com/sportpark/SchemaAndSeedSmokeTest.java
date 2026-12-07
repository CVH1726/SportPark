package com.sportpark;

import com.sportpark.activity.ActivityRegistrationRepository;
import com.sportpark.activity.ActivityRepository;
import com.sportpark.activity.ActivityStatus;
import com.sportpark.activity.RegistrationStatus;
import com.sportpark.common.PublishStatus;
import com.sportpark.group.GroupMemberRepository;
import com.sportpark.group.MembershipStatus;
import com.sportpark.group.SportGroupRepository;
import com.sportpark.news.NewsRepository;
import com.sportpark.notification.NotificationRepository;
import com.sportpark.park.Park;
import com.sportpark.park.ParkRepository;
import com.sportpark.sport.SportRepository;
import com.sportpark.user.Role;
import com.sportpark.user.User;
import com.sportpark.user.UserRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.test.context.ActiveProfiles;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.time.Instant;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Chạy Flyway trên PostgreSQL thật (Testcontainers), để Hibernate kiểm tra schema khớp entity (ddl-auto=validate),
 * rồi nạp dữ liệu mẫu dev và đối chiếu với dữ liệu gốc của frontend. Cần Docker; không có Docker thì test được bỏ qua.
 */
@SpringBootTest
@ActiveProfiles("dev")
@Testcontainers(disabledWithoutDocker = true)
class SchemaAndSeedSmokeTest {

    @Container
    @ServiceConnection
    static PostgreSQLContainer<?> postgres = new PostgreSQLContainer<>("postgres:16-alpine");

    @Autowired UserRepository users;
    @Autowired SportRepository sports;
    @Autowired ParkRepository parks;
    @Autowired ActivityRepository activities;
    @Autowired ActivityRegistrationRepository registrations;
    @Autowired SportGroupRepository groups;
    @Autowired GroupMemberRepository groupMembers;
    @Autowired NewsRepository news;
    @Autowired NotificationRepository notifications;

    @Test
    void seedMatchesFrontendPrototypeData() {
        assertThat(sports.count()).isEqualTo(16);
        assertThat(parks.count()).isEqualTo(7);
        assertThat(parks.findByStatusOrderByNameAsc(PublishStatus.VISIBLE)).hasSize(5);
        assertThat(activities.count()).isEqualTo(34);
        assertThat(groups.count()).isEqualTo(9);
        assertThat(news.count()).isEqualTo(10);

        // Số người tham gia / thành viên được TÍNH từ bảng quan hệ và khớp số trong data.js
        assertThat(registrations.countByActivityIdAndStatus(1L, RegistrationStatus.APPROVED)).isEqualTo(8);
        assertThat(registrations.countByActivityIdAndStatus(2L, RegistrationStatus.APPROVED)).isEqualTo(19);
        assertThat(groupMembers.countByGroupIdAndStatus(2L, MembershipStatus.ACTIVE)).isEqualTo(120);
        assertThat(groupMembers.countByGroupIdAndStatus(9L, MembershipStatus.PENDING)).isEqualTo(4);
    }

    @Test
    void demoAccountsExist() {
        User admin = users.findByEmailIgnoreCase("ADMIN@sportpark.vn").orElseThrow();
        assertThat(admin.getRole()).isEqualTo(Role.ADMIN);
        assertThat(admin.getPasswordHash()).startsWith("$2");

        User demo = users.findByEmailIgnoreCase("haochuvan@example.com").orElseThrow();
        assertThat(groups.findByLeaderIdOrderByCreatedAtDesc(demo.getId())).hasSize(1);          // "Nhóm bạn đã tạo"
        assertThat(activities.findByOrganizerIdOrderByStartTimeDesc(demo.getId())).isNotEmpty();  // "Hoạt động bạn đã tạo"
        assertThat(notifications.countByUserIdAndReadAtIsNull(demo.getId())).isEqualTo(2);
    }

    @Test
    void groupActivitiesInNext7Days() {
        Instant now = Instant.now();
        var upcoming = activities.findByGroupIdAndStatusAndStartTimeBetweenOrderByStartTimeAsc(
                9L, ActivityStatus.VISIBLE, now, now.plus(Duration.ofDays(7)));
        assertThat(upcoming).hasSize(3); // 3 trong 4 hoạt động mẫu của nhóm nằm trong 7 ngày tới (hoạt động thứ 4 ở +12 ngày)
    }

    @Test
    @Transactional
    void collectionsAreMapped() {
        Park thongNhat = parks.findBySlug("thong-nhat").orElseThrow();
        assertThat(thongNhat.getFacilities()).hasSize(5);
        assertThat(thongNhat.getSports()).isNotEmpty();
    }
}
