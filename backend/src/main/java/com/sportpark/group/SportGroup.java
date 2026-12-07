package com.sportpark.group;

import com.sportpark.common.AuditedEntity;
import com.sportpark.common.PublishStatus;
import com.sportpark.park.Park;
import com.sportpark.sport.Sport;
import com.sportpark.user.User;
import jakarta.persistence.CollectionTable;
import jakarta.persistence.Column;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OrderColumn;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/** Nhóm / câu lạc bộ thể thao (bảng sport_groups vì "groups" là từ khóa SQL). */
@Getter
@Setter
@NoArgsConstructor
@Entity
@Table(name = "sport_groups")
public class SportGroup extends AuditedEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 150)
    private String name;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "sport_id")
    private Sport sport;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "park_id")
    private Park park;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "leader_id")
    private User leader;

    @Enumerated(EnumType.STRING)
    @Column(name = "join_policy", nullable = false, length = 20)
    private JoinPolicy joinPolicy = JoinPolicy.OPEN;

    @Column(name = "schedule_text", length = 150)
    private String scheduleText;

    @Column(columnDefinition = "text")
    private String description;

    @Column(name = "level_text", length = 80)
    private String levelText;

    @Column(name = "fee_text", length = 150)
    private String feeText;

    @Column(name = "meeting_point", length = 255)
    private String meetingPoint;

    @Column(name = "founded_on")
    private LocalDate foundedOn;

    @Column(name = "max_members")
    private Integer maxMembers;

    @Column(nullable = false)
    private boolean recruiting = true;

    @Column(name = "image_url", length = 500)
    private String imageUrl;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private PublishStatus status = PublishStatus.VISIBLE;

    @ElementCollection
    @CollectionTable(name = "group_highlights", joinColumns = @JoinColumn(name = "group_id"))
    @OrderColumn(name = "sort_order")
    @Column(name = "content", nullable = false, length = 500)
    private List<String> highlights = new ArrayList<>();

    @ElementCollection
    @CollectionTable(name = "group_rules", joinColumns = @JoinColumn(name = "group_id"))
    @OrderColumn(name = "sort_order")
    @Column(name = "content", nullable = false, length = 500)
    private List<String> rules = new ArrayList<>();
}
