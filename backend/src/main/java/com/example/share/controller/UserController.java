package com.example.share.controller;

import com.example.share.model.User;
import com.example.share.service.AuthService;
import com.example.share.service.MaterialService;
import com.example.share.service.UserService;
import com.example.share.util.MaterialView;
import com.example.share.util.PostView;
import com.example.share.util.UserView;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api")
public class UserController {

    private final AuthService authService;
    private final MaterialService materialService;
    private final UserService userService;

    public UserController(AuthService authService, MaterialService materialService, UserService userService) {
        this.authService = authService;
        this.materialService = materialService;
        this.userService = userService;
    }

    @GetMapping("/user/me/library")
    public List<Map<String, Object>> myLibrary(@RequestHeader(value = "Authorization", required = false) String auth) {
        User me = authService.requireUser(auth);
        return materialService.listLibrary(me.getId()).stream().map(MaterialView::map).toList();
    }

    @GetMapping("/user/{id}")
    public Map<String, Object> getUser(@PathVariable long id) {
        User u = userService.getUser(id);
        return UserView.mapWithCounts(u, userService.countMaterials(id), userService.countPosts(id));
    }

    @GetMapping("/users/{id}/posts")
    public List<Map<String, Object>> getUserPosts(@PathVariable long id) {
        return userService.listPosts(id).stream().map(PostView::map).toList();
    }

    @PutMapping("/user/me")
    public Map<String, Object> updateMe(@RequestBody UpdateRequest req,
                                        @RequestHeader(value = "Authorization", required = false) String auth) {
        User me = authService.requireUser(auth);
        User updated = userService.updateProfile(me.getId(), req.nickname, req.bio, req.password);
        return UserView.map(updated);
    }

    public static class UpdateRequest {
        public String nickname;
        public String bio;
        public String password;
    }
}
