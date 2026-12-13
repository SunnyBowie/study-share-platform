package com.example.share.controller;

import com.example.share.model.User;
import com.example.share.service.AuthService;
import com.example.share.service.MaterialService;
import com.example.share.util.MaterialView;
import org.springframework.web.bind.annotation.GetMapping;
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

    public UserController(AuthService authService, MaterialService materialService) {
        this.authService = authService;
        this.materialService = materialService;
    }

    @GetMapping("/user/me/library")
    public List<Map<String, Object>> myLibrary(@RequestHeader(value = "Authorization", required = false) String auth) {
        User me = authService.requireUser(auth);
        return materialService.listLibrary(me.getId()).stream().map(MaterialView::map).toList();
    }
}
