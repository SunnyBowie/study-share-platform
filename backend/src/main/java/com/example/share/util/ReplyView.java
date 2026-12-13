package com.example.share.util;

import com.example.share.model.Reply;

import java.util.LinkedHashMap;
import java.util.Map;

public final class ReplyView {

    private ReplyView() {
    }

    public static Map<String, Object> map(Reply r) {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("id", r.getId());
        m.put("postId", r.getPostId());
        m.put("authorId", r.getAuthorId());
        m.put("authorName", r.getAuthorName());
        m.put("content", r.getContent());
        m.put("createdAt", r.getCreatedAt());
        return m;
    }
}
