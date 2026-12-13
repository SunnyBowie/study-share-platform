package com.example.share.service;

import com.example.share.dao.SessionDao;
import com.example.share.dao.UserDao;
import com.example.share.exception.AuthException;
import com.example.share.exception.DuplicateUsernameException;
import com.example.share.model.User;
import com.example.share.util.PasswordHasher;
import org.springframework.stereotype.Service;

@Service
public class AuthService {

    private final UserDao userDao;
    private final SessionDao sessionDao;

    public AuthService(UserDao userDao, SessionDao sessionDao) {
        this.userDao = userDao;
        this.sessionDao = sessionDao;
    }

    public User register(String username, String password, String nickname) {
        if (userDao.findByUsername(username) != null) {
            throw new DuplicateUsernameException("用户名已存在");
        }
        User u = new User();
        u.setUsername(username);
        u.setPasswordHash(PasswordHasher.hash(password));
        u.setNickname(nickname == null || nickname.isEmpty() ? username : nickname);
        u.setBio("");
        long id = userDao.insert(u);
        u.setId(id);
        return u;
    }

    public String login(String username, String password) {
        User u = userDao.findByUsername(username);
        if (u == null || !PasswordHasher.verify(password, u.getPasswordHash())) {
            throw new AuthException("用户名或密码错误");
        }
        return sessionDao.create(u.getId());
    }

    public void logout(String token) {
        if (token != null) {
            sessionDao.delete(token);
        }
    }

    public User getUserByToken(String token) {
        Long userId = sessionDao.findUserByToken(token);
        if (userId == null) {
            return null;
        }
        return userDao.findById(userId);
    }

    public User requireUser(String authorizationHeader) {
        User u = getUserByToken(extractToken(authorizationHeader));
        if (u == null) {
            throw new AuthException("未登录或 token 无效");
        }
        return u;
    }

    private String extractToken(String authorizationHeader) {
        if (authorizationHeader != null && authorizationHeader.startsWith("Bearer ")) {
            return authorizationHeader.substring(7);
        }
        return authorizationHeader;
    }
}
