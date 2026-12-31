package com.sportpark.group;

import com.sportpark.common.web.QueryParams;
import com.sportpark.activity.*;
import com.sportpark.common.PublishStatus;
import com.sportpark.common.web.ApiException;
import com.sportpark.notification.NotificationService;
import com.sportpark.park.Park;
import com.sportpark.park.ParkRepository;
import com.sportpark.sport.SportDto;
import com.sportpark.sport.SportRepository;
import com.sportpark.user.User;
import com.sportpark.user.UserRepository;
import jakarta.validation.constraints.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.time.Instant;
import java.time.LocalDate;
import java.util.*;

/** Nhóm: xem công khai, tạo, gia nhập, và quản lý (chỉ nhóm trưởng). */
@Service
@Transactional
public class GroupService {

    private static final int MAX_DEPUTIES = 3;

    public record Save(
            @NotBlank(message = "Vui lòng nhập tên nhóm.") @Size(max = 150) String name,
            @NotBlank(message = "Vui lòng chọn môn thể thao.") String sport,
            @NotBlank(message = "Vui lòng chọn công viên.") String park,
            @NotNull JoinPolicy joinPolicy,
            @Size(max = 150) String schedule,
            @NotBlank(message = "Vui lòng nhập mô tả.") @Size(max = 2000) String description,
            @Min(2) @Max(500) Integer maxMembers) {
    }

    public record Announce(@NotBlank @Size(max = 200) String title, @NotBlank @Size(max = 2000) String body,
                           boolean pinned) {
    }

    public record Card(Long id, String name, SportDto sport, String parkSlug, String parkName, JoinPolicy joinPolicy,
                       long members, Integer maxMembers, boolean recruiting, String schedule, String description,
                       String imageUrl, String leaderName, LocalDate foundedOn, String level, String fee,
                       String meetingPoint) {
    }

    public record Detail(Card group, List<String> highlights, List<String> rules, List<String> memberPreview,
                         List<ActivityDto> activities) {
    }

    public record Member(Long id, String name, String level, GroupRole role, Instant joinedAt) {
    }

    public record Announcement(Long id, String title, String body, boolean pinned, Instant createdAt) {
    }

    public record GroupActivity(ActivityDto activity, RegistrationStatus myStatus) {
    }

    public record Workspace(Card group, GroupRole myRole, List<Member> members, List<Member> requests,
                            List<Announcement> announcements, List<GroupActivity> activities) {
    }

    public record Membership(Card group, MembershipStatus status) {
    }

    public record Mine(List<Card> created, List<Membership> joined) {
    }

    private final SportGroupRepository groups;
    private final GroupMemberRepository members;
    private final GroupAnnouncementRepository announcements;
    private final ActivityRepository activities;
    private final ActivityRegistrationRepository registrations;
    private final UserRepository users;
    private final SportRepository sports;
    private final ParkRepository parks;
    private final NotificationService notifications;

    public GroupService(SportGroupRepository groups, GroupMemberRepository members,
                        GroupAnnouncementRepository announcements, ActivityRepository activities,
                        ActivityRegistrationRepository registrations, UserRepository users,
                        SportRepository sports, ParkRepository parks, NotificationService notifications) {
        this.groups = groups;
        this.members = members;
        this.announcements = announcements;
        this.activities = activities;
        this.registrations = registrations;
        this.users = users;
        this.sports = sports;
        this.parks = parks;
        this.notifications = notifications;
    }

    @Transactional(readOnly = true)
    public List<Card> list(String keyword) {
        String needle = keyword == null ? null : QueryParams.stripAccents(keyword);
        return groups.findByStatusOrderByNameAsc(PublishStatus.VISIBLE).stream().map(this::card)
                .filter(c -> needle == null || QueryParams.stripAccents(
                        c.name() + "\n" + c.parkName() + "\n" + c.description() + "\n" + c.sport().name()).contains(needle))
                .toList();
    }

    @Transactional(readOnly = true)
    public Detail detail(Long id) {
        SportGroup g = find(id);
        List<String> preview = members.findByGroupIdAndStatusOrderByCreatedAtAsc(id, MembershipStatus.ACTIVE).stream()
                .limit(6).map(m -> m.getUser().getFullName()).toList();
        List<ActivityDto> upcoming = upcoming(id).stream().map(a -> dto(a)).toList();
        return new Detail(card(g), List.copyOf(g.getHighlights()), List.copyOf(g.getRules()), preview, upcoming);
    }

    public Card create(Long userId, Save r) {
        User user = users.getReferenceById(userId);
        SportGroup g = new SportGroup();
        g.setLeader(user);
        g.setFoundedOn(LocalDate.now(ActivitySpecifications.ZONE));
        apply(g, r);
        groups.save(g);
        GroupMember leader = new GroupMember();
        leader.setGroup(g);
        leader.setUser(user);
        leader.setRole(GroupRole.LEADER);
        members.save(leader);
        return card(g);
    }

    public Card update(Long userId, Long id, Save r) {
        SportGroup g = lead(userId, id);
        if (r.maxMembers() != null && r.maxMembers() < activeCount(id)) {
            throw ApiException.badRequest("Số thành viên tối đa không được nhỏ hơn số thành viên hiện có.");
        }
        apply(g, r);
        return card(g);
    }

    public void setRecruiting(Long userId, Long id, boolean recruiting) {
        lead(userId, id).setRecruiting(recruiting);
    }

    /** Giải tán = ẩn nhóm, hủy các hoạt động sắp tới của nhóm. */
    public void disband(Long userId, Long id) {
        SportGroup g = lead(userId, id);
        g.setStatus(PublishStatus.HIDDEN);
        upcoming(id).forEach(a -> a.setStatus(ActivityStatus.CANCELLED));
        notifyMembers(g, userId, "fa-users-slash", "Nhóm đã giải tán", "Nhóm \"" + g.getName() + "\" đã giải tán.");
    }

    public MembershipStatus join(Long userId, Long id) {
        SportGroup g = lock(id);
        if (!g.isRecruiting()) {
            throw ApiException.conflict("Nhóm đang tạm dừng nhận thành viên.");
        }
        GroupMember m = members.findByGroupIdAndUserId(id, userId).orElse(null);
        if (m == null) {
            m = new GroupMember();
            m.setGroup(g);
            m.setUser(users.getReferenceById(userId));
        } else if (m.getStatus() == MembershipStatus.ACTIVE || m.getStatus() == MembershipStatus.PENDING) {
            throw ApiException.conflict("Bạn đã tham gia hoặc đã gửi yêu cầu tới nhóm này.");
        }
        boolean open = g.getJoinPolicy() == JoinPolicy.OPEN;
        if (open) {
            requireSpace(g);
        }
        m.setRole(GroupRole.MEMBER);
        m.setStatus(open ? MembershipStatus.ACTIVE : MembershipStatus.PENDING);
        members.save(m);
        notifications.send(g.getLeader(), "group", "fa-user-plus",
                open ? "Thành viên mới" : "Yêu cầu gia nhập nhóm",
                m.getUser().getFullName() + (open ? " đã tham gia \"" : " muốn tham gia \"") + g.getName() + "\".");
        return m.getStatus();
    }

    public void leave(Long userId, Long id) {
        GroupMember m = members.findByGroupIdAndUserId(id, userId)
                .filter(x -> x.getStatus() == MembershipStatus.ACTIVE || x.getStatus() == MembershipStatus.PENDING)
                .orElseThrow(() -> ApiException.notFound("Bạn không ở trong nhóm này."));
        if (m.getRole() == GroupRole.LEADER) {
            throw ApiException.conflict("Nhóm trưởng không thể rời nhóm; hãy giải tán nhóm.");
        }
        m.setRole(GroupRole.MEMBER);
        m.setStatus(MembershipStatus.LEFT);
        cancelGroupRegistrations(id, userId);
    }

    @Transactional(readOnly = true)
    public Workspace workspace(Long userId, Long id) {
        SportGroup g = find(id);
        GroupMember mine = members.findByGroupIdAndUserId(id, userId)
                .filter(m -> m.getStatus() == MembershipStatus.ACTIVE)
                .orElseThrow(() -> ApiException.forbidden("Chỉ thành viên nhóm xem được nội dung này."));
        boolean leader = g.getLeader().getId().equals(userId);
        List<Announcement> news = announcements.findByGroupIdOrderByPinnedDescCreatedAtDesc(id).stream()
                .map(a -> new Announcement(a.getId(), a.getTitle(), a.getBody(), a.isPinned(), a.getCreatedAt()))
                .toList();
        List<GroupActivity> acts = upcoming(id).stream()
                .map(a -> new GroupActivity(dto(a), registrations.findByActivityIdAndUserId(a.getId(), userId)
                        .map(ActivityRegistration::getStatus).orElse(null)))
                .toList();
        return new Workspace(card(g), mine.getRole(), people(id, MembershipStatus.ACTIVE),
                leader ? people(id, MembershipStatus.PENDING) : List.of(), news, acts);
    }

