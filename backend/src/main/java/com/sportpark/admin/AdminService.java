package com.sportpark.admin;

import com.sportpark.activity.*;
import com.sportpark.admin.AdminModels.*;
import com.sportpark.auth.RefreshTokenRepository;
import com.sportpark.common.Labels;
import com.sportpark.common.PublishStatus;
import com.sportpark.common.web.ApiException;
import com.sportpark.group.*;
import com.sportpark.news.News;
import com.sportpark.news.NewsRepository;
import com.sportpark.notification.NotificationService;
import com.sportpark.park.CrowdLevel;
import com.sportpark.park.Park;
import com.sportpark.park.ParkRepository;
import com.sportpark.sport.Sport;
import com.sportpark.sport.SportRepository;
import com.sportpark.user.*;
import jakarta.persistence.EntityManager;
import org.springframework.data.domain.Sort;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.text.Normalizer;
import java.time.Duration;
import java.time.Instant;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.*;

/** Nghiệp vụ quản trị. Không xóa cứng: "ẩn" (HIDDEN) hoặc "khóa" (LOCKED). Quyền ADMIN được kiểm ở SecurityConfig. */
@Service
@Transactional
public class AdminService {

    private static final Sort NEWEST = Sort.by(Sort.Direction.DESC, "id");
    private static final DateTimeFormatter HHMM = DateTimeFormatter.ofPattern("HH:mm");

    private final ActivityRepository activities;
    private final ActivityRegistrationRepository registrations;
    private final ParkRepository parks;
    private final SportRepository sports;
    private final SportGroupRepository groups;
    private final GroupMemberRepository members;
    private final NewsRepository news;
    private final UserRepository users;
    private final RefreshTokenRepository refreshTokens;
    private final PasswordEncoder encoder;
    private final NotificationService notifications;
    private final EntityManager em;

    public AdminService(ActivityRepository activities, ActivityRegistrationRepository registrations,
                        ParkRepository parks, SportRepository sports, SportGroupRepository groups,
                        GroupMemberRepository members, NewsRepository news, UserRepository users,
                        RefreshTokenRepository refreshTokens, PasswordEncoder encoder,
                        NotificationService notifications, EntityManager em) {
        this.activities = activities;
        this.registrations = registrations;
        this.parks = parks;
        this.sports = sports;
        this.groups = groups;
        this.members = members;
        this.news = news;
        this.users = users;
        this.refreshTokens = refreshTokens;
        this.encoder = encoder;
        this.notifications = notifications;
        this.em = em;
    }

    // ---------- Hoạt động ----------

    @Transactional(readOnly = true)
    public List<ActivityRow> activities() {
        Map<Long, Long> counts = counts("select r.activity.id, count(r) from ActivityRegistration r "
                + "where r.status = com.sportpark.activity.RegistrationStatus.APPROVED group by r.activity.id");
        return activities.findAll(NEWEST).stream().map(a -> row(a, counts.getOrDefault(a.getId(), 0L))).toList();
    }

    public ActivityRow saveActivity(Long adminId, Long id, ActivityInput in) {
        Activity a = id == null ? new Activity() : activities.lockById(id)
                .orElseThrow(() -> ApiException.notFound("Không tìm thấy hoạt động."));
        long approved = id == null ? 0 : registrations.countByActivityIdAndStatus(id, RegistrationStatus.APPROVED);
        if (!in.endTime().isAfter(in.startTime())) {
            throw ApiException.badRequest("Giờ kết thúc phải sau giờ bắt đầu.");
        }
        if (in.maxParticipants() < approved) {
            throw ApiException.badRequest("Số người tối đa không được nhỏ hơn số người đã tham gia (" + approved + ").");
        }
        if (id == null) {
            a.setOrganizer(users.getReferenceById(adminId));
        }
        a.setTitle(in.title().trim());
        a.setSport(sport(in.sport()));
        a.setPark(park(in.parkSlug()));
        a.setMeetingPoint(in.meetingPoint());
        a.setStartTime(in.date().atTime(in.startTime()).atZone(ActivitySpecifications.ZONE).toInstant());
        a.setEndTime(in.date().atTime(in.endTime()).atZone(ActivitySpecifications.ZONE).toInstant());
        a.setScheduleText(blank(in.schedule()) ? in.startTime() + " - " + in.endTime() : in.schedule().trim());
        a.setLevel(in.level());
        a.setOrganizerLabel(blank(in.organizer()) ? null : in.organizer().trim());
        a.setCostAmount(in.costAmount());
        a.setMaxParticipants(in.maxParticipants());
        a.setEquipmentNote(in.equipmentNote());
        a.setDescription(in.description());
        a.setImageUrl(in.image());
        activities.save(a);
        return row(a, approved);
    }

