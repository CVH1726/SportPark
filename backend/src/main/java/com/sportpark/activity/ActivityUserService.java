package com.sportpark.activity;

import com.sportpark.common.SkillLevel;
import com.sportpark.common.web.ApiException;
import com.sportpark.group.*;
import com.sportpark.notification.NotificationService;
import com.sportpark.park.Park;
import com.sportpark.park.ParkRepository;
import com.sportpark.sport.SportRepository;
import com.sportpark.user.User;
import com.sportpark.user.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.LocalDate;
import java.util.*;

/** Tạo, sửa, hủy, đăng ký và duyệt hoạt động. Mọi kiểm tra quyền nằm ở đây. */
@Service
@Transactional
public class ActivityUserService {

    public record Person(Long id, String name, String level, Instant at) {
    }

    public record Manage(List<Person> requests, List<Person> members) {
    }

    public record Created(ActivityDto activity, int pendingCount) {
    }

    public record Registered(ActivityDto activity, RegistrationStatus status) {
    }

    public record Mine(List<Created> created, List<Registered> registered) {
    }

    private final ActivityRepository activities;
    private final ActivityRegistrationRepository registrations;
    private final UserRepository users;
    private final SportRepository sports;
    private final ParkRepository parks;
    private final SportGroupRepository groups;
    private final GroupMemberRepository groupMembers;
    private final NotificationService notifications;

    public ActivityUserService(ActivityRepository activities, ActivityRegistrationRepository registrations,
                               UserRepository users, SportRepository sports, ParkRepository parks,
                               SportGroupRepository groups, GroupMemberRepository groupMembers,
                               NotificationService notifications) {
        this.activities = activities;
        this.registrations = registrations;
        this.users = users;
        this.sports = sports;
        this.parks = parks;
        this.groups = groups;
        this.groupMembers = groupMembers;
        this.notifications = notifications;
    }

    public ActivityDto create(Long userId, ActivityRequests.Create r) {
        User user = users.getReferenceById(userId);
        Activity a = new Activity();
        a.setOrganizer(user);
        a.setSport(sports.findByCode(r.sport())
                .orElseThrow(() -> ApiException.badRequest("Môn thể thao không tồn tại.")));
        Park park;
        if (r.groupId() != null) {
            SportGroup group = groups.findById(r.groupId())
                    .filter(g -> g.getStatus() == com.sportpark.common.PublishStatus.VISIBLE)
                    .orElseThrow(() -> ApiException.notFound("Không tìm thấy nhóm."));
            if (!group.getLeader().getId().equals(userId)) {
                throw ApiException.forbidden("Chỉ nhóm trưởng được tạo hoạt động của nhóm.");
            }
            a.setGroup(group);
            a.setOrganizerLabel(group.getName());
            park = r.park() == null ? group.getPark() : findPark(r.park());
        } else {
            park = findPark(r.park());
        }
        if (park == null) {
            throw ApiException.badRequest("Vui lòng chọn công viên.");
        }
        a.setPark(park);
        if (!r.endTime().isAfter(r.startTime())) {
            throw ApiException.badRequest("Giờ kết thúc phải sau giờ bắt đầu.");
        }
        Instant start = r.date().atTime(r.startTime()).atZone(ActivitySpecifications.ZONE).toInstant();
        if (!start.isAfter(Instant.now())) {
            throw ApiException.badRequest("Thời gian bắt đầu phải ở tương lai.");
        }
        a.setStartTime(start);
        a.setEndTime(r.date().atTime(r.endTime()).atZone(ActivitySpecifications.ZONE).toInstant());
        a.setScheduleText(weekday(r.date()) + ", " + r.startTime() + " - " + r.endTime());
        a.setTitle(r.title().trim());
        a.setMaxParticipants(r.maxParticipants());
        a.setCostAmount(r.costAmount());
        a.setLevel(r.level() == null ? SkillLevel.ALL_LEVELS : r.level());
        a.setDescription(r.description());
        a.setMeetingPoint(r.meetingPoint() == null || r.meetingPoint().isBlank()
                ? "Cổng chính " + park.getName() : r.meetingPoint().trim());
        activities.save(a);

        // Người tổ chức luôn là người tham gia đầu tiên
        ActivityRegistration own = new ActivityRegistration();
        own.setActivity(a);
        own.setUser(user);
        own.setStatus(RegistrationStatus.APPROVED);
        registrations.save(own);
        return ActivityDto.from(a, 1);
    }

