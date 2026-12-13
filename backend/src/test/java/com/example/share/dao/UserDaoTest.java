package com.example.share.dao;

import com.example.share.BaseIntegrationTest;
import com.example.share.model.User;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataAccessException;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

class UserDaoTest extends BaseIntegrationTest {

    @Autowired
    private UserDao userDao;

    @Test
    void insertAndFindById() {
        User u = new User();
        u.setUsername("alice");
        u.setPasswordHash("hash");
        u.setNickname("Alice");
        long id = userDao.insert(u);

        User found = userDao.findById(id);
        assertNotNull(found);
        assertEquals("alice", found.getUsername());
        assertEquals("Alice", found.getNickname());
    }

    @Test
    void findByUsernameHits() {
        User u = new User();
        u.setUsername("bob");
        u.setPasswordHash("hash");
        userDao.insert(u);

        assertNotNull(userDao.findByUsername("bob"));
        assertNotNull(userDao.findByUsername("bob").getUsername());
    }

    @Test
    void duplicateUsernameThrows() {
        User u1 = new User();
        u1.setUsername("carol");
        u1.setPasswordHash("h");
        userDao.insert(u1);

        User u2 = new User();
        u2.setUsername("carol");
        u2.setPasswordHash("h2");
        assertThrows(DataAccessException.class, () -> userDao.insert(u2));
    }

    @Test
    void updateChangesNickname() {
        User u = new User();
        u.setUsername("dave");
        u.setPasswordHash("h");
        u.setNickname("old");
        long id = userDao.insert(u);

        u.setId(id);
        u.setNickname("new");
        userDao.update(u);

        assertEquals("new", userDao.findById(id).getNickname());
    }
}
