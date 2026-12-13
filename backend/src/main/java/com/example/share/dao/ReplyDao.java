package com.example.share.dao;

import com.example.share.model.Reply;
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
public class ReplyDao {

    private final JdbcTemplate jdbcTemplate;

    public ReplyDao(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public long insert(Reply r) {
        return jdbcTemplate.execute((ConnectionCallback<Long>) con -> {
            String createdAt = r.getCreatedAt() != null
                    ? r.getCreatedAt()
                    : String.valueOf(System.currentTimeMillis());
            try (PreparedStatement ps = con.prepareStatement(
                    "INSERT INTO replies(post_id, author_id, content, created_at) VALUES(?,?,?,?)")) {
                ps.setLong(1, r.getPostId());
                ps.setLong(2, r.getAuthorId());
                ps.setString(3, r.getContent());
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

    public List<Reply> listByPost(long postId) {
        return jdbcTemplate.query(
                "SELECT r.id, r.post_id, r.author_id, u.nickname, r.content, r.created_at " +
                        "FROM replies r LEFT JOIN users u ON r.author_id = u.id " +
                        "WHERE r.post_id = ? ORDER BY r.id ASC",
                (rs, i) -> mapRow(rs), postId);
    }

    private Reply mapRow(ResultSet rs) throws SQLException {
        Reply r = new Reply();
        r.setId(rs.getLong("id"));
        r.setPostId(rs.getLong("post_id"));
        r.setAuthorId(rs.getLong("author_id"));
        r.setAuthorName(rs.getString("nickname"));
        r.setContent(rs.getString("content"));
        r.setCreatedAt(rs.getString("created_at"));
        return r;
    }
}