    @Transactional(readOnly = true)
    public Mine mine(Long userId) {
        List<Card> created = groups.findByLeaderIdOrderByCreatedAtDesc(userId).stream()
                .filter(g -> g.getStatus() == PublishStatus.VISIBLE).map(this::card).toList();
        List<Membership> joined = new ArrayList<>();
        for (MembershipStatus status : List.of(MembershipStatus.ACTIVE, MembershipStatus.PENDING)) {
            members.findByUserIdAndStatus(userId, status).stream()
                    .filter(m -> m.getGroup().getStatus() == PublishStatus.VISIBLE)
                    .filter(m -> !m.getGroup().getLeader().getId().equals(userId))
                    .forEach(m -> joined.add(new Membership(card(m.getGroup()), status)));
        }
        return new Mine(created, joined);
    }

    public void decide(Long userId, Long id, List<Long> ids, boolean approve) {
        SportGroup g = lead(userId, id);
        Set<Long> wanted = new HashSet<>(ids);
        for (GroupMember m : members.findByGroupIdAndStatusOrderByCreatedAtAsc(id, MembershipStatus.PENDING)) {
            if (!wanted.contains(m.getId())) {
                continue;
            }
            if (approve) {
                requireSpace(g);
            }
            m.setStatus(approve ? MembershipStatus.ACTIVE : MembershipStatus.REJECTED);
            notifications.send(m.getUser(), "group", approve ? "fa-circle-check" : "fa-circle-xmark",
                    approve ? "Bạn đã được nhận vào nhóm" : "Yêu cầu gia nhập bị từ chối",
                    "Yêu cầu tham gia \"" + g.getName() + "\" đã " + (approve ? "được chấp nhận." : "bị từ chối."));
        }
    }

    public void setRole(Long userId, Long id, Long memberId, GroupRole role) {
        lead(userId, id);
        GroupMember m = member(id, memberId);
        if (role == GroupRole.LEADER) {
            throw ApiException.badRequest("Chưa hỗ trợ chuyển quyền nhóm trưởng.");
        }
        if (role == GroupRole.DEPUTY && m.getRole() != GroupRole.DEPUTY
                && people(id, MembershipStatus.ACTIVE).stream().filter(p -> p.role() == GroupRole.DEPUTY).count() >= MAX_DEPUTIES) {
            throw ApiException.conflict("Mỗi nhóm có tối đa " + MAX_DEPUTIES + " nhóm phó.");
        }
        m.setRole(role);
    }

    public void removeMember(Long userId, Long id, Long memberId) {
        SportGroup g = lead(userId, id);
        GroupMember m = member(id, memberId);
        m.setRole(GroupRole.MEMBER);
        m.setStatus(MembershipStatus.LEFT);
        cancelGroupRegistrations(id, m.getUser().getId());
        notifications.send(m.getUser(), "group", "fa-user-minus", "Bạn đã bị xóa khỏi nhóm",
                "Bạn không còn là thành viên của \"" + g.getName() + "\".");
    }

    public void announce(Long userId, Long id, Announce r) {
        SportGroup g = lead(userId, id);
        GroupAnnouncement a = new GroupAnnouncement();
        a.setGroup(g);
        a.setTitle(r.title().trim());
        a.setBody(r.body().trim());
        a.setPinned(r.pinned());
        announcements.save(a);
        notifyMembers(g, userId, "fa-bullhorn", g.getName() + ": " + a.getTitle(), a.getBody());
    }

    public void pin(Long userId, Long id, Long announcementId, boolean pinned) {
        lead(userId, id);
        announcement(id, announcementId).setPinned(pinned);
    }

    public void deleteAnnouncement(Long userId, Long id, Long announcementId) {
        lead(userId, id);
        announcements.delete(announcement(id, announcementId));
    }

    // ---------- tiện ích ----------

    private void apply(SportGroup g, Save r) {
        g.setName(r.name().trim());
        g.setSport(sports.findByCode(r.sport())
                .orElseThrow(() -> ApiException.badRequest("Môn thể thao không tồn tại.")));
        Park park = parks.findBySlug(r.park()).filter(p -> p.getStatus() == PublishStatus.VISIBLE)
                .orElseThrow(() -> ApiException.badRequest("Công viên không tồn tại."));
        g.setPark(park);
        g.setJoinPolicy(r.joinPolicy());
        g.setScheduleText(r.schedule() == null || r.schedule().isBlank() ? "Linh hoạt hàng tuần" : r.schedule().trim());
        g.setDescription(r.description().trim());
        g.setMaxMembers(r.maxMembers() == null ? 50 : r.maxMembers());
    }

