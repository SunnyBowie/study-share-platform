package com.example.share.controller;

import com.example.share.BaseIntegrationTest;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockMultipartFile;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class UserControllerTest extends BaseIntegrationTest {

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

    private long getUserId(String token) throws Exception {
        String body = mockMvc.perform(get("/api/user/me").header("Authorization", "Bearer " + token))
                .andReturn().getResponse().getContentAsString();
        return objectMapper.readTree(body).get("id").asLong();
    }

    private void createPost(String token, String title) throws Exception {
        mockMvc.perform(post("/api/posts")
                .contentType(MediaType.APPLICATION_JSON)
                .header("Authorization", "Bearer " + token)
                .content("{\"title\":\"" + title + "\",\"content\":\"c\"}"));
    }

    private void upload(String token, String title) throws Exception {
        MockMultipartFile file = new MockMultipartFile("file", "d.pdf", "application/pdf", "x".getBytes());
        mockMvc.perform(multipart("/api/materials/upload")
                .file(file).param("title", title).param("category", "c")
                .header("Authorization", "Bearer " + token));
    }

    @Test
    void getUserReturnsCounts() throws Exception {
        String token = registerAndLogin("alice");
        upload(token, "a");
        upload(token, "b");
        createPost(token, "帖子");
        long id = getUserId(token);

        mockMvc.perform(get("/api/user/" + id))
                .andExpect(jsonPath("$.nickname").value("alice"))
                .andExpect(jsonPath("$.materialCount").value(2))
                .andExpect(jsonPath("$.postCount").value(1));
    }

    @Test
    void getUserPostsReturnsOnlyTheirPosts() throws Exception {
        String tokenA = registerAndLogin("alice");
        String tokenB = registerAndLogin("bob");
        createPost(tokenA, "A的帖子");
        createPost(tokenB, "B的帖子");
        long aid = getUserId(tokenA);

        mockMvc.perform(get("/api/users/" + aid + "/posts"))
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].title").value("A的帖子"));
    }

    @Test
    void updateMeChangesNickname() throws Exception {
        String token = registerAndLogin("carol");
        mockMvc.perform(put("/api/user/me")
                        .contentType(MediaType.APPLICATION_JSON)
                        .header("Authorization", "Bearer " + token)
                        .content("{\"nickname\":\"新昵称\",\"bio\":\"新简介\"}"))
                .andExpect(status().isOk());

        mockMvc.perform(get("/api/user/me").header("Authorization", "Bearer " + token))
                .andExpect(jsonPath("$.nickname").value("新昵称"));
    }

    @Test
    void changePassword() throws Exception {
        String token = registerAndLogin("dave");
        mockMvc.perform(put("/api/user/me")
                        .contentType(MediaType.APPLICATION_JSON)
                        .header("Authorization", "Bearer " + token)
                        .content("{\"password\":\"newpw\"}"))
                .andExpect(status().isOk());

        mockMvc.perform(post("/api/login").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"username\":\"dave\",\"password\":\"pw\"}"))
                .andExpect(status().isUnauthorized());
        mockMvc.perform(post("/api/login").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"username\":\"dave\",\"password\":\"newpw\"}"))
                .andExpect(status().isOk());
    }

    @Test
    void meReturnsCounts() throws Exception {
        String token = registerAndLogin("eve");
        upload(token, "a");
        createPost(token, "帖子");
        mockMvc.perform(get("/api/user/me").header("Authorization", "Bearer " + token))
                .andExpect(jsonPath("$.materialCount").value(1))
                .andExpect(jsonPath("$.postCount").value(1));
    }
}
