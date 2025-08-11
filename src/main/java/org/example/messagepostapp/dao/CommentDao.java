package org.example.messagepostapp.dao;

import org.example.messagepostapp.model.Comment;

import java.util.List;
import java.util.concurrent.ExecutionException;

public interface CommentDao {

    Comment createComment(Comment comment) throws ExecutionException, InterruptedException;

    Comment getComment(String id) throws ExecutionException, InterruptedException;

    List<Comment> getCommentsByPostId(String postId) throws ExecutionException, InterruptedException;

    List<Comment> getCommentsByAuthor(String author) throws ExecutionException, InterruptedException;

    Comment updateComment(Comment comment) throws ExecutionException, InterruptedException;

    void deleteComment(String id) throws ExecutionException, InterruptedException;

    void deleteAllComments(String userEmail) throws ExecutionException, InterruptedException;

    void forceDeleteComment(String id) throws ExecutionException, InterruptedException;
}