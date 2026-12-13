package com.example.share.util;

import com.example.share.model.Material;
import com.example.share.model.Post;
import com.example.share.model.Reply;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public final class PostView {

    private PostView() {
    }

    public static Map<String, Object> map(Post p) {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("id", p.getId());
        m.put("title", p.getTitle());
        m.put("content", p.getContent());
        m.put("authorId", p.getAuthorId());
        m.put("authorName", p.getAuthorName());
        m.put("replyCount", p.getReplyCount());
        m.put("materialCount", p.getMaterialCount());
        m.put("createdAt", p.getCreatedAt());
        return m;
    }

    public static Map<String, Object> detail(Post p, List<Reply> replies, List<Material> materials) {
        Map<String, Object> m = map(p);
        m.put("replies", replies.stream().map(ReplyView::map).toList());
        m.put("materials", materials.stream().map(MaterialView::map).toList());
        return m;
    }
}
