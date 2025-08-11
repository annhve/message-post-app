package org.example.messagepostapp.controller;

import org.example.messagepostapp.model.Post;
import org.example.messagepostapp.service.PostService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Date;
import java.util.List;
import java.util.concurrent.ExecutionException;

@RestController
@RequestMapping("/api/posts")
public class PostController {

    private final PostService postService;

    public PostController(PostService postService) {
        this.postService = postService;
    }

    @PostMapping
    public ResponseEntity<Post> createPost(@RequestBody Post post, @RequestHeader("X-User-Email") String userEmail)
            throws ExecutionException, InterruptedException {
        post
                .setAuthor(userEmail)
                .setCreatedAt(new Date());
        return ResponseEntity.ok(postService.createPost(post));
    }

    @GetMapping("/{id}")
    public ResponseEntity<Post> getPost(@PathVariable String id) throws ExecutionException, InterruptedException {
        return ResponseEntity.ok(postService.getPost(id));
    }

    @GetMapping
    public ResponseEntity<List<Post>> getAllPosts() throws ExecutionException, InterruptedException {
        return ResponseEntity.ok(postService.getAllPosts());
    }

    @PutMapping("/{id}")
    public ResponseEntity<Post> updatePost(
            @PathVariable String id,
            @RequestBody Post post,
            @RequestHeader("X-User-Email") String userEmail
    ) throws ExecutionException, InterruptedException {
        post
                .setId(id)
                .setAuthor(userEmail)
                .setUpdatedAt(new Date());
        return ResponseEntity.ok(postService.updatePost(post, userEmail));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deletePost(
            @PathVariable String id,
            @RequestHeader("X-User-Email") String userEmail
    ) throws ExecutionException, InterruptedException {
        postService.deletePost(id, userEmail);
        return ResponseEntity.noContent().build();
    }

    @DeleteMapping("/all")
    public ResponseEntity<Void> deleteAll() throws ExecutionException, InterruptedException {
        postService.deleteAllPosts();
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/author/{author}")
    public ResponseEntity<List<Post>> getPostsByAuthor(@PathVariable String author)
            throws ExecutionException, InterruptedException {
        return ResponseEntity.ok(postService.getPostsByAuthor(author));
    }
}
