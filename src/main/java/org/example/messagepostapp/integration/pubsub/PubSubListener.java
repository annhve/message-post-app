package org.example.messagepostapp.integration.pubsub;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.google.cloud.spring.pubsub.core.subscriber.PubSubSubscriberTemplate;
import com.google.cloud.spring.pubsub.support.BasicAcknowledgeablePubsubMessage;
import org.example.messagepostapp.integration.bigquery.BigQueryService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;

import javax.annotation.PostConstruct;
import java.util.logging.Logger;

@Configuration
public class PubSubListener {

    private static final Logger logger = Logger.getLogger(PubSubListener.class.getName());

    private final BigQueryService bigQueryService;
    private final PubSubSubscriberTemplate subscriberTemplate;
    private final ObjectMapper mapper = new ObjectMapper();

    @Value("${spring.cloud.gcp.pubsub.subscription-name}")
    private String subscriptionName;

    public PubSubListener(BigQueryService bigQueryService, PubSubSubscriberTemplate subscriberTemplate) {
        this.bigQueryService = bigQueryService;
        this.subscriberTemplate = subscriberTemplate;
    }

    @PostConstruct
    public void subscribe() {
        subscriberTemplate.subscribe(subscriptionName, this::handleMessage);
        logger.info("Pub/Sub subscriber initialized with subscription: " + subscriptionName);
    }

    private void handleMessage(BasicAcknowledgeablePubsubMessage message) {
        try {
            String payload = message.getPubsubMessage().getData().toStringUtf8();

            if (payload == null || !payload.trim().startsWith("{")) {
                logger.warning("Skipping non-JSON message: " + payload);
                message.ack();
                return;
            }

            JsonNode json = mapper.readTree(payload);

            String email = json.path("email").asText(null);
            String body  = json.path("body").asText(null);
            String postId = json.path("post_id").asText(null);

            if (email == null || body == null || postId == null) {
                logger.warning("Missing required fields (email/body/post_id). Payload: " + payload);
                message.ack();
                return;
            }

            bigQueryService.insertCommentData(email, body, postId);
            message.ack();

        } catch (Exception e) {
            logger.severe("Error processing PubSub message: " + e.getMessage());
            message.nack();
        }
    }
}
