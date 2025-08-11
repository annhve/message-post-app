# Message Post App

## Project Overview
A Spring Boot application that demonstrates asynchronous processing with Google Cloud Pub/Sub and BigQuery for storing and analyzing post comments.
The app uses Firestore as the main data store for posts and comments, and publishes new comments to Pub/Sub, which are then consumed and inserted into BigQuery for analytics.

## Local dev
To run it locally you need to put service account key JSON for GCP to src/main/resources.

### Features
- **Java Backend**: Basic implementation with AppEngine and Firestore
  - ✅ Create, update, delete, and list posts.
  - ✅ Add and manage comments for posts.
  - ✅ Publish new comment events to Google Cloud Pub/Sub.
  - ✅ Store post and comment data in Google Cloud Firestore.
  - ✅ REST API endpoints for posts and comments.
  - ✅ BigQuery analytics example: "Posts with more than 10 comments."

### Technologies
  - ✅ Java 17
  - ✅ Spring Boot 3
  - ✅ Google Cloud Pub/Sub
  - ✅ Spring Cloud GCP
  - ✅ Google Cloud BigQuery
  - ✅ Google Cloud Firestore
  - ✅ JUnit 5, Mockito, AssertJ for testing

### Features Implemented
- ✅ Basic CRUD operations for posts
- ✅ Basic CRUD operations for comments
- ✅ Mock authentication for development
- ✅ Authorization checks (users can only update their own posts)
-  Google authentication integration (TODO)
-  Email notifications for post creation and comments (TODO)
-  Offline support (TODO)
-  API versioning (TODO)
