package org.example.messagepostapp.config;

import com.google.cloud.firestore.Firestore;
import org.example.messagepostapp.dao.CommentDao;
import org.example.messagepostapp.dao.CommentDaoImpl;
import org.example.messagepostapp.dao.PostDao;
import org.example.messagepostapp.dao.PostDaoImpl;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class DaoConfig {

    @Bean
    public PostDao postDao(Firestore firestore) {
        return new PostDaoImpl(firestore);
    }

    @Bean
    public CommentDao commentDao(Firestore firestore) {
        return new CommentDaoImpl(firestore);
    }
}
