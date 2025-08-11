package org.example.messagepostapp.service;

import org.example.messagepostapp.model.Post;

import java.util.List;
import java.util.concurrent.ExecutionException;


public interface PostService {

    List<Post> getAllPosts() throws ExecutionException, InterruptedException;

    List<Post> getPostsByAuthor(String author) throws ExecutionException, InterruptedException;

    Post getPost(String id) throws ExecutionException, InterruptedException;

    Post createPost(Post post) throws ExecutionException, InterruptedException;

    Post updatePost(Post post, String currentUser) throws ExecutionException, InterruptedException, SecurityException;

    void deletePost(String id, String currentUser) throws ExecutionException, InterruptedException, SecurityException;

    void deleteAllPosts() throws ExecutionException, InterruptedException, SecurityException;

    boolean isAuthorizedToUpdate(String postId, String user) throws ExecutionException, InterruptedException;
}