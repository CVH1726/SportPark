package com.sportpark.activity;

import com.sportpark.common.AuditedEntity;
import com.sportpark.common.SkillLevel;
import com.sportpark.group.SportGroup;
import com.sportpark.park.Park;
import com.sportpark.sport.Sport;
import com.sportpark.user.User;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.Instant;

@Getter
@Setter
@NoArgsConstructor
@Entity
@Table(name = "activities")
public class Activity extends AuditedEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 200)
    private String title;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "sport_id")
    private Sport sport;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "park_id")
    private Park park;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "organizer_id")
    private User organizer;

    /** Tên CLB/đơn vị hiển thị cạnh người tổ chức. */
    @Column(name = "organizer_label", length = 150)
    private String organizerLabel;

    /** Có giá trị nếu đây là hoạt động của một nhóm. */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "group_id")
    private SportGroup group;

    @Column(name = "meeting_point", length = 255)
    private String meetingPoint;

    @Column(name = "start_time", nullable = false)
    private Instant startTime;

    @Column(name = "end_time", nullable = false)
    private Instant endTime;

    /** Mô tả lịch lặp hiển thị cho người dùng, ví dụ "Thứ 3 & 5, 18:00 - 20:00". */
    @Column(name = "schedule_text", length = 150)
    private String scheduleText;

    @Column(name = "cost_amount", nullable = false)
    private int costAmount;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private SkillLevel level = SkillLevel.ALL_LEVELS;

    @Column(name = "max_participants", nullable = false)
    private int maxParticipants;

    @Column(name = "registration_open", nullable = false)
    private boolean registrationOpen = true;

    @Column(name = "equipment_note", length = 500)
    private String equipmentNote;

    @Column(columnDefinition = "text")
    private String description;

    @Column(name = "image_url", length = 500)
    private String imageUrl;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private ActivityStatus status = ActivityStatus.VISIBLE;
}
