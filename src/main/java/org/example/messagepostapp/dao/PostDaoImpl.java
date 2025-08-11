package org.example.messagepostapp.dao;

import com.google.api.core.ApiFuture;
import com.google.cloud.firestore.*;
import org.example.messagepostapp.model.Post;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.concurrent.ExecutionException;

public class PostDaoImpl implements PostDao {

    private final Firestore firestore;
    private final CollectionReference postsCollection;

    public PostDaoImpl(Firestore firestore) {
        this.firestore = firestore;
        this.postsCollection = firestore.collection("posts");
    }

    @Override
    public Post createPost(Post post) throws ExecutionException, InterruptedException {
        DocumentReference docRef = postsCollection.document();
        post.setId(docRef.getId());
        ApiFuture<WriteResult> result = docRef.set(post);
        result.get();
        return post;
    }

    @Override
    public Post getPost(String id) throws ExecutionException, InterruptedException {
        DocumentReference docRef = postsCollection.document(id);
        ApiFuture<DocumentSnapshot> future = docRef.get();
        DocumentSnapshot document = future.get();

        if (document.exists()) {
            return document.toObject(Post.class);
        } else {
            return null;
        }
    }

    @Override
    public List<Post> getAllPosts() throws ExecutionException, InterruptedException {
        ApiFuture<QuerySnapshot> future = postsCollection.get();
        List<QueryDocumentSnapshot> documents = future.get().getDocuments();

        List<Post> posts = new ArrayList<>();
        for (QueryDocumentSnapshot document : documents) {
            Post post = new Post();
            post.setId(document.getId());
            post.setAuthor(document.getString("author"));
            post.setSubject(document.getString("subject"));
            post.setBody(document.getString("body"));
            post.setCreatedAt(document.getDate("createdAt"));
            post.setUpdatedAt(document.getDate("updatedAt"));
            posts.add(post);
        }
        return posts;
    }

    @Override
    public Post updatePost(Post post) throws ExecutionException, InterruptedException {
        DocumentReference docRef = postsCollection.document(post.getId());
        DocumentSnapshot snapshot = docRef.get().get();

        if (snapshot.exists()) {
            Date existingCreatedAt = snapshot.getDate("createdAt");
            post.setCreatedAt(existingCreatedAt);
        }

        post.setUpdatedAt(new Date());
        docRef.set(post).get();

        return post;
    }

    @Override
    public void deletePost(String id) throws ExecutionException, InterruptedException {
        DocumentReference docRef = postsCollection.document(id);
        ApiFuture<WriteResult> result = docRef.delete();
        result.get();
    }

    @Override
    public void deleteAllPosts() throws ExecutionException, InterruptedException {
        ApiFuture<QuerySnapshot> future = firestore.collection("posts").get();
        List<QueryDocumentSnapshot> documents = future.get().getDocuments();
        for (DocumentSnapshot document : documents) {
            document.getReference().delete();
        }
    }


    @Override
    public List<Post> getPostsByAuthor(String author) throws ExecutionException, InterruptedException {
        Query query = postsCollection.whereEqualTo("author", author);
        ApiFuture<QuerySnapshot> future = query.get();
        List<QueryDocumentSnapshot> documents = future.get().getDocuments();
        
        List<Post> posts = new ArrayList<>();
        for (QueryDocumentSnapshot document : documents) {
            posts.add(document.toObject(Post.class));
        }
        
        return posts;
    }
}