package org.example.messagepostapp.dao;

import org.example.messagepostapp.model.Post;

import java.util.List;
import java.util.concurrent.ExecutionException;

public interface PostDao {

    Post createPost(Post post) throws ExecutionException, InterruptedException;

    Post getPost(String id) throws ExecutionException, InterruptedException;

    List<Post> getAllPosts() throws ExecutionException, InterruptedException;

    List<Post> getPostsByAuthor(String author) throws ExecutionException, InterruptedException;

    Post updatePost(Post post) throws ExecutionException, InterruptedException;

    void deletePost(String id) throws ExecutionException, InterruptedException;

    void deleteAllPosts() throws ExecutionException, InterruptedException;
}