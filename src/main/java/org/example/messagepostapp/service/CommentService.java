package org.example.messagepostapp.service;

import org.example.messagepostapp.model.Comment;

import java.util.List;
import java.util.concurrent.ExecutionException;

public interface CommentService {

    Comment addComment(Comment comment);

    Comment createComment(Comment comment) throws ExecutionException, InterruptedException;

    List<Comment> getCommentsForPost(String postId);

    Comment getComment(String id) throws ExecutionException, InterruptedException;

    List<Comment> getCommentsByAuthor(String author) throws ExecutionException, InterruptedException;

    List<Comment> getCommentsByPostId(String postId) throws ExecutionException, InterruptedException;

    Comment updateComment(Comment comment, String currentUser)
            throws ExecutionException, InterruptedException, SecurityException;

    void deleteComment(String id, String currentUser)
            throws ExecutionException, InterruptedException, SecurityException;

    void deleteAllComments(String userEmail) throws ExecutionException, InterruptedException;

    void forceDeleteComment(String id) throws ExecutionException, InterruptedException;

    boolean isAuthorizedToUpdate(String commentId, String user) throws ExecutionException, InterruptedException;
}

