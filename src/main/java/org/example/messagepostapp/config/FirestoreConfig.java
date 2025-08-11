package org.example.messagepostapp.config;

import com.google.auth.oauth2.GoogleCredentials;
import com.google.cloud.firestore.Firestore;
import com.google.cloud.firestore.FirestoreOptions;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;

@Configuration
public class FirestoreConfig {

    @Bean
    public Firestore firestore() throws IOException {
        // Only for test task. In real system I would take it from a config or env variable.
        File credentialsPath = new File("src/main/resources/annhve-key.json");
        try (FileInputStream serviceAccount = new FileInputStream(credentialsPath)) {
            GoogleCredentials credentials = GoogleCredentials.fromStream(serviceAccount);

            FirestoreOptions firestoreOptions = FirestoreOptions.newBuilder()
                    .setCredentials(credentials)
                    .setProjectId("crystalloids-candidates")
                    .setDatabaseId("annhve")
                    .build();

            return firestoreOptions.getService();
        }
    }
}
