package com.sportpark.activity;

import com.sportpark.security.AppUserPrincipal;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/** Các thao tác cần đăng nhập về hoạt động. */
@RestController
@RequestMapping("/api")
public class ActivityUserController {

    private final ActivityUserService service;

    public ActivityUserController(ActivityUserService service) {
        this.service = service;
    }

    @GetMapping("/me/activities")
    public ActivityUserService.Mine mine(@AuthenticationPrincipal AppUserPrincipal me) {
        return service.mine(me.id());
    }

    @PostMapping("/activities")
    @ResponseStatus(HttpStatus.CREATED)
    public ActivityDto create(@AuthenticationPrincipal AppUserPrincipal me,
                              @Valid @RequestBody ActivityRequests.Create body) {
        return service.create(me.id(), body);
    }

    @PatchMapping("/activities/{id}")
    public ActivityDto update(@AuthenticationPrincipal AppUserPrincipal me, @PathVariable Long id,
                              @Valid @RequestBody ActivityRequests.Update body) {
        return service.update(me.id(), id, body);
    }

    @DeleteMapping("/activities/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void cancel(@AuthenticationPrincipal AppUserPrincipal me, @PathVariable Long id) {
        service.cancel(me.id(), id);
    }

    @PostMapping("/activities/{id}/registrations")
    public Map<String, RegistrationStatus> register(@AuthenticationPrincipal AppUserPrincipal me,
                                                    @PathVariable Long id) {
        return Map.of("status", service.register(me.id(), id));
    }

    @DeleteMapping("/activities/{id}/registrations/me")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void unregister(@AuthenticationPrincipal AppUserPrincipal me, @PathVariable Long id) {
        service.unregister(me.id(), id);
    }

    @GetMapping("/activities/{id}/registrations")
    public ActivityUserService.Manage manage(@AuthenticationPrincipal AppUserPrincipal me, @PathVariable Long id) {
        return service.manage(me.id(), id);
    }

    @PostMapping("/activities/{id}/registrations/decision")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void decide(@AuthenticationPrincipal AppUserPrincipal me, @PathVariable Long id,
                       @Valid @RequestBody ActivityRequests.Decision body) {
        service.decide(me.id(), id, body);
    }

    @PostMapping("/activities/{id}/registrations/remove")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void remove(@AuthenticationPrincipal AppUserPrincipal me, @PathVariable Long id,
                       @Valid @RequestBody ActivityRequests.Removal body) {
        service.remove(me.id(), id, body);
    }
}