    public void activityStatus(StatusChange change) {
        for (Activity a : activities.findAllById(change.ids())) {
            // Hoạt động người tổ chức đã hủy thì admin không "hiện lại"
            if (a.getStatus() == ActivityStatus.CANCELLED) {
                continue;
            }
            ActivityStatus target = change.off() ? ActivityStatus.HIDDEN : ActivityStatus.VISIBLE;
            if (a.getStatus() == target) {
                continue;
            }
            a.setStatus(target);
            notifications.send(a.getOrganizer(), "activity", change.off() ? "fa-eye-slash" : "fa-eye",
                    change.off() ? "Hoạt động đã bị ẩn" : "Hoạt động đã hiển thị lại",
                    "Quản trị viên đã " + (change.off() ? "ẩn" : "hiện lại") + " hoạt động \"" + a.getTitle() + "\".");
        }
    }

    private ActivityRow row(Activity a, long joined) {
        var start = a.getStartTime().atZone(ActivitySpecifications.ZONE);
        var end = a.getEndTime().atZone(ActivitySpecifications.ZONE);
        return new ActivityRow(a.getId(), a.getTitle(), a.getSport().getCode(), a.getPark().getName(),
                a.getPark().getSlug(), a.getMeetingPoint(), start.toLocalDate(), start.format(HHMM), end.format(HHMM),
                a.getScheduleText(), a.getLevel(), Labels.level(a.getLevel()),
                a.getOrganizerLabel() != null ? a.getOrganizerLabel() : a.getOrganizer().getFullName(),
                a.getCostAmount(), joined, a.getMaxParticipants(), a.getEquipmentNote(), a.getDescription(),
                a.getImageUrl(), a.getStatus().name().toLowerCase());
    }

    // ---------- Công viên ----------

    @Transactional(readOnly = true)
    public List<ParkRow> parks() {
        return parks.findAll(NEWEST).stream().map(this::row).toList();
    }

    public ParkRow savePark(Long id, ParkInput in) {
        Park p = id == null ? new Park() : parks.findById(id)
                .orElseThrow(() -> ApiException.notFound("Không tìm thấy công viên."));
        p.setName(in.name().trim());
        if (id == null) {
            p.setSlug(newSlug(p.getName()));
        }
        p.setWard(in.ward());
        p.setAddress(in.address());
        p.setOpenHours(in.openHours());
        p.setAreaSize(in.areaSize());
        p.setCrowdLevel(in.crowdLevel() == null ? CrowdLevel.MODERATE : in.crowdLevel());
        p.setRating(in.rating());
        p.setLatitude(in.latitude());
        p.setLongitude(in.longitude());
        p.setDescription(in.description());
        p.setImageUrl(in.image());
        p.getFacilities().clear();
        if (in.facilities() != null) {
            p.getFacilities().addAll(in.facilities());
        }
        p.getSports().clear();
        if (in.sports() != null) {
            in.sports().forEach(code -> p.getSports().add(sport(code)));
        }
        parks.save(p);
        return row(p);
    }

    public void parkStatus(StatusChange change) {
        parks.findAllById(change.ids()).forEach(p -> p.setStatus(publish(change)));
    }

    private ParkRow row(Park p) {
        return new ParkRow(p.getId(), p.getSlug(), p.getName(), p.getWard(), p.getAddress(),
                p.getOpenHours(), p.getAreaSize(), p.getCrowdLevel(), p.getRating(), p.getLatitude(), p.getLongitude(),
                p.getDescription(), List.copyOf(p.getFacilities()), p.getSports().stream().map(Sport::getCode).toList(),
                p.getImageUrl(), p.getStatus().name().toLowerCase());
    }

