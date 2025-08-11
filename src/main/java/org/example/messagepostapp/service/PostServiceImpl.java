package org.example.messagepostapp.service;

import org.example.messagepostapp.dao.PostDao;
import org.example.messagepostapp.model.Post;

import java.util.List;
import java.util.concurrent.ExecutionException;

public class PostServiceImpl implements PostService {

    private final PostDao postDao;

    public PostServiceImpl(PostDao postDao) {
        this.postDao = postDao;
    }

    @Override
    public Post createPost(Post post) throws ExecutionException, InterruptedException {
        return postDao.createPost(post);
    }

    @Override
    public Post getPost(String id) throws ExecutionException, InterruptedException {
        return postDao.getPost(id);
    }

    @Override
    public List<Post> getAllPosts() throws ExecutionException, InterruptedException {
        return postDao.getAllPosts();
    }

    @Override
    public Post updatePost(Post post, String currentUser)
            throws ExecutionException, InterruptedException, SecurityException {
        if (!isAuthorizedToUpdate(post.getId(), currentUser)) {
            throw new SecurityException("User " + currentUser + " is not authorized to update post " + post.getId());
        }
        post.setAuthor(currentUser);
        return postDao.updatePost(post);
    }

    @Override
    public void deletePost(String id, String currentUser)
            throws ExecutionException, InterruptedException, SecurityException {
        if (!isAuthorizedToUpdate(id, currentUser)) {
            throw new SecurityException("User " + currentUser + " is not authorized to delete post " + id);
        }

        postDao.deletePost(id);
    }

    @Override
    public void deleteAllPosts() throws ExecutionException, InterruptedException {
        postDao.deleteAllPosts();
    }

    @Override
    public List<Post> getPostsByAuthor(String author) throws ExecutionException, InterruptedException {
        return postDao.getPostsByAuthor(author);
    }

    @Override
    public boolean isAuthorizedToUpdate(String postId, String user) throws ExecutionException, InterruptedException {
        Post post = postDao.getPost(postId);
        return post != null && post.getAuthor().equals(user);
    }
}
