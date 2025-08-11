package org.example.messagepostapp.controller;

import org.example.messagepostapp.model.Comment;
import org.example.messagepostapp.service.CommentService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Date;
import java.util.List;
import java.util.concurrent.ExecutionException;

@RestController
@RequestMapping("/api/comments")
public class CommentController {

    private final CommentService commentService;

    public CommentController(CommentService commentService) {
        this.commentService = commentService;
    }

    @PostMapping
    public ResponseEntity<Comment> createComment(
            @RequestBody Comment comment,
            @RequestHeader("X-User-Email") String userEmail
    ) throws ExecutionException, InterruptedException {
        comment
                .setAuthor(userEmail)
                .setCreatedAt(new Date());
        return ResponseEntity.ok(commentService.createComment(comment));
    }

    @GetMapping("/{id}")
    public ResponseEntity<Comment> getComment(@PathVariable String id) throws ExecutionException, InterruptedException {
        return ResponseEntity.ok(commentService.getComment(id));
    }

    @GetMapping("/post/{postId}")
    public ResponseEntity<List<Comment>> getCommentsByPostId(@PathVariable String postId)
            throws ExecutionException, InterruptedException {
        return ResponseEntity.ok(commentService.getCommentsByPostId(postId));
    }

    @PutMapping("/{id}")
    public ResponseEntity<Comment> updateComment(
            @PathVariable String id,
            @RequestBody Comment comment,
            @RequestHeader("X-User-Email") String userEmail
    ) throws ExecutionException, InterruptedException {
        comment
                .setId(id)
                .setAuthor(userEmail)
                .setCreatedAt(new Date());

        return ResponseEntity.ok(commentService.updateComment(comment, userEmail));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteComment(
            @PathVariable String id,
            @RequestHeader("X-User-Email") String userEmail
    ) throws ExecutionException, InterruptedException {
        commentService.deleteComment(id, userEmail);
        return ResponseEntity.noContent().build();
    }

    @DeleteMapping("/all")
    public ResponseEntity<Void> deleteAllComments(@RequestHeader("X-User-Email") String userEmail)
            throws ExecutionException, InterruptedException {
        commentService.deleteAllComments(userEmail);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/author/{author}")
    public ResponseEntity<List<Comment>> getCommentsByAuthor(@PathVariable String author)
            throws ExecutionException, InterruptedException {
        return ResponseEntity.ok(commentService.getCommentsByAuthor(author));
    }

    @GetMapping("/post/{postId}/list")
    public ResponseEntity<List<Comment>> getCommentsForPost(@PathVariable String postId) {
        return ResponseEntity.ok(commentService.getCommentsForPost(postId));
    }

    @PostMapping("/add")
    public ResponseEntity<Comment> addComment(@RequestBody Comment comment) {
        return ResponseEntity.ok(commentService.addComment(comment));
    }

    @DeleteMapping("/force/{id}")
    public ResponseEntity<Void> forceDeleteComment(@PathVariable String id)
            throws ExecutionException, InterruptedException {
        commentService.forceDeleteComment(id);
        return ResponseEntity.noContent().build();
    }
}
