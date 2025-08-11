package org.example.messagepostapp.dao;

import com.google.api.core.ApiFuture;
import com.google.cloud.firestore.*;
import org.example.messagepostapp.model.Comment;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutionException;

public class CommentDaoImpl implements CommentDao {

    private final Firestore firestore;
    private final CollectionReference commentsCollection;

    public CommentDaoImpl(Firestore firestore) {
        this.firestore = firestore;
        this.commentsCollection = firestore.collection("comments");
    }

    @Override
    public Comment createComment(Comment comment) throws ExecutionException, InterruptedException {
        DocumentReference docRef = commentsCollection.document();
        comment.setId(docRef.getId());
        ApiFuture<WriteResult> result = docRef.set(comment);
        result.get();
        return comment;
    }

    @Override
    public Comment getComment(String id) throws ExecutionException, InterruptedException {
        DocumentReference docRef = commentsCollection.document(id);
        ApiFuture<DocumentSnapshot> future = docRef.get();
        DocumentSnapshot document = future.get();
        
        if (document.exists()) {
            return document.toObject(Comment.class);
        } else {
            return null;
        }
    }

    @Override
    public List<Comment> getCommentsByPostId(String postId) throws ExecutionException, InterruptedException {
        Query query = commentsCollection.whereEqualTo("postId", postId);
        ApiFuture<QuerySnapshot> future = query.get();
        List<QueryDocumentSnapshot> documents = future.get().getDocuments();
        List<Comment> comments = new ArrayList<>();
        for (QueryDocumentSnapshot document : documents) {
            comments.add(document.toObject(Comment.class));
        }
        return comments;
    }

    @Override
    public Comment updateComment(Comment comment) throws ExecutionException, InterruptedException {
        DocumentReference docRef = commentsCollection.document(comment.getId());
        ApiFuture<WriteResult> result = docRef.set(comment);
        result.get();
        return comment;
    }

    @Override
    public void deleteComment(String id) throws ExecutionException, InterruptedException {
        DocumentReference docRef = commentsCollection.document(id);
        ApiFuture<WriteResult> result = docRef.delete();
        result.get();
    }

    @Override
    public void deleteAllComments(String userEmail) throws ExecutionException, InterruptedException {
        ApiFuture<QuerySnapshot> future = commentsCollection
                .whereEqualTo("author", userEmail)
                .get();

        List<QueryDocumentSnapshot> documents = future.get().getDocuments();

        for (QueryDocumentSnapshot document : documents) {
            commentsCollection.document(document.getId()).delete();
        }
    }

    @Override
    public List<Comment> getCommentsByAuthor(String author) throws ExecutionException, InterruptedException {
        Query query = commentsCollection.whereEqualTo("author", author);
        ApiFuture<QuerySnapshot> future = query.get();
        List<QueryDocumentSnapshot> documents = future.get().getDocuments();
        
        List<Comment> comments = new ArrayList<>();
        for (QueryDocumentSnapshot document : documents) {
            comments.add(document.toObject(Comment.class));
        }
        return comments;
    }

    public void forceDeleteComment(String id) throws ExecutionException, InterruptedException {
        commentsCollection.document(id).delete().get();
    }
}