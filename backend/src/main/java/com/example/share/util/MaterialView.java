package com.example.share.util;

import com.example.share.model.Material;

import java.util.LinkedHashMap;
import java.util.Map;

public final class MaterialView {

    private MaterialView() {
    }

    public static Map<String, Object> map(Material m) {
        Map<String, Object> map = new LinkedHashMap<>();
        map.put("id", m.getId());
        map.put("ownerId", m.getOwnerId());
        map.put("ownerName", m.getOwnerName());
        map.put("title", m.getTitle());
        map.put("description", m.getDescription());
        map.put("category", m.getCategory());
        map.put("originalName", m.getOriginalName());
        map.put("size", m.getSize());
        map.put("createdAt", m.getCreatedAt());
        return map;
    }
}