    public ActivityDto update(Long userId, Long id, ActivityRequests.Update r) {
        Activity a = lock(id);
        requireManager(userId, a);
        long approved = approved(id);
        if (r.title() != null && !r.title().isBlank()) {
            a.setTitle(r.title().trim());
        }
        if (r.maxParticipants() != null) {
            if (r.maxParticipants() < approved) {
                throw ApiException.badRequest("Số người tối đa không được nhỏ hơn số người đã tham gia (" + approved + ").");
            }
            a.setMaxParticipants(r.maxParticipants());
        }
        if (r.costAmount() != null) {
            a.setCostAmount(r.costAmount());
        }
        if (r.level() != null) {
            a.setLevel(r.level());
        }
        if (r.description() != null) {
            a.setDescription(r.description().trim());
        }
        if (r.registrationOpen() != null) {
            a.setRegistrationOpen(r.registrationOpen());
        }
        return ActivityDto.from(a, approved);
    }

    /** "Xóa" = chuyển sang CANCELLED (không xóa dữ liệu) và báo cho người đã đăng ký. */
    public void cancel(Long userId, Long id) {
        Activity a = lock(id);
        requireManager(userId, a);
        a.setStatus(ActivityStatus.CANCELLED);
        for (RegistrationStatus status : List.of(RegistrationStatus.APPROVED, RegistrationStatus.PENDING)) {
            registrations.findByActivityIdAndStatusOrderByCreatedAtAsc(id, status).stream()
                    .filter(reg -> !reg.getUser().getId().equals(userId))
                    .forEach(reg -> notifications.send(reg.getUser(), "activity", "fa-calendar-xmark",
                            "Hoạt động đã bị hủy", "Hoạt động \"" + a.getTitle() + "\" đã bị người tổ chức hủy."));
        }
    }

    /** Đăng ký: thành viên nhóm được duyệt ngay với hoạt động của nhóm; còn lại chờ người tổ chức duyệt. */
    public RegistrationStatus register(Long userId, Long id) {
        Activity a = lock(id);
        if (a.getStatus() != ActivityStatus.VISIBLE) {
            throw ApiException.notFound("Không tìm thấy hoạt động.");
        }
        if (!a.getEndTime().isAfter(Instant.now())) {
            throw ApiException.conflict("Hoạt động đã kết thúc.");
        }
        if (!a.isRegistrationOpen()) {
            throw ApiException.conflict("Hoạt động đã đóng đăng ký.");
        }
        if (approved(id) >= a.getMaxParticipants()) {
            throw ApiException.conflict("Hoạt động đã đủ người.");
        }
        ActivityRegistration reg = registrations.findByActivityIdAndUserId(id, userId).orElse(null);
        if (reg == null) {
            reg = new ActivityRegistration();
            reg.setActivity(a);
            reg.setUser(users.getReferenceById(userId));
        } else if (reg.getStatus() == RegistrationStatus.REJECTED) {
            throw ApiException.conflict("Yêu cầu của bạn đã bị người tổ chức từ chối.");
        } else if (reg.getStatus() != RegistrationStatus.CANCELLED) {
            throw ApiException.conflict("Bạn đã đăng ký hoạt động này rồi.");
        }
        boolean member = a.getGroup() != null && groupMembers.findByGroupIdAndUserId(a.getGroup().getId(), userId)
                .filter(m -> m.getStatus() == MembershipStatus.ACTIVE).isPresent();
        reg.setStatus(member ? RegistrationStatus.APPROVED : RegistrationStatus.PENDING);
        registrations.save(reg);
        if (!member) {
            notifications.send(a.getOrganizer(), "activity", "fa-user-plus", "Yêu cầu tham gia mới",
                    reg.getUser().getFullName() + " muốn tham gia \"" + a.getTitle() + "\".");
        }
        return reg.getStatus();
    }

    public void unregister(Long userId, Long id) {
        Activity a = lock(id);
        if (a.getOrganizer().getId().equals(userId)) {
            throw ApiException.conflict("Người tổ chức không thể hủy đăng ký; hãy hủy hoạt động.");
        }
        ActivityRegistration reg = registrations.findByActivityIdAndUserId(id, userId)
                .filter(x -> x.getStatus() == RegistrationStatus.APPROVED || x.getStatus() == RegistrationStatus.PENDING)
                .orElseThrow(() -> ApiException.notFound("Bạn chưa đăng ký hoạt động này."));
        if (!a.getEndTime().isAfter(Instant.now())) {
            throw ApiException.conflict("Hoạt động đã kết thúc.");
        }
        reg.setStatus(RegistrationStatus.CANCELLED);
    }

    @Transactional(readOnly = true)
    public Manage manage(Long userId, Long id) {
        Activity a = activities.findById(id).orElseThrow(() -> ApiException.notFound("Không tìm thấy hoạt động."));
        requireManager(userId, a);
        return new Manage(people(a, RegistrationStatus.PENDING), people(a, RegistrationStatus.APPROVED));
    }

