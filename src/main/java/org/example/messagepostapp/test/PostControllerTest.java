package org.example.messagepostapp.test;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.example.messagepostapp.controller.PostController;
import org.example.messagepostapp.model.Post;
import org.example.messagepostapp.service.PostService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Date;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(PostController.class)
class PostControllerTest {

    private static final String API = "/api/posts";
    private static final String USER_EMAIL = "ahveckovic@gmail.com";
    private static final String OTHER_EMAIL = "user@mail.com";
    private static final String POST_ID = "post123";

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private PostService postService;

    @Autowired
    private ObjectMapper mapper;

    @Test
    @DisplayName("GET /api/posts — return list of posts")
    void getAllPosts_ok() throws Exception {
        Post post = samplePost().setId("id1");
        Mockito.when(postService.getAllPosts()).thenReturn(List.of(post));

        mockMvc.perform(get(API))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value("id1"))
                .andExpect(jsonPath("$[0].author").value(OTHER_EMAIL));
    }

    @Test
    @DisplayName("POST /api/posts — create post")
    void createPost_ok() throws Exception {
        Post input = new Post()
                .setSubject("Hello")
                .setBody("World");

        Post saved = samplePost()
                .setId("newId")
                .setAuthor(USER_EMAIL);

        Mockito.when(postService.createPost(any(Post.class))).thenReturn(saved);

        mockMvc.perform(post(API)
                        .header("X-User-Email", USER_EMAIL)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(mapper.writeValueAsString(input)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value("newId"))
                .andExpect(jsonPath("$.author").value(USER_EMAIL));

        ArgumentCaptor<Post> captor = ArgumentCaptor.forClass(Post.class);
        Mockito.verify(postService).createPost(captor.capture());
        assertEquals(captor.getValue().getAuthor(), USER_EMAIL);
    }

    @Test
    @DisplayName("PUT /api/posts/{id} — update post")
    void updatePost_ok() throws Exception {
        Post updatePayload = new Post()
                .setSubject("upd")
                .setBody("upd body");

        Post updated = new Post()
                .setId(POST_ID)
                .setAuthor(USER_EMAIL)
                .setSubject("upd")
                .setBody("upd body")
                .setUpdatedAt(new Date());

        Mockito.when(postService.updatePost(any(Post.class), eq(USER_EMAIL)))
                .thenReturn(updated);

        mockMvc.perform(put(API + "/{id}", POST_ID)
                        .header("X-User-Email", USER_EMAIL)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(mapper.writeValueAsString(updatePayload)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(POST_ID))
                .andExpect(jsonPath("$.subject").value("upd"));

        ArgumentCaptor<Post> captor = ArgumentCaptor.forClass(Post.class);
        Mockito.verify(postService).updatePost(captor.capture(), eq(USER_EMAIL));
        assertEquals(captor.getValue().getId(), POST_ID);
    }

    @Test
    @DisplayName("DELETE /api/posts/{id} — delete post")
    void deletePost_ok() throws Exception {
        mockMvc.perform(delete(API + "/{id}", POST_ID)
                        .header("X-User-Email", USER_EMAIL))
                .andExpect(status().isNoContent());

        Mockito.verify(postService).deletePost(POST_ID, USER_EMAIL);
    }

    private Post samplePost() {
        return new Post()
                .setAuthor(OTHER_EMAIL)
                .setSubject("subj")
                .setBody("body")
                .setCreatedAt(new Date());
    }
}