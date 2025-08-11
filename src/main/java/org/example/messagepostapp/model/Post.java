package org.example.messagepostapp.model;

import com.google.cloud.firestore.annotation.DocumentId;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.Accessors;

import java.util.Date;

@Data
@Builder(toBuilder = true)
@NoArgsConstructor
@AllArgsConstructor
@Accessors(chain = true)
public class Post {

    @DocumentId
    private String id;
    private String author;
    private String subject;
    private String body;
    private Date createdAt;
    private Date updatedAt;
}
