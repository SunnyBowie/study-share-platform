package com.example.share.controller;

import com.example.share.exception.NotFoundException;
import com.example.share.model.Material;
import com.example.share.model.User;
import com.example.share.service.AuthService;
import com.example.share.service.MaterialService;
import com.example.share.util.MaterialView;
import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.Resource;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/materials")
public class MaterialController {

    private final MaterialService materialService;
    private final AuthService authService;

    public MaterialController(MaterialService materialService, AuthService authService) {
        this.materialService = materialService;
        this.authService = authService;
    }

    @PostMapping("/upload")
    public ResponseEntity<Map<String, Object>> upload(
            @RequestParam("file") MultipartFile file,
            @RequestParam("title") String title,
            @RequestParam(value = "description", required = false) String description,
            @RequestParam(value = "category", required = false) String category,
            @RequestHeader(value = "Authorization", required = false) String auth) throws Exception {
        User owner = authService.requireUser(auth);
        Material m = materialService.upload(file, title, description, category, owner);
        return ResponseEntity.status(HttpStatus.CREATED).body(MaterialView.map(m));
    }

    @GetMapping("/{id}")
    public Map<String, Object> getById(@PathVariable long id) {
        return MaterialView.map(materialService.getById(id));
    }

    @GetMapping("/{id}/download")
    public ResponseEntity<Resource> download(@PathVariable long id) {
        Material m = materialService.getById(id);
        File file = materialService.loadFile(m);
        if (!file.exists()) {
            throw new NotFoundException("文件不存在");
        }
        ContentDisposition cd = ContentDisposition.attachment()
                .filename(m.getOriginalName(), StandardCharsets.UTF_8)
                .build();
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, cd.toString())
                .contentType(MediaType.APPLICATION_OCTET_STREAM)
                .body(new FileSystemResource(file));
    }

    @GetMapping
    public List<Map<String, Object>> list(
            @RequestParam(value = "owner", required = false) Long owner,
            @RequestParam(value = "category", required = false) String category,
            @RequestParam(value = "q", required = false) String q) {
        return materialService.list(owner, category, q).stream().map(MaterialView::map).toList();
    }

    @PostMapping("/{id}/save")
    public Map<String, String> save(@PathVariable long id,
                                    @RequestHeader(value = "Authorization", required = false) String auth) {
        User me = authService.requireUser(auth);
        materialService.save(me.getId(), id);
        return Map.of("status", "ok");
    }

    @DeleteMapping("/{id}/save")
    public Map<String, String> unsave(@PathVariable long id,
                                      @RequestHeader(value = "Authorization", required = false) String auth) {
        User me = authService.requireUser(auth);
        materialService.unsave(me.getId(), id);
        return Map.of("status", "ok");
    }
}
