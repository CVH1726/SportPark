package com.sportpark.park;

import com.sportpark.common.AuditedEntity;
import com.sportpark.common.PublishStatus;
import com.sportpark.sport.Sport;
import jakarta.persistence.CollectionTable;
import jakarta.persistence.Column;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.JoinTable;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.OrderColumn;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

@Getter
@Setter
@NoArgsConstructor
@Entity
@Table(name = "parks")
public class Park extends AuditedEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 100)
    private String slug;

    @Column(nullable = false, length = 150)
    private String name;

    @Column(length = 100)
    private String district;

    @Column(length = 100)
    private String ward;

    @Column(length = 255)
    private String address;

    @Column(name = "open_hours", length = 100)
    private String openHours;

    @Column(name = "area_size", length = 60)
    private String areaSize;

    @Enumerated(EnumType.STRING)
    @Column(name = "crowd_level", length = 20)
    private CrowdLevel crowdLevel;

    @Column(precision = 2, scale = 1)
    private BigDecimal rating;

    @Column(columnDefinition = "text")
    private String description;

    @Column(name = "image_url", length = 500)
    private String imageUrl;

    private Double latitude;

    private Double longitude;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private PublishStatus status = PublishStatus.VISIBLE;

    @ManyToMany
    @JoinTable(name = "park_sports",
            joinColumns = @JoinColumn(name = "park_id"),
            inverseJoinColumns = @JoinColumn(name = "sport_id"))
    private Set<Sport> sports = new LinkedHashSet<>();

    @ElementCollection
    @CollectionTable(name = "park_facilities", joinColumns = @JoinColumn(name = "park_id"))
    @OrderColumn(name = "sort_order")
    @Column(name = "content", nullable = false, length = 500)
    private List<String> facilities = new ArrayList<>();
}
