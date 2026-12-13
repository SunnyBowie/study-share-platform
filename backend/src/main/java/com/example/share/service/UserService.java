package com.example.share.service;

import com.example.share.dao.PostDao;
import com.example.share.dao.UserDao;
import com.example.share.exception.NotFoundException;
import com.example.share.model.Post;
import com.example.share.model.User;
import com.example.share.util.PasswordHasher;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class UserService {

    private final UserDao userDao;
    private final PostDao postDao;

    public UserService(UserDao userDao, PostDao postDao) {
        this.userDao = userDao;
        this.postDao = postDao;
    }

    public User getUser(long id) {
        User u = userDao.findById(id);
        if (u == null) {
            throw new NotFoundException("用户不存在");
        }
        return u;
    }

    public User updateProfile(long id, String nickname, String bio, String password) {
        User u = getUser(id);
        if (nickname != null && !nickname.isEmpty()) {
            u.setNickname(nickname);
        }
        if (bio != null) {
            u.setBio(bio);
        }
        if (password != null && !password.isEmpty()) {
            u.setPasswordHash(PasswordHasher.hash(password));
        }
        userDao.update(u);
        return userDao.findById(id);
    }

    public List<Post> listPosts(long userId) {
        getUser(userId);
        return postDao.listByAuthor(userId);
    }

    public long countMaterials(long userId) {
        return userDao.countMaterials(userId);
    }

    public long countPosts(long userId) {
        return userDao.countPosts(userId);
    }
}
