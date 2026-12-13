package com.example.share.controller;

import com.example.share.BaseIntegrationTest;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.web.servlet.MvcResult;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class MaterialControllerTest extends BaseIntegrationTest {

    @Autowired
    private ObjectMapper objectMapper;

    private String registerAndLogin(String u) throws Exception {
        mockMvc.perform(post("/api/register")
                .contentType("application/json")
                .content("{\"username\":\"" + u + "\",\"password\":\"pw\",\"nickname\":\"" + u + "\"}"));
        String body = mockMvc.perform(post("/api/login")
                        .contentType("application/json")
                        .content("{\"username\":\"" + u + "\",\"password\":\"pw\"}"))
                .andReturn().getResponse().getContentAsString();
        return objectMapper.readTree(body).get("token").asText();
    }

    private long upload(String token, String title, String category) throws Exception {
        MockMultipartFile file = new MockMultipartFile("file", "doc.pdf", "application/pdf",
                "hello world".getBytes());
        String body = mockMvc.perform(multipart("/api/materials/upload")
                        .file(file)
                        .param("title", title)
                        .param("description", "desc")
                        .param("category", category)
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        return objectMapper.readTree(body).get("id").asLong();
    }

    @Test
    void uploadReturns201AndFileStored() throws Exception {
        String token = registerAndLogin("alice");
        MockMultipartFile file = new MockMultipartFile("file", "doc.pdf", "application/pdf",
                "hello world".getBytes());
        mockMvc.perform(multipart("/api/materials/upload")
                        .file(file)
                        .param("title", "高数笔记")
                        .param("category", "高数")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.title").value("高数笔记"))
                .andExpect(jsonPath("$.originalName").value("doc.pdf"));
    }

    @Test
    void getByIdReturnsMaterial() throws Exception {
        String token = registerAndLogin("bob");
        long id = upload(token, "英语资料", "英语");
        mockMvc.perform(get("/api/materials/" + id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title").value("英语资料"));
    }

    @Test
    void downloadReturnsSameBytes() throws Exception {
        String token = registerAndLogin("carol");
        MockMultipartFile file = new MockMultipartFile("file", "doc.pdf", "application/pdf",
                "hello world".getBytes());
        String body = mockMvc.perform(multipart("/api/materials/upload")
                        .file(file).param("title", "t").param("category", "c")
                        .header("Authorization", "Bearer " + token))
                .andReturn().getResponse().getContentAsString();
        long id = objectMapper.readTree(body).get("id").asLong();

        MvcResult res = mockMvc.perform(get("/api/materials/" + id + "/download"))
                .andExpect(status().isOk())
                .andReturn();
        assertArrayEquals("hello world".getBytes(), res.getResponse().getContentAsByteArray());
    }

    @Test
    void getNonexistentReturns404() throws Exception {
        mockMvc.perform(get("/api/materials/999999"))
                .andExpect(status().isNotFound());
    }

    @Test
    void listFiltersByCategory() throws Exception {
        String token = registerAndLogin("dave");
        upload(token, "高数A", "高数");
        upload(token, "英语B", "英语");
        mockMvc.perform(get("/api/materials").param("category", "高数"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].category").value("高数"));
    }
}
