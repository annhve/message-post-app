package org.example.messagepostapp.integration.bigquery;

import com.google.cloud.bigquery.*;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.Map;
import java.util.UUID;
import java.util.logging.Logger;

@Service
public class BigQueryService {

    private static final Logger logger = Logger.getLogger(BigQueryService.class.getName());

    @Value("${spring.cloud.gcp.project-id}")
    private String projectId;

    @Value("${gcp.bigquery.dataset:annhve}")
    private String dataset;

    @Value("${gcp.bigquery.table:message}")
    private String table;

    private final BigQuery bigQuery = BigQueryOptions.getDefaultInstance().getService();

    public void insertCommentData(String email, String body, String postId) {
        try {
            TableId tableId = TableId.of(projectId, dataset, table);

            Map<String, Object> rowContent = Map.of(
                    "id", UUID.randomUUID().toString(),
                    "email", email,
                    "message", body,
                    "post_id", postId
            );

            InsertAllRequest request = InsertAllRequest.newBuilder(tableId)
                    .addRow(rowContent)
                    .build();

            InsertAllResponse response = bigQuery.insertAll(request);

            if (response.hasErrors()) {
                logger.severe("BigQuery insert errors: " + response.getInsertErrors());
            } else {
                logger.info("Inserted row into BigQuery");
            }
        } catch (Exception e) {
            logger.severe("Error inserting into BigQuery: " + e.getMessage());
        }
    }
}
