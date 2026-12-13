package com.example.share.util;

import com.example.share.model.User;

import java.util.LinkedHashMap;
import java.util.Map;

public final class UserView {

    private UserView() {
    }

    public static Map<String, Object> map(User u) {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("id", u.getId());
        m.put("username", u.getUsername());
        m.put("nickname", u.getNickname());
        m.put("bio", u.getBio());
        return m;
    }

    public static Map<String, Object> mapWithCounts(User u, long materialCount, long postCount) {
        Map<String, Object> m = map(u);
        m.put("materialCount", materialCount);
        m.put("postCount", postCount);
        return m;
    }
}