    private Card card(SportGroup g) {
        Park p = g.getPark();
        return new Card(g.getId(), g.getName(), SportDto.from(g.getSport()), p == null ? null : p.getSlug(),
                p == null ? null : p.getName(), g.getJoinPolicy(), activeCount(g.getId()), g.getMaxMembers(),
                g.isRecruiting(), g.getScheduleText(), g.getDescription(), g.getImageUrl(),
                g.getLeader().getFullName(), g.getFoundedOn(), g.getLevelText(), g.getFeeText(), g.getMeetingPoint());
    }

    private List<Member> people(Long groupId, MembershipStatus status) {
        return members.findByGroupIdAndStatusOrderByCreatedAtAsc(groupId, status).stream()
                .map(m -> new Member(m.getId(), m.getUser().getFullName(),
                        com.sportpark.common.Labels.level(m.getUser().getSkillLevel()), m.getRole(), m.getCreatedAt()))
                .toList();
    }

    private List<Activity> upcoming(Long groupId) {
        Instant now = Instant.now();
        return activities.findByGroupIdAndStatusAndStartTimeBetweenOrderByStartTimeAsc(
                groupId, ActivityStatus.VISIBLE, now.minus(Duration.ofDays(1)), now.plus(Duration.ofDays(60)));
    }

    private ActivityDto dto(Activity a) {
        return ActivityDto.from(a, registrations.countByActivityIdAndStatus(a.getId(), RegistrationStatus.APPROVED));
    }

    private void cancelGroupRegistrations(Long groupId, Long userId) {
        upcoming(groupId).stream().filter(a -> !a.getOrganizer().getId().equals(userId))
                .forEach(a -> registrations.findByActivityIdAndUserId(a.getId(), userId)
                        .filter(r -> r.getStatus() == RegistrationStatus.APPROVED)
                        .ifPresent(r -> r.setStatus(RegistrationStatus.CANCELLED)));
    }

    private void notifyMembers(SportGroup g, Long exceptUserId, String icon, String title, String message) {
        members.findByGroupIdAndStatusOrderByCreatedAtAsc(g.getId(), MembershipStatus.ACTIVE).stream()
                .filter(m -> !m.getUser().getId().equals(exceptUserId))
                .forEach(m -> notifications.send(m.getUser(), "group", icon, title, message));
    }

    private long activeCount(Long groupId) {
        return members.countByGroupIdAndStatus(groupId, MembershipStatus.ACTIVE);
    }

    private void requireSpace(SportGroup g) {
        if (g.getMaxMembers() != null && activeCount(g.getId()) >= g.getMaxMembers()) {
            throw ApiException.conflict("Nhóm đã đủ thành viên.");
        }
    }

    private SportGroup find(Long id) {
        return groups.findById(id).filter(g -> g.getStatus() == PublishStatus.VISIBLE)
                .orElseThrow(() -> ApiException.notFound("Không tìm thấy nhóm."));
    }

    private SportGroup lock(Long id) {
        return groups.lockById(id).filter(g -> g.getStatus() == PublishStatus.VISIBLE)
                .orElseThrow(() -> ApiException.notFound("Không tìm thấy nhóm."));
    }

    private SportGroup lead(Long userId, Long id) {
        SportGroup g = lock(id);
        if (!g.getLeader().getId().equals(userId)) {
            throw ApiException.forbidden("Chỉ nhóm trưởng được thực hiện thao tác này.");
        }
        return g;
    }

    /** Thành viên đang hoạt động của đúng nhóm này, không phải nhóm trưởng. */
    private GroupMember member(Long groupId, Long memberId) {
        return members.findById(memberId)
                .filter(m -> m.getGroup().getId().equals(groupId) && m.getStatus() == MembershipStatus.ACTIVE
                        && m.getRole() != GroupRole.LEADER)
                .orElseThrow(() -> ApiException.notFound("Không tìm thấy thành viên."));
    }

    private GroupAnnouncement announcement(Long groupId, Long id) {
        return announcements.findById(id).filter(a -> a.getGroup().getId().equals(groupId))
                .orElseThrow(() -> ApiException.notFound("Không tìm thấy thông báo."));
    }
}
