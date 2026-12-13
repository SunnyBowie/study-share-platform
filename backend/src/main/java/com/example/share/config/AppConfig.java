package com.example.share.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.jdbc.core.JdbcTemplate;
import org.sqlite.SQLiteDataSource;

import javax.sql.DataSource;

@Configuration
public class AppConfig {

    @Bean
    public DataSource dataSource(@Value("${app.db.path:share.db}") String dbPath) {
        SQLiteDataSource ds = new SQLiteDataSource();
        ds.setUrl("jdbc:sqlite:" + dbPath);
        return ds;
    }

    @Bean
    public JdbcTemplate jdbcTemplate(DataSource dataSource) {
        return new JdbcTemplate(dataSource);
    }

    @Bean
    public CommandLineRunner initSchema(JdbcTemplate jdbcTemplate) {
        return args -> {
            jdbcTemplate.execute("CREATE TABLE IF NOT EXISTS users (" +
                    "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                    "username TEXT UNIQUE NOT NULL," +
                    "password_hash TEXT NOT NULL," +
                    "nickname TEXT," +
                    "bio TEXT," +
                    "created_at TEXT NOT NULL)");

            jdbcTemplate.execute("CREATE TABLE IF NOT EXISTS sessions (" +
                    "token TEXT PRIMARY KEY," +
                    "user_id INTEGER NOT NULL," +
                    "created_at TEXT NOT NULL)");

            jdbcTemplate.execute("CREATE TABLE IF NOT EXISTS materials (" +
                    "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                    "owner_id INTEGER NOT NULL," +
                    "title TEXT NOT NULL," +
                    "description TEXT," +
                    "category TEXT," +
                    "stored_name TEXT NOT NULL," +
                    "original_name TEXT NOT NULL," +
                    "size INTEGER NOT NULL," +
                    "created_at TEXT NOT NULL)");

            jdbcTemplate.execute("CREATE TABLE IF NOT EXISTS user_materials (" +
                    "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                    "user_id INTEGER NOT NULL," +
                    "material_id INTEGER NOT NULL," +
                    "saved_at TEXT NOT NULL," +
                    "UNIQUE(user_id, material_id))");

            jdbcTemplate.execute("CREATE TABLE IF NOT EXISTS posts (" +
                    "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                    "author_id INTEGER NOT NULL," +
                    "title TEXT NOT NULL," +
                    "content TEXT," +
                    "created_at TEXT NOT NULL)");

            jdbcTemplate.execute("CREATE TABLE IF NOT EXISTS replies (" +
                    "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                    "post_id INTEGER NOT NULL," +
                    "author_id INTEGER NOT NULL," +
                    "content TEXT NOT NULL," +
                    "created_at TEXT NOT NULL)");

            jdbcTemplate.execute("CREATE TABLE IF NOT EXISTS post_materials (" +
                    "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                    "post_id INTEGER NOT NULL," +
                    "material_id INTEGER NOT NULL," +
                    "added_by INTEGER NOT NULL," +
                    "created_at TEXT NOT NULL)");
        };
    }
}
