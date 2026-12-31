package com.sportpark.admin;

import com.sportpark.admin.AdminModels.*;
import com.sportpark.security.AppUserPrincipal;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/** /api/admin/**: chỉ vai trò ADMIN (chặn ở SecurityConfig). */
@RestController
@RequestMapping("/api/admin")
public class AdminController {

    private final AdminService service;

    public AdminController(AdminService service) {
        this.service = service;
    }

    @DeleteMapping("/activities/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteActivity(@PathVariable Long id) {
        service.deleteActivity(id);
    }

    @DeleteMapping("/parks/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deletePark(@PathVariable Long id) {
        service.deletePark(id);
    }

    @DeleteMapping("/news/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteNews(@PathVariable Long id) {
        service.deleteNews(id);
    }

    @DeleteMapping("/users/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteUser(@AuthenticationPrincipal AppUserPrincipal me, @PathVariable Long id) {
        service.deleteUser(me.id(), id);
    }

    @DeleteMapping("/groups/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteGroup(@PathVariable Long id) {
        service.deleteGroup(id);
    }

    @GetMapping("/activities")
    public List<ActivityRow> activities() {
        return service.activities();
    }

    @PostMapping("/activities")
    @ResponseStatus(HttpStatus.CREATED)
    public ActivityRow createActivity(@AuthenticationPrincipal AppUserPrincipal me, @Valid @RequestBody ActivityInput body) {
        return service.saveActivity(me.id(), null, body);
    }

    @PutMapping("/activities/{id}")
    public ActivityRow updateActivity(@AuthenticationPrincipal AppUserPrincipal me, @PathVariable Long id, @Valid @RequestBody ActivityInput body) {
        return service.saveActivity(me.id(), id, body);
    }

    @PatchMapping("/activities/status")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void statusActivity(@Valid @RequestBody StatusChange body) {
        service.activityStatus(body);
    }

    @GetMapping("/parks")
    public List<ParkRow> parks() {
        return service.parks();
    }

    @PostMapping("/parks")
    @ResponseStatus(HttpStatus.CREATED)
    public ParkRow createPark(@Valid @RequestBody ParkInput body) {
        return service.savePark(null, body);
    }

    @PutMapping("/parks/{id}")
    public ParkRow updatePark(@PathVariable Long id, @Valid @RequestBody ParkInput body) {
        return service.savePark(id, body);
    }

    @PatchMapping("/parks/status")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void statusPark(@Valid @RequestBody StatusChange body) {
        service.parkStatus(body);
    }

    @GetMapping("/groups")
    public List<GroupRow> groups() {
        return service.groups();
    }

    @PostMapping("/groups")
    @ResponseStatus(HttpStatus.CREATED)
    public GroupRow createGroup(@Valid @RequestBody GroupInput body) {
        return service.saveGroup(null, body);
    }

    @PutMapping("/groups/{id}")
    public GroupRow updateGroup(@PathVariable Long id, @Valid @RequestBody GroupInput body) {
        return service.saveGroup(id, body);
    }

    @PatchMapping("/groups/status")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void statusGroup(@Valid @RequestBody StatusChange body) {
        service.groupStatus(body);
    }

    @GetMapping("/news")
    public List<NewsRow> news() {
        return service.news();
    }

    @PostMapping("/news")
    @ResponseStatus(HttpStatus.CREATED)
    public NewsRow createNews(@Valid @RequestBody NewsInput body) {
        return service.saveNews(null, body);
    }

    @PutMapping("/news/{id}")
    public NewsRow updateNews(@PathVariable Long id, @Valid @RequestBody NewsInput body) {
        return service.saveNews(id, body);
    }

    @PatchMapping("/news/status")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void statusNews(@Valid @RequestBody StatusChange body) {
        service.newsStatus(body);
    }

    @GetMapping("/users")
    public List<UserRow> users() {
        return service.users();
    }

    @PostMapping("/users")
    @ResponseStatus(HttpStatus.CREATED)
    public UserRow createUser(@AuthenticationPrincipal AppUserPrincipal me, @Valid @RequestBody UserInput body) {
        return service.saveUser(me.id(), null, body);
    }

    @PutMapping("/users/{id}")
    public UserRow updateUser(@AuthenticationPrincipal AppUserPrincipal me, @PathVariable Long id, @Valid @RequestBody UserInput body) {
        return service.saveUser(me.id(), id, body);
    }

    @PatchMapping("/users/status")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void statusUser(@AuthenticationPrincipal AppUserPrincipal me, @Valid @RequestBody StatusChange body) {
        service.userStatus(me.id(), body);
    }
}
