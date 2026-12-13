package com.example.share.controller;

import com.example.share.BaseIntegrationTest;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class PostControllerTest extends BaseIntegrationTest {

    @Autowired
    private ObjectMapper objectMapper;

    private String registerAndLogin(String u) throws Exception {
        mockMvc.perform(post("/api/register")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"username\":\"" + u + "\",\"password\":\"pw\",\"nickname\":\"" + u + "\"}"));
        String body = mockMvc.perform(post("/api/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"username\":\"" + u + "\",\"password\":\"pw\"}"))
                .andReturn().getResponse().getContentAsString();
        return objectMapper.readTree(body).get("token").asText();
    }

    private long createPost(String token, String title, String content) throws Exception {
        String body = mockMvc.perform(post("/api/posts")
                        .contentType(MediaType.APPLICATION_JSON)
                        .header("Authorization", "Bearer " + token)
                        .content("{\"title\":\"" + title + "\",\"content\":\"" + content + "\"}"))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        return objectMapper.readTree(body).get("id").asLong();
    }

    @Test
    void createPostReturns201() throws Exception {
        String token = registerAndLogin("alice");
        mockMvc.perform(post("/api/posts")
                        .contentType(MediaType.APPLICATION_JSON)
                        .header("Authorization", "Bearer " + token)
                        .content("{\"title\":\"求高数资料\",\"content\":\"如题\"}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.title").value("求高数资料"));
    }

    @Test
    void listReturnsDescendingWithReplyCount() throws Exception {
        String token = registerAndLogin("bob");
        long p1 = createPost(token, "第一篇", "c1");
        long p2 = createPost(token, "第二篇", "c2");
        mockMvc.perform(post("/api/posts/" + p1 + "/replies")
                        .contentType(MediaType.APPLICATION_JSON)
                        .header("Authorization", "Bearer " + token)
                        .content("{\"content\":\"回复\"}"))
                .andExpect(status().isCreated());

        mockMvc.perform(get("/api/posts"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(p2))
                .andExpect(jsonPath("$[1].replyCount").value(1));
    }

    @Test
    void replyAppearsInDetail() throws Exception {
        String token = registerAndLogin("carol");
        long id = createPost(token, "帖子", "内容");
        mockMvc.perform(post("/api/posts/" + id + "/replies")
                        .contentType(MediaType.APPLICATION_JSON)
                        .header("Authorization", "Bearer " + token)
                        .content("{\"content\":\"这是回复\"}"))
                .andExpect(status().isCreated());

        mockMvc.perform(get("/api/posts/" + id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.replies.length()").value(1))
                .andExpect(jsonPath("$.replies[0].content").value("这是回复"));
    }

    @Test
    void contentWithUrlStoredAsIs() throws Exception {
        String token = registerAndLogin("dave");
        String url = "http://example.com/abc";
        long id = createPost(token, "外链", "看这里 " + url);
        mockMvc.perform(get("/api/posts/" + id))
                .andExpect(jsonPath("$.content").value("看这里 " + url));
    }
}
