package com.example.share.dao;

import com.example.share.model.Material;
import org.springframework.jdbc.core.ConnectionCallback;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

@Repository
public class MaterialDao {

    private final JdbcTemplate jdbcTemplate;

    public MaterialDao(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public long insert(Material m) {
        return jdbcTemplate.execute((ConnectionCallback<Long>) con -> {
            String createdAt = m.getCreatedAt() != null
                    ? m.getCreatedAt()
                    : String.valueOf(System.currentTimeMillis());
            try (PreparedStatement ps = con.prepareStatement(
                    "INSERT INTO materials(owner_id, title, description, category, stored_name, original_name, size, created_at) " +
                            "VALUES(?,?,?,?,?,?,?,?)")) {
                ps.setLong(1, m.getOwnerId());
                ps.setString(2, m.getTitle());
                ps.setString(3, m.getDescription());
                ps.setString(4, m.getCategory());
                ps.setString(5, m.getStoredName());
                ps.setString(6, m.getOriginalName());
                ps.setLong(7, m.getSize());
                ps.setString(8, createdAt);
                ps.executeUpdate();
            }
            try (Statement st = con.createStatement();
                 ResultSet rs = st.executeQuery("SELECT last_insert_rowid()")) {
                rs.next();
                return rs.getLong(1);
            }
        });
    }

    public Material findById(long id) {
        List<Material> list = jdbcTemplate.query(
                "SELECT m.id, m.owner_id, u.nickname, m.title, m.description, m.category, " +
                        "m.stored_name, m.original_name, m.size, m.created_at " +
                        "FROM materials m LEFT JOIN users u ON m.owner_id = u.id WHERE m.id = ?",
                (rs, i) -> mapRow(rs), id);
        return list.isEmpty() ? null : list.get(0);
    }

    public List<Material> list(Long ownerId, String category, String q) {
        StringBuilder sql = new StringBuilder(
                "SELECT m.id, m.owner_id, u.nickname, m.title, m.description, m.category, " +
                        "m.stored_name, m.original_name, m.size, m.created_at " +
                        "FROM materials m LEFT JOIN users u ON m.owner_id = u.id WHERE 1=1");
        List<Object> args = new ArrayList<>();
        if (ownerId != null) {
            sql.append(" AND m.owner_id = ?");
            args.add(ownerId);
        }
        if (category != null && !category.isEmpty()) {
            sql.append(" AND m.category = ?");
            args.add(category);
        }
        if (q != null && !q.isEmpty()) {
            sql.append(" AND m.title LIKE ?");
            args.add("%" + q + "%");
        }
        sql.append(" ORDER BY m.id DESC");
        return jdbcTemplate.query(sql.toString(), (rs, i) -> mapRow(rs), args.toArray());
    }

    public List<Material> listByPost(long postId) {
        return jdbcTemplate.query(
                "SELECT m.id, m.owner_id, u.nickname, m.title, m.description, m.category, " +
                        "m.stored_name, m.original_name, m.size, m.created_at " +
                        "FROM post_materials pm JOIN materials m ON pm.material_id = m.id " +
                        "LEFT JOIN users u ON m.owner_id = u.id WHERE pm.post_id = ? ORDER BY pm.id ASC",
                (rs, i) -> mapRow(rs), postId);
    }

    public List<Material> listLibrary(long userId) {
        return jdbcTemplate.query(
                "SELECT m.id, m.owner_id, u.nickname, m.title, m.description, m.category, " +
                        "m.stored_name, m.original_name, m.size, m.created_at " +
                        "FROM materials m LEFT JOIN users u ON m.owner_id = u.id " +
                        "LEFT JOIN user_materials um ON um.material_id = m.id " +
                        "WHERE m.owner_id = ? OR um.user_id = ? ORDER BY m.id DESC",
                (rs, i) -> mapRow(rs), userId, userId);
    }

    private Material mapRow(ResultSet rs) throws SQLException {
        Material m = new Material();
        m.setId(rs.getLong("id"));
        m.setOwnerId(rs.getLong("owner_id"));
        m.setOwnerName(rs.getString("nickname"));
        m.setTitle(rs.getString("title"));
        m.setDescription(rs.getString("description"));
        m.setCategory(rs.getString("category"));
        m.setStoredName(rs.getString("stored_name"));
        m.setOriginalName(rs.getString("original_name"));
        m.setSize(rs.getLong("size"));
        m.setCreatedAt(rs.getString("created_at"));
        return m;
    }
}
