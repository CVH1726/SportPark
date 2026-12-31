package com.sportpark.group;

import com.sportpark.common.web.QueryParams;
import com.sportpark.security.AppUserPrincipal;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/** GET /api/groups và /api/groups/{id} công khai; mọi đường dẫn khác cần đăng nhập. */
@RestController
@RequestMapping("/api")
public class GroupController {

    public record Decision(@NotEmpty List<Long> ids, boolean approve) {
    }

    public record RoleChange(@NotNull GroupRole role) {
    }

    private final GroupService service;

    public GroupController(GroupService service) {
        this.service = service;
    }

    @GetMapping("/groups")
    public List<GroupService.Card> list(@RequestParam(required = false) String q) {
        return service.list(QueryParams.text(q));
    }

    @GetMapping("/groups/{id}")
    public GroupService.Detail detail(@PathVariable Long id) {
        return service.detail(id);
    }

    @GetMapping("/me/groups")
    public GroupService.Mine mine(@AuthenticationPrincipal AppUserPrincipal me) {
        return service.mine(me.id());
    }

    @PostMapping("/groups")
    @ResponseStatus(HttpStatus.CREATED)
    public GroupService.Card create(@AuthenticationPrincipal AppUserPrincipal me,
                                    @Valid @RequestBody GroupService.Save body) {
        return service.create(me.id(), body);
    }

    @PutMapping("/groups/{id}")
    public GroupService.Card update(@AuthenticationPrincipal AppUserPrincipal me, @PathVariable Long id,
                                    @Valid @RequestBody GroupService.Save body) {
        return service.update(me.id(), id, body);
    }

    @PutMapping("/groups/{id}/recruiting")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void recruiting(@AuthenticationPrincipal AppUserPrincipal me, @PathVariable Long id,
                           @RequestParam boolean value) {
        service.setRecruiting(me.id(), id, value);
    }

    @DeleteMapping("/groups/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void disband(@AuthenticationPrincipal AppUserPrincipal me, @PathVariable Long id) {
        service.disband(me.id(), id);
    }

    @PostMapping("/groups/{id}/members")
    public Map<String, MembershipStatus> join(@AuthenticationPrincipal AppUserPrincipal me, @PathVariable Long id) {
        return Map.of("status", service.join(me.id(), id));
    }

    @DeleteMapping("/groups/{id}/members/me")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void leave(@AuthenticationPrincipal AppUserPrincipal me, @PathVariable Long id) {
        service.leave(me.id(), id);
    }

    @GetMapping("/groups/{id}/workspace")
    public GroupService.Workspace workspace(@AuthenticationPrincipal AppUserPrincipal me, @PathVariable Long id) {
        return service.workspace(me.id(), id);
    }

    @PostMapping("/groups/{id}/requests/decision")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void decide(@AuthenticationPrincipal AppUserPrincipal me, @PathVariable Long id,
                       @Valid @RequestBody Decision body) {
        service.decide(me.id(), id, body.ids(), body.approve());
    }

    @PutMapping("/groups/{id}/members/{memberId}/role")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void role(@AuthenticationPrincipal AppUserPrincipal me, @PathVariable Long id,
                     @PathVariable Long memberId, @Valid @RequestBody RoleChange body) {
        service.setRole(me.id(), id, memberId, body.role());
    }

    @DeleteMapping("/groups/{id}/members/{memberId:\\d+}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void remove(@AuthenticationPrincipal AppUserPrincipal me, @PathVariable Long id,
                       @PathVariable Long memberId) {
        service.removeMember(me.id(), id, memberId);
    }

    @PostMapping("/groups/{id}/announcements")
    @ResponseStatus(HttpStatus.CREATED)
    public void announce(@AuthenticationPrincipal AppUserPrincipal me, @PathVariable Long id,
                         @Valid @RequestBody GroupService.Announce body) {
        service.announce(me.id(), id, body);
    }

    @PutMapping("/groups/{id}/announcements/{announcementId}/pinned")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void pin(@AuthenticationPrincipal AppUserPrincipal me, @PathVariable Long id,
                    @PathVariable Long announcementId, @RequestParam boolean value) {
        service.pin(me.id(), id, announcementId, value);
    }

    @DeleteMapping("/groups/{id}/announcements/{announcementId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteAnnouncement(@AuthenticationPrincipal AppUserPrincipal me, @PathVariable Long id,
                                   @PathVariable Long announcementId) {
        service.deleteAnnouncement(me.id(), id, announcementId);
    }
}
