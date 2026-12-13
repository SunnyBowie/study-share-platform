package com.example.share.controller;

import com.example.share.BaseIntegrationTest;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockMultipartFile;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class LinkAndSaveTest extends BaseIntegrationTest {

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

    private long upload(String token, String title) throws Exception {
        MockMultipartFile file = new MockMultipartFile("file", "doc.pdf", "application/pdf", "data".getBytes());
        String body = mockMvc.perform(multipart("/api/materials/upload")
                        .file(file).param("title", title).param("category", "c")
                        .header("Authorization", "Bearer " + token))
                .andReturn().getResponse().getContentAsString();
        return objectMapper.readTree(body).get("id").asLong();
    }

    @Test
    void postWithMaterialIdsShowsMaterialsInDetail() throws Exception {
        String token = registerAndLogin("alice");
        long mid = upload(token, "高数资料");
        String body = mockMvc.perform(post("/api/posts")
                        .contentType(MediaType.APPLICATION_JSON)
                        .header("Authorization", "Bearer " + token)
                        .content("{\"title\":\"分享\",\"content\":\"c\",\"materialIds\":[" + mid + "]}"))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        long pid = objectMapper.readTree(body).get("id").asLong();

        mockMvc.perform(get("/api/posts/" + pid))
                .andExpect(jsonPath("$.materials.length()").value(1))
                .andExpect(jsonPath("$.materials[0].title").value("高数资料"));
    }

    @Test
    void saveIsIdempotent() throws Exception {
        String token = registerAndLogin("bob");
        long mid = upload(token, "资料");
        mockMvc.perform(post("/api/materials/" + mid + "/save").header("Authorization", "Bearer " + token))
                .andExpect(status().isOk());
        mockMvc.perform(post("/api/materials/" + mid + "/save").header("Authorization", "Bearer " + token))
                .andExpect(status().isOk());
        mockMvc.perform(get("/api/user/me/library").header("Authorization", "Bearer " + token))
                .andExpect(jsonPath("$.length()").value(1));
    }

    @Test
    void libraryContainsUploadedAndSaved() throws Exception {
        String tokenA = registerAndLogin("alice");
        String tokenB = registerAndLogin("bob");
        long mid = upload(tokenA, "A的资料");
        mockMvc.perform(post("/api/materials/" + mid + "/save").header("Authorization", "Bearer " + tokenB))
                .andExpect(status().isOk());
        upload(tokenB, "B自己的资料");

        mockMvc.perform(get("/api/user/me/library").header("Authorization", "Bearer " + tokenB))
                .andExpect(jsonPath("$.length()").value(2));
    }

    @Test
    void unsaveRemovesFromLibrary() throws Exception {
        String tokenA = registerAndLogin("alice");
        String tokenB = registerAndLogin("bob");
        long mid = upload(tokenA, "A资料");
        mockMvc.perform(post("/api/materials/" + mid + "/save").header("Authorization", "Bearer " + tokenB));

        mockMvc.perform(delete("/api/materials/" + mid + "/save").header("Authorization", "Bearer " + tokenB))
                .andExpect(status().isOk());
        mockMvc.perform(get("/api/user/me/library").header("Authorization", "Bearer " + tokenB))
                .andExpect(jsonPath("$.length()").value(0));
    }
}
