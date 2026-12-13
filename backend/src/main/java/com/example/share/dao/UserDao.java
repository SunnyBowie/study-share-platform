package com.example.share.dao;

import com.example.share.model.User;
import org.springframework.jdbc.core.ConnectionCallback;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.List;

@Repository
public class UserDao {

    private final JdbcTemplate jdbcTemplate;

    public UserDao(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public long insert(User user) {
        return jdbcTemplate.execute((ConnectionCallback<Long>) con -> {
            String createdAt = user.getCreatedAt() != null
                    ? user.getCreatedAt()
                    : String.valueOf(System.currentTimeMillis());
            try (PreparedStatement ps = con.prepareStatement(
                    "INSERT INTO users(username, password_hash, nickname, bio, created_at) VALUES(?,?,?,?,?)")) {
                ps.setString(1, user.getUsername());
                ps.setString(2, user.getPasswordHash());
                ps.setString(3, user.getNickname());
                ps.setString(4, user.getBio());
                ps.setString(5, createdAt);
                ps.executeUpdate();
            }
            try (Statement st = con.createStatement();
                 ResultSet rs = st.executeQuery("SELECT last_insert_rowid()")) {
                rs.next();
                return rs.getLong(1);
            }
        });
    }

    public User findByUsername(String username) {
        List<User> list = jdbcTemplate.query(
                "SELECT id, username, password_hash, nickname, bio, created_at FROM users WHERE username = ?",
                (rs, i) -> mapRow(rs), username);
        return list.isEmpty() ? null : list.get(0);
    }

    public User findById(long id) {
        List<User> list = jdbcTemplate.query(
                "SELECT id, username, password_hash, nickname, bio, created_at FROM users WHERE id = ?",
                (rs, i) -> mapRow(rs), id);
        return list.isEmpty() ? null : list.get(0);
    }

    public boolean update(User user) {
        int rows = jdbcTemplate.update(
                "UPDATE users SET nickname = ?, bio = ?, password_hash = ? WHERE id = ?",
                user.getNickname(), user.getBio(), user.getPasswordHash(), user.getId());
        return rows > 0;
    }

    public long countMaterials(long userId) {
        Long n = jdbcTemplate.queryForObject("SELECT COUNT(*) FROM materials WHERE owner_id = ?",
                (rs, i) -> rs.getLong(1), userId);
        return n == null ? 0 : n;
    }

    public long countPosts(long userId) {
        Long n = jdbcTemplate.queryForObject("SELECT COUNT(*) FROM posts WHERE author_id = ?",
                (rs, i) -> rs.getLong(1), userId);
        return n == null ? 0 : n;
    }

    private User mapRow(ResultSet rs) throws SQLException {
        User u = new User();
        u.setId(rs.getLong("id"));
        u.setUsername(rs.getString("username"));
        u.setPasswordHash(rs.getString("password_hash"));
        u.setNickname(rs.getString("nickname"));
        u.setBio(rs.getString("bio"));
        u.setCreatedAt(rs.getString("created_at"));
        return u;
    }
}
