package org.example.messagepostapp.integration.pubsub;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.google.api.core.ApiFuture;
import com.google.cloud.pubsub.v1.Publisher;
import com.google.protobuf.ByteString;
import com.google.pubsub.v1.ProjectTopicName;
import com.google.pubsub.v1.PubsubMessage;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.annotation.PostConstruct;
import javax.annotation.PreDestroy;
import java.io.IOException;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.ExecutionException;
import java.util.logging.Logger;

@Service
public class PubSubService {

    private static final Logger logger = Logger.getLogger(PubSubService.class.getName());

    @Value("${gcp.project-id}")
    private String projectId;

    @Value("${gcp.pubsub.topic}")
    private String topicId;

    private Publisher publisher;
    private final ObjectMapper objectMapper = new ObjectMapper();

    @PostConstruct
    public void init() throws IOException {
        ProjectTopicName topicName = ProjectTopicName.of(projectId, topicId);
        publisher = Publisher.newBuilder(topicName).build();
        logger.info("PubSub publisher initialized for topic: " + topicId);
    }

    public void publishComment(String email, String body, String postId) {
        try {
            Map<String, Object> payload = new HashMap<>();
            payload.put("email", email);
            payload.put("body", body);
            payload.put("timestamp", new Date().toString());
            payload.put("post_id", postId);

            String json = objectMapper.writeValueAsString(payload);

            ByteString data = ByteString.copyFromUtf8(json);
            PubsubMessage pubsubMessage = PubsubMessage.newBuilder().setData(data).build();

            ApiFuture<String> future = publisher.publish(pubsubMessage);
            String messageId = future.get();
            logger.info("Published comment message with ID: " + messageId);
        } catch (IOException | InterruptedException | ExecutionException e) {
            logger.severe("Error publishing comment to PubSub: " + e.getMessage());
            Thread.currentThread().interrupt();
        }
    }

    @PreDestroy
    public void shutdown() {
        if (publisher != null) {
            try {
                publisher.shutdown();
                logger.info("PubSub publisher shutdown.");
            } catch (Exception e) {
                logger.warning("Error shutting down PubSub publisher: " + e.getMessage());
            }
        }
    }
}
