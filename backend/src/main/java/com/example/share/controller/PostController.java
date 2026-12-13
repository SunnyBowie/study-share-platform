package com.example.share.controller;

import com.example.share.model.Post;
import com.example.share.model.Reply;
import com.example.share.model.User;
import com.example.share.service.AuthService;
import com.example.share.service.PostService;
import com.example.share.util.PostView;
import com.example.share.util.ReplyView;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api")
public class PostController {

    private final PostService postService;
    private final AuthService authService;

    public PostController(PostService postService, AuthService authService) {
        this.postService = postService;
        this.authService = authService;
    }

    @PostMapping("/posts")
    public ResponseEntity<Map<String, Object>> createPost(@RequestBody CreatePostRequest req,
                                                          @RequestHeader(value = "Authorization", required = false) String auth) {
        User author = authService.requireUser(auth);
        Post p = postService.createPost(req.title, req.content, req.materialIds, author);
        return ResponseEntity.status(HttpStatus.CREATED).body(PostView.map(p));
    }

    @GetMapping("/posts")
    public List<Map<String, Object>> listPosts() {
        return postService.list().stream().map(PostView::map).toList();
    }

    @GetMapping("/posts/{id}")
    public Map<String, Object> getPost(@PathVariable long id) {
        Post p = postService.getPost(id);
        return PostView.detail(p, postService.listReplies(id), postService.listMaterials(id));
    }

    @PostMapping("/posts/{id}/replies")
    public ResponseEntity<Map<String, Object>> addReply(@PathVariable long id,
                                                        @RequestBody ReplyRequest req,
                                                        @RequestHeader(value = "Authorization", required = false) String auth) {
        User author = authService.requireUser(auth);
        Reply r = postService.addReply(id, req.content, author);
        return ResponseEntity.status(HttpStatus.CREATED).body(ReplyView.map(r));
    }

    public static class CreatePostRequest {
        public String title;
        public String content;
        public List<Long> materialIds;
    }

    public static class ReplyRequest {
        public String content;
    }
}
