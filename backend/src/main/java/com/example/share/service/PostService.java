package com.example.share.service;

import com.example.share.dao.MaterialDao;
import com.example.share.dao.PostDao;
import com.example.share.dao.ReplyDao;
import com.example.share.exception.NotFoundException;
import com.example.share.model.Material;
import com.example.share.model.Post;
import com.example.share.model.Reply;
import com.example.share.model.User;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class PostService {

    private final PostDao postDao;
    private final ReplyDao replyDao;
    private final MaterialDao materialDao;

    public PostService(PostDao postDao, ReplyDao replyDao, MaterialDao materialDao) {
        this.postDao = postDao;
        this.replyDao = replyDao;
        this.materialDao = materialDao;
    }

    public Post createPost(String title, String content, List<Long> materialIds, User author) {
        Post p = new Post();
        p.setAuthorId(author.getId());
        p.setTitle(title);
        p.setContent(content);
        long id = postDao.insert(p);
        if (materialIds != null) {
            for (Long mid : materialIds) {
                postDao.addMaterial(id, mid, author.getId());
            }
        }
        return postDao.findById(id);
    }

    public List<Material> listMaterials(long postId) {
        return materialDao.listByPost(postId);
    }

    public List<Post> list() {
        return postDao.list();
    }

    public Post getPost(long id) {
        Post p = postDao.findById(id);
        if (p == null) {
            throw new NotFoundException("帖子不存在");
        }
        return p;
    }

    public Reply addReply(long postId, String content, User author) {
        if (postDao.findById(postId) == null) {
            throw new NotFoundException("帖子不存在");
        }
        Reply r = new Reply();
        r.setPostId(postId);
        r.setAuthorId(author.getId());
        r.setContent(content);
        long id = replyDao.insert(r);
        r.setId(id);
        r.setAuthorName(author.getNickname());
        return r;
    }

    public List<Reply> listReplies(long postId) {
        return replyDao.listByPost(postId);
    }
}
