package com.example.share.dao;

import com.example.share.model.Post;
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
public class PostDao {

    private static final String SELECT = "SELECT p.id, p.author_id, u.nickname, p.title, p.content, p.created_at, " +
            "(SELECT COUNT(*) FROM replies r WHERE r.post_id = p.id) AS reply_count, " +
            "(SELECT COUNT(*) FROM post_materials pm WHERE pm.post_id = p.id) AS material_count " +
            "FROM posts p LEFT JOIN users u ON p.author_id = u.id ";

    private final JdbcTemplate jdbcTemplate;

    public PostDao(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public long insert(Post p) {
        return jdbcTemplate.execute((ConnectionCallback<Long>) con -> {
            String createdAt = p.getCreatedAt() != null
                    ? p.getCreatedAt()
                    : String.valueOf(System.currentTimeMillis());
            try (PreparedStatement ps = con.prepareStatement(
                    "INSERT INTO posts(author_id, title, content, created_at) VALUES(?,?,?,?)")) {
                ps.setLong(1, p.getAuthorId());
                ps.setString(2, p.getTitle());
                ps.setString(3, p.getContent());
                ps.setString(4, createdAt);
                ps.executeUpdate();
            }
            try (Statement st = con.createStatement();
                 ResultSet rs = st.executeQuery("SELECT last_insert_rowid()")) {
                rs.next();
                return rs.getLong(1);
            }
        });
    }

    public void addMaterial(long postId, long materialId, long userId) {
        jdbcTemplate.update("INSERT INTO post_materials(post_id, material_id, added_by, created_at) VALUES(?,?,?,?)",
                postId, materialId, userId, String.valueOf(System.currentTimeMillis()));
    }

    public Post findById(long id) {
        List<Post> list = jdbcTemplate.query(SELECT + "WHERE p.id = ?", (rs, i) -> mapRow(rs), id);
        return list.isEmpty() ? null : list.get(0);
    }

    public List<Post> list() {
        return jdbcTemplate.query(SELECT + "ORDER BY p.id DESC", (rs, i) -> mapRow(rs));
    }

    public List<Post> listByAuthor(long authorId) {
        return jdbcTemplate.query(SELECT + "WHERE p.author_id = ? ORDER BY p.id DESC",
                (rs, i) -> mapRow(rs), authorId);
    }

    private Post mapRow(ResultSet rs) throws SQLException {
        Post p = new Post();
        p.setId(rs.getLong("id"));
        p.setAuthorId(rs.getLong("author_id"));
        p.setAuthorName(rs.getString("nickname"));
        p.setTitle(rs.getString("title"));
        p.setContent(rs.getString("content"));
        p.setCreatedAt(rs.getString("created_at"));
        p.setReplyCount(rs.getLong("reply_count"));
        p.setMaterialCount(rs.getLong("material_count"));
        return p;
    }
}
