package org.example.messagepostapp.test;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.example.messagepostapp.controller.CommentController;
import org.example.messagepostapp.model.Comment;
import org.example.messagepostapp.service.CommentService;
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
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(CommentController.class)
class CommentControllerTest {

    private static final String API = "/api/comments";
    private static final String USER_EMAIL = "ahveckovic@gmail.com";
    private static final String AUTHOR = "coolUser@gmail.com";
    private static final String COMMENT_ID = "c123";
    private static final String POST_ID = "p777";

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private CommentService commentService;

    @Autowired
    private ObjectMapper mapper;

    @Test
    @DisplayName("POST /api/comments — create comment")
    void createComment_ok() throws Exception {
        Comment payload = new Comment()
                .setPostId(POST_ID)
                .setBody("Nice post!");

        Comment saved = new Comment()
                .setId(COMMENT_ID)
                .setPostId(POST_ID)
                .setAuthor(USER_EMAIL)
                .setBody("Nice post!")
                .setCreatedAt(new Date());

        Mockito.when(commentService.createComment(any(Comment.class))).thenReturn(saved);

        mockMvc.perform(post(API)
                        .header("X-User-Email", USER_EMAIL)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(mapper.writeValueAsString(payload)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(COMMENT_ID))
                .andExpect(jsonPath("$.author").value(USER_EMAIL));

        ArgumentCaptor<Comment> captor = ArgumentCaptor.forClass(Comment.class);
        Mockito.verify(commentService).createComment(captor.capture());
        Comment sent = captor.getValue();
        assertEquals(sent.getAuthor(), USER_EMAIL);
        assertNotNull(sent.getCreatedAt());
    }

    @Test
    @DisplayName("GET /api/comments/{id} — get comment by id")
    void getComment_ok() throws Exception {
        Comment found = sampleComment().setId(COMMENT_ID);
        Mockito.when(commentService.getComment(COMMENT_ID)).thenReturn(found);

        mockMvc.perform(get(API + "/{id}", COMMENT_ID))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(COMMENT_ID))
                .andExpect(jsonPath("$.author").value(AUTHOR));
    }

    @Test
    @DisplayName("GET /api/comments/post/{postId} — get comments by the post")
    void getCommentsByPostId_ok() throws Exception {
        // Arrange
        Mockito.when(commentService.getCommentsByPostId(POST_ID))
                .thenReturn(List.of(sampleComment().setId("c1")));

        // Act + Assert
        mockMvc.perform(get(API + "/post/{postId}", POST_ID))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value("c1"));
    }

    @Test
    @DisplayName("PUT /api/comments/{id} — update comment")
    void updateComment_ok() throws Exception {
        // Arrange
        Comment updatePayload = new Comment()
                .setBody("edited");

        Comment updated = new Comment()
                .setId(COMMENT_ID)
                .setPostId(POST_ID)
                .setAuthor(USER_EMAIL)
                .setBody("edited")
                .setCreatedAt(new Date());

        Mockito.when(commentService.updateComment(any(Comment.class), eq(USER_EMAIL)))
                .thenReturn(updated);

        mockMvc.perform(put(API + "/{id}", COMMENT_ID)
                        .header("X-User-Email", USER_EMAIL)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(mapper.writeValueAsString(updatePayload)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(COMMENT_ID))
                .andExpect(jsonPath("$.author").value(USER_EMAIL))
                .andExpect(jsonPath("$.body").value("edited"));

        ArgumentCaptor<Comment> captor = ArgumentCaptor.forClass(Comment.class);
        Mockito.verify(commentService).updateComment(captor.capture(), eq(USER_EMAIL));
        Comment sent = captor.getValue();
        assertEquals(sent.getId(), COMMENT_ID);
        assertEquals(sent.getAuthor(), USER_EMAIL);
        assertNotNull(sent.getCreatedAt());
    }

    @Test
    @DisplayName("DELETE /api/comments/{id} — delete comment")
    void deleteComment_ok() throws Exception {
        mockMvc.perform(delete(API + "/{id}", COMMENT_ID)
                        .header("X-User-Email", USER_EMAIL))
                .andExpect(status().isNoContent());

        Mockito.verify(commentService).deleteComment(COMMENT_ID, USER_EMAIL);
    }

    @Test
    @DisplayName("DELETE /api/comments/all — delete all comments by user")
    void deleteAllComments_ok() throws Exception {
        mockMvc.perform(delete(API + "/all")
                        .header("X-User-Email", USER_EMAIL))
                .andExpect(status().isNoContent());

        Mockito.verify(commentService).deleteAllComments(USER_EMAIL);
    }

    @Test
    @DisplayName("GET /api/comments/author/{author} — get list by author")
    void getCommentsByAuthor_ok() throws Exception {
        Mockito.when(commentService.getCommentsByAuthor(AUTHOR))
                .thenReturn(List.of(sampleComment().setId("c2").setAuthor(AUTHOR)));

        mockMvc.perform(get(API + "/author/{author}", AUTHOR))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].author").value(AUTHOR));
    }

    @Test
    @DisplayName("GET /api/comments/post/{postId}/list — get list by postId")
    void getCommentsForPost_ok() throws Exception {
        Mockito.when(commentService.getCommentsForPost(POST_ID))
                .thenReturn(List.of(sampleComment().setId("c3")));

        mockMvc.perform(get(API + "/post/{postId}/list", POST_ID))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value("c3"));
    }

    @Test
    @DisplayName("DELETE /api/comments/force/{id} — force delete")
    void forceDeleteComment_ok() throws Exception {
        mockMvc.perform(delete(API + "/force/{id}", COMMENT_ID))
                .andExpect(status().isNoContent());

        Mockito.verify(commentService).forceDeleteComment(COMMENT_ID);
    }

    private Comment sampleComment() {
        return new Comment()
                .setPostId(POST_ID)
                .setAuthor(AUTHOR)
                .setBody("body")
                .setCreatedAt(new Date());
    }
}
