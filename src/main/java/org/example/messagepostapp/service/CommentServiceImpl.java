package org.example.messagepostapp.service;

import org.example.messagepostapp.dao.CommentDao;
import org.example.messagepostapp.model.Comment;
import org.example.messagepostapp.integration.pubsub.PubSubService;

import java.util.List;
import java.util.concurrent.ExecutionException;
import java.util.logging.Logger;

public class CommentServiceImpl implements CommentService {

    private static final Logger logger = Logger.getLogger(CommentServiceImpl.class.getName());
    private final CommentDao commentDao;
    private final PubSubService pubSubService;

    public CommentServiceImpl(CommentDao commentDao, PubSubService pubSubService ) {
        this.commentDao = commentDao;
        this.pubSubService = pubSubService;
    }

    @Override
    public List<Comment> getCommentsForPost(String postId) {
        try {
            return commentDao.getCommentsByPostId(postId);
        } catch (InterruptedException | ExecutionException e) {
            logger.severe("Failed to fetch comments for post: " + e.getMessage());
            return List.of();
        }
    }

    @Override
    public Comment addComment(Comment comment) {
        try {
            return commentDao.createComment(comment);
        } catch (InterruptedException | ExecutionException e) {
            logger.severe("Failed to add comment: " + e.getMessage());
            return null;
        }
    }

    @Override
    public Comment createComment(Comment comment) throws ExecutionException, InterruptedException {
        Comment createdComment = commentDao.createComment(comment);
        pubSubService.publishComment(createdComment.getAuthor(), createdComment.getBody(), createdComment.getPostId());
        return createdComment;
    }

    @Override
    public Comment getComment(String id) throws ExecutionException, InterruptedException {
        return commentDao.getComment(id);
    }

    @Override
    public List<Comment> getCommentsByPostId(String postId) throws ExecutionException, InterruptedException {
        return commentDao.getCommentsByPostId(postId);
    }

    @Override
    public Comment updateComment(Comment comment, String currentUser)
            throws ExecutionException, InterruptedException, SecurityException {
        if (!isAuthorizedToUpdate(comment.getId(), currentUser)) {
            throw new SecurityException(
                    "User " + currentUser + " is not authorized to update comment " + comment.getId()
            );
        }

        return commentDao.updateComment(comment);
    }

    @Override
    public void deleteComment(String id, String currentUser)
            throws ExecutionException, InterruptedException, SecurityException {
        if (!isAuthorizedToUpdate(id, currentUser)) {
            throw new SecurityException("User " + currentUser + " is not authorized to delete comment " + id);
        }

        commentDao.deleteComment(id);
    }

    @Override
    public void deleteAllComments(String userEmail) throws ExecutionException, InterruptedException {
        commentDao.deleteAllComments(userEmail);
    }

    @Override
    public List<Comment> getCommentsByAuthor(String author) throws ExecutionException, InterruptedException {
        return commentDao.getCommentsByAuthor(author);
    }

    @Override
    public boolean isAuthorizedToUpdate(String commentId, String user) throws ExecutionException, InterruptedException {
        Comment comment = commentDao.getComment(commentId);

        return comment != null && comment.getAuthor().equals(user);
    }

    public void forceDeleteComment(String id) throws ExecutionException, InterruptedException {
        commentDao.forceDeleteComment(id);
    }
}