    private String newSlug(String name) {
        String base = Normalizer.normalize(name.toLowerCase(), Normalizer.Form.NFD)
                .replaceAll("\\p{M}", "").replace("đ", "d")
                .replaceFirst("^cong vien\\s+", "")
                .replaceAll("[^a-z0-9]+", "-").replaceAll("^-|-$", "");
        if (base.isEmpty()) {
            base = "cong-vien";
        }
        base = base.substring(0, Math.min(base.length(), 90));
        String slug = base;
        for (int n = 2; parks.findBySlug(slug).isPresent(); n++) {
            slug = base + "-" + n;
        }
        return slug;
    }

    // ---------- Nhóm ----------

    @Transactional(readOnly = true)
    public List<GroupRow> groups() {
        return groups.findAll(NEWEST).stream().map(this::row).toList();
    }

    public GroupRow saveGroup(Long id, GroupInput in) {
        SportGroup g = id == null ? new SportGroup() : groups.lockById(id)
                .orElseThrow(() -> ApiException.notFound("Không tìm thấy nhóm."));
        User leader = users.findByEmailIgnoreCase(in.leaderEmail().trim())
                .orElseThrow(() -> ApiException.badRequest("Không có người dùng nào dùng email trưởng nhóm này."));
        User previous = g.getLeader();
        g.setName(in.name().trim());
        g.setSport(sport(in.sport()));
        g.setPark(park(in.parkSlug()));
        g.setLeader(leader);
        g.setFoundedOn(in.foundedOn() != null ? in.foundedOn() : LocalDate.now(ActivitySpecifications.ZONE));
        g.setMaxMembers(in.maxMembers() == null ? 50 : in.maxMembers());
        g.setJoinPolicy(in.joinPolicy());
        g.setScheduleText(in.schedule());
        g.setLevelText(in.level());
        g.setFeeText(in.fee());
        g.setMeetingPoint(in.meetingPoint());
        g.setDescription(in.description());
        g.setImageUrl(in.image());
        g.getHighlights().clear();
        if (in.highlights() != null) {
            g.getHighlights().addAll(in.highlights());
        }
        g.getRules().clear();
        if (in.rules() != null) {
            g.getRules().addAll(in.rules());
        }
        groups.save(g);
        if (previous != null && !previous.getId().equals(leader.getId())) {
            members.findByGroupIdAndUserId(g.getId(), previous.getId()).ifPresent(m -> m.setRole(GroupRole.MEMBER));
        }
        GroupMember m = members.findByGroupIdAndUserId(g.getId(), leader.getId()).orElseGet(() -> {
            GroupMember created = new GroupMember();
            created.setGroup(g);
            created.setUser(leader);
            return created;
        });
        m.setRole(GroupRole.LEADER);
        m.setStatus(MembershipStatus.ACTIVE);
        members.save(m);
        return row(g);
    }

    public void groupStatus(StatusChange change) {
        groups.findAllById(change.ids()).forEach(g -> g.setStatus(publish(change)));
    }

    private GroupRow row(SportGroup g) {
        Park p = g.getPark();
        return new GroupRow(g.getId(), g.getName(), g.getSport().getCode(), p == null ? null : p.getName(),
                p == null ? null : p.getSlug(), g.getLeader().getFullName(), g.getLeader().getEmail(), g.getFoundedOn(),
                members.countByGroupIdAndStatus(g.getId(), MembershipStatus.ACTIVE), g.getMaxMembers(),
                g.getJoinPolicy(), g.getScheduleText(), g.getLevelText(), g.getFeeText(), g.getMeetingPoint(),
                g.getDescription(), List.copyOf(g.getHighlights()), List.copyOf(g.getRules()), g.getImageUrl(),
                g.getStatus().name().toLowerCase());
    }

    // ---------- Tin tức ----------

    @Transactional(readOnly = true)
    public List<NewsRow> news() {
        return news.findAll(NEWEST).stream().map(this::row).toList();
    }

    public NewsRow saveNews(Long id, NewsInput in) {
        News n = id == null ? new News() : news.findById(id)
                .orElseThrow(() -> ApiException.notFound("Không tìm thấy tin."));
        n.setTitle(in.title().trim());
        n.setCategory(in.category().trim());
        n.setPublishedOn(in.date());
        n.setSummary(in.summary());
        n.setImageUrl(in.image());
        n.getParagraphs().clear();
        if (in.content() != null) {
            n.getParagraphs().addAll(in.content());
        }
        news.save(n);
        return row(n);
    }

    public void newsStatus(StatusChange change) {
        news.findAllById(change.ids()).forEach(n -> n.setStatus(publish(change)));
    }

    private NewsRow row(News n) {
        return new NewsRow(n.getId(), n.getTitle(), n.getCategory(), n.getPublishedOn(), n.getSummary(),
                List.copyOf(n.getParagraphs()), n.getImageUrl(), n.getStatus().name().toLowerCase());
    }

    // ---------- Người dùng ----------

    @Transactional(readOnly = true)
    public List<UserRow> users() {
        Map<Long, Long> joined = counts("select r.user.id, count(r) from ActivityRegistration r "
                + "where r.status = com.sportpark.activity.RegistrationStatus.APPROVED "
                + "and r.activity.organizer.id <> r.user.id group by r.user.id");
        Map<Long, Long> created = counts("select a.organizer.id, count(a) from Activity a group by a.organizer.id");
        Map<Long, Long> inGroups = counts("select m.user.id, count(m) from GroupMember m "
                + "where m.status = com.sportpark.group.MembershipStatus.ACTIVE group by m.user.id");
        // "Lần hoạt động gần nhất" = lần cấp refresh token mới nhất (đăng nhập hoặc làm mới phiên)
        Map<Long, Instant> seen = new HashMap<>();
        em.createQuery("select t.user.id, max(t.createdAt) from RefreshToken t group by t.user.id", Object[].class)
                .getResultList().forEach(r -> seen.put((Long) r[0], (Instant) r[1]));
        return users.findAll(NEWEST).stream().map(u -> row(u,
                joined.getOrDefault(u.getId(), 0L), created.getOrDefault(u.getId(), 0L),
                inGroups.getOrDefault(u.getId(), 0L), seen.getOrDefault(u.getId(), u.getCreatedAt()))).toList();
    }

    public UserRow saveUser(Long adminId, Long id, UserInput in) {
        User u = id == null ? new User() : users.findById(id)
                .orElseThrow(() -> ApiException.notFound("Không tìm thấy người dùng."));
        String email = in.email().trim().toLowerCase();
        users.findByEmailIgnoreCase(email).filter(other -> !other.getId().equals(id)).ifPresent(other -> {
            throw ApiException.conflict("Email này đã được sử dụng.");
        });
        if (adminId.equals(id) && in.role() != Role.ADMIN) {
            throw ApiException.conflict("Không thể tự bỏ quyền quản trị của chính mình.");
        }
        boolean resetPassword = !blank(in.password());
        if (id == null && !resetPassword) {
            throw ApiException.badRequest("Vui lòng nhập mật khẩu cho tài khoản mới.");
        }
        // BCrypt chỉ dùng 72 byte đầu
        if (resetPassword && (in.password().length() < 8
                || in.password().getBytes(java.nio.charset.StandardCharsets.UTF_8).length > 72)) {
            throw ApiException.badRequest("Mật khẩu phải từ 8 đến 72 ký tự.");
        }
        u.setFullName(in.name().trim());
        u.setEmail(email);
        u.setRole(in.role());
        if (resetPassword) {
            u.setPasswordHash(encoder.encode(in.password()));
        }
        users.save(u);
        if (id != null && resetPassword && !adminId.equals(id)) {
            refreshTokens.revokeAllForUser(id, Instant.now());
        }
        return row(u, 0, 0, 0, Instant.now());
    }

    public void userStatus(Long adminId, StatusChange change) {
        if (change.off() && change.ids().contains(adminId)) {
            throw ApiException.conflict("Không thể tự khóa tài khoản của mình.");
        }
        for (Long id : change.ids()) {
            users.findById(id).ifPresent(u -> u.setStatus(change.off() ? UserStatus.LOCKED : UserStatus.ACTIVE));
        }
        if (change.off()) {
            em.flush();
            change.ids().forEach(id -> refreshTokens.revokeAllForUser(id, Instant.now()));
        }
    }