    public void decide(Long userId, Long id, ActivityRequests.Decision d) {
        Activity a = lock(id);
        requireManager(userId, a);
        long approved = approved(id);
        Set<Long> ids = new HashSet<>(d.ids());
        for (ActivityRegistration reg : registrations.findByActivityIdAndStatusOrderByCreatedAtAsc(id, RegistrationStatus.PENDING)) {
            if (!ids.contains(reg.getId())) {
                continue;
            }
            if (d.approve()) {
                if (approved >= a.getMaxParticipants()) {
                    throw ApiException.conflict("Không đủ chỗ cho số người được chọn. Hãy tăng số người tối đa.");
                }
                approved++;
                reg.setStatus(RegistrationStatus.APPROVED);
            } else {
                reg.setStatus(RegistrationStatus.REJECTED);
            }
            notifications.send(reg.getUser(), "activity", d.approve() ? "fa-circle-check" : "fa-circle-xmark",
                    d.approve() ? "Yêu cầu được chấp nhận" : "Yêu cầu bị từ chối",
                    "Yêu cầu tham gia \"" + a.getTitle() + "\" đã " + (d.approve() ? "được chấp nhận." : "bị từ chối."));
        }
    }

    public void remove(Long userId, Long id, ActivityRequests.Removal r) {
        Activity a = lock(id);
        requireManager(userId, a);
        Set<Long> ids = new HashSet<>(r.ids());
        for (ActivityRegistration reg : registrations.findByActivityIdAndStatusOrderByCreatedAtAsc(id, RegistrationStatus.APPROVED)) {
            if (ids.contains(reg.getId()) && !reg.getUser().getId().equals(a.getOrganizer().getId())) {
                reg.setStatus(RegistrationStatus.REJECTED);
                notifications.send(reg.getUser(), "activity", "fa-user-minus", "Bạn đã bị loại khỏi hoạt động",
                        "Người tổ chức đã loại bạn khỏi \"" + a.getTitle() + "\".");
            }
        }
    }

    @Transactional(readOnly = true)
    public Mine mine(Long userId) {
        List<Created> created = activities.findByOrganizerIdOrderByStartTimeDesc(userId).stream()
                .filter(a -> a.getStatus() == ActivityStatus.VISIBLE)
                .map(a -> new Created(ActivityDto.from(a, approved(a.getId())),
                        (int) registrations.countByActivityIdAndStatus(a.getId(), RegistrationStatus.PENDING)))
                .toList();
        // Chỉ các hoạt động sắp tới / đang diễn ra; lịch sử nằm ở /api/me/stats
        List<Registered> registered = registrations.findByUserIdOrderByCreatedAtDesc(userId).stream()
                .filter(r -> r.getStatus() == RegistrationStatus.APPROVED || r.getStatus() == RegistrationStatus.PENDING)
                .filter(r -> !r.getActivity().getOrganizer().getId().equals(userId))
                .filter(r -> r.getActivity().getStatus() == ActivityStatus.VISIBLE
                        && r.getActivity().getEndTime().isAfter(Instant.now()))
                .map(r -> new Registered(ActivityDto.from(r.getActivity(), approved(r.getActivity().getId())), r.getStatus()))
                .toList();
        return new Mine(created, registered);
    }

    private List<Person> people(Activity a, RegistrationStatus status) {
        return registrations.findByActivityIdAndStatusOrderByCreatedAtAsc(a.getId(), status).stream()
                .filter(r -> !r.getUser().getId().equals(a.getOrganizer().getId()))
                .map(r -> new Person(r.getId(), r.getUser().getFullName(),
                        com.sportpark.common.Labels.level(r.getUser().getSkillLevel()), r.getCreatedAt()))
                .toList();
    }

    private Park findPark(String slug) {
        if (slug == null) {
            return null;
        }
        return parks.findBySlug(slug)
                .filter(p -> p.getStatus() == com.sportpark.common.PublishStatus.VISIBLE)
                .orElseThrow(() -> ApiException.badRequest("Công viên không tồn tại."));
    }

    private Activity lock(Long id) {
        return activities.lockById(id)
                .filter(a -> a.getStatus() != ActivityStatus.HIDDEN)
                .orElseThrow(() -> ApiException.notFound("Không tìm thấy hoạt động."));
    }

    private long approved(Long id) {
        return registrations.countByActivityIdAndStatus(id, RegistrationStatus.APPROVED);
    }

    /** Người tổ chức, hoặc nhóm trưởng nếu là hoạt động của nhóm. */
    private void requireManager(Long userId, Activity a) {
        boolean leader = a.getGroup() != null && a.getGroup().getLeader().getId().equals(userId);
        if (!leader && !a.getOrganizer().getId().equals(userId)) {
            throw ApiException.forbidden("Bạn không quản lý hoạt động này.");
        }
    }

    private static String weekday(LocalDate date) {
        int day = date.getDayOfWeek().getValue();
        return day == 7 ? "Chủ nhật" : "Thứ " + (day + 1);
    }
}