    private UserRow row(User u, long joined, long created, long inGroups, Instant seen) {
        LocalDate since = (u.getCreatedAt() == null ? Instant.now() : u.getCreatedAt())
                .atZone(ActivitySpecifications.ZONE).toLocalDate();
        return new UserRow(u.getId(), u.getFullName(), u.getEmail(), u.getRole(),
                u.getStatus().name().toLowerCase(), since, joined, created, inGroups,
                seen == null ? 0 : Math.max(0, Duration.between(seen, Instant.now()).toDays()));
    }

    // ---------- xóa vĩnh viễn ----------

    /** Lượt đăng ký của hoạt động được CSDL xóa theo (ON DELETE CASCADE). */
    public void deleteActivity(Long id) {
        em.remove(existing(Activity.class, id, "Không tìm thấy hoạt động."));
    }

    public void deleteNews(Long id) {
        em.remove(existing(News.class, id, "Không tìm thấy tin tức."));
    }

    /** Thành viên, thông báo nhóm, nội quy được CSDL xóa theo; hoạt động của nhóm được giữ lại. */
    public void deleteGroup(Long id) {
        SportGroup group = existing(SportGroup.class, id, "Không tìm thấy nhóm.");
        em.createQuery("update Activity a set a.group = null where a.group.id = :id").setParameter("id", id).executeUpdate();
        em.remove(group);
    }

    public void deletePark(Long id) {
        Park park = existing(Park.class, id, "Không tìm thấy công viên.");
        long usedByActivities = count("select count(a) from Activity a where a.park.id = :id", id);
        long usedByGroups = count("select count(g) from SportGroup g where g.park.id = :id", id);
        if (usedByActivities > 0 || usedByGroups > 0) {
            throw ApiException.conflict("Không thể xóa: công viên còn " + usedByActivities + " hoạt động và "
                    + usedByGroups + " nhóm. Hãy xóa hoặc chuyển chúng sang công viên khác, hoặc chỉ ẩn công viên.");
        }
        em.remove(park);
    }

    public void deleteUser(Long adminId, Long id) {
        if (adminId.equals(id)) {
            throw ApiException.conflict("Không thể tự xóa tài khoản của mình.");
        }
        User user = existing(User.class, id, "Không tìm thấy người dùng.");
        long organized = count("select count(a) from Activity a where a.organizer.id = :id", id);
        long led = count("select count(g) from SportGroup g where g.leader.id = :id", id);
        if (organized > 0 || led > 0) {
            throw ApiException.conflict("Không thể xóa: người dùng đang tổ chức " + organized + " hoạt động và làm trưởng "
                    + led + " nhóm. Hãy xóa hoạt động, đổi trưởng nhóm, hoặc chỉ khóa tài khoản.");
        }
        em.createQuery("delete from ActivityRegistration r where r.user.id = :id").setParameter("id", id).executeUpdate();
        em.createQuery("delete from GroupMember m where m.user.id = :id").setParameter("id", id).executeUpdate();
        // thông báo, phiên đăng nhập, ảnh đại diện được CSDL xóa theo
        em.remove(user);
    }

    private <T> T existing(Class<T> type, Long id, String message) {
        T entity = em.find(type, id);
        if (entity == null) {
            throw ApiException.notFound(message);
        }
        return entity;
    }

    private long count(String jpql, Long id) {
        return em.createQuery(jpql, Long.class).setParameter("id", id).getSingleResult();
    }

    // ---------- tiện ích ----------

    private Map<Long, Long> counts(String jpql) {
        Map<Long, Long> result = new HashMap<>();
        em.createQuery(jpql, Object[].class).getResultList().forEach(r -> result.put((Long) r[0], (Long) r[1]));
        return result;
    }

    private Sport sport(String code) {
        return sports.findByCode(code).orElseThrow(() -> ApiException.badRequest("Môn thể thao không tồn tại."));
    }

    /** Admin được gắn cả công viên đang ẩn. */
    private Park park(String slug) {
        return parks.findBySlug(slug).orElseThrow(() -> ApiException.badRequest("Công viên không tồn tại."));
    }

    private static PublishStatus publish(StatusChange change) {
        return change.off() ? PublishStatus.HIDDEN : PublishStatus.VISIBLE;
    }

    private static boolean blank(String value) {
        return value == null || value.isBlank();
    }
}
