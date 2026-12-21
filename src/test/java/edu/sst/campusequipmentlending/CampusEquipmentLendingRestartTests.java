package edu.sst.campusequipmentlending;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.springframework.boot.SpringApplication;
import org.springframework.context.ConfigurableApplicationContext;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class CampusEquipmentLendingRestartTests {

    @TempDir
    Path tempDir;

    @Test
    void profilesAndListingsSurviveApplicationRestart() throws Exception {
        String dbUrl = "jdbc:h2:file:" + tempDir.resolve("lending-restart-db").toAbsolutePath()
                + ";MODE=PostgreSQL;DATABASE_TO_LOWER=TRUE;DEFAULT_NULL_ORDERING=HIGH";

        HttpClient client = HttpClient.newHttpClient();

        try (ConfigurableApplicationContext ctx1 = SpringApplication.run(
                CampusEquipmentLendingApplication.class,
                "--server.port=0",
                "--spring.datasource.url=" + dbUrl,
                "--spring.datasource.username=sa",
                "--spring.datasource.password=",
                "--spring.datasource.driver-class-name=org.h2.Driver",
                "--spring.jpa.hibernate.ddl-auto=update",
                "--spring.jpa.database-platform=org.hibernate.dialect.H2Dialect",
                "--spring.jpa.show-sql=false"
        )) {
            int port1 = Integer.parseInt(ctx1.getEnvironment().getProperty("local.server.port"));
            String base1 = "http://localhost:" + port1;

            HttpResponse<String> profileRes = client.send(
                    HttpRequest.newBuilder(URI.create(base1 + "/api/profiles"))
                            .header("Content-Type", "application/json")
                            .POST(HttpRequest.BodyPublishers.ofString("""
                                    {
                                      "deskName": "Media Lab Lending Desk",
                                      "contactEmail": "media-desk@example.test",
                                      "equipmentSummary": "Camera and audio equipment",
                                      "supportedCategories": ["media"]
                                    }
                                    """))
                            .build(),
                    HttpResponse.BodyHandlers.ofString()
            );
            assertEquals(201, profileRes.statusCode());

            HttpResponse<String> itemRes = client.send(
                    HttpRequest.newBuilder(URI.create(base1 + "/api/listings"))
                            .header("Content-Type", "application/json")
                            .POST(HttpRequest.BodyPublishers.ofString("""
                                    {
                                      "assetName": "Camera CAM-014",
                                      "description": "Mirrorless camera kit with battery and bag",
                                      "equipmentCategories": ["camera"],
                                      "ownerId": 1
                                    }
                                    """))
                            .build(),
                    HttpResponse.BodyHandlers.ofString()
            );
            assertEquals(201, itemRes.statusCode());
        }

        // Start a completely fresh Spring Boot context pointing to the same DB file
        try (ConfigurableApplicationContext ctx2 = SpringApplication.run(
                CampusEquipmentLendingApplication.class,
                "--server.port=0",
                "--spring.datasource.url=" + dbUrl,
                "--spring.datasource.username=sa",
                "--spring.datasource.password=",
                "--spring.datasource.driver-class-name=org.h2.Driver",
                "--spring.jpa.hibernate.ddl-auto=update",
                "--spring.jpa.database-platform=org.hibernate.dialect.H2Dialect",
                "--spring.jpa.show-sql=false"
        )) {
            int port2 = Integer.parseInt(ctx2.getEnvironment().getProperty("local.server.port"));
            String base2 = "http://localhost:" + port2;

            HttpResponse<String> profileGet = client.send(
                    HttpRequest.newBuilder(URI.create(base2 + "/api/profiles/1")).GET().build(),
                    HttpResponse.BodyHandlers.ofString()
            );
            assertEquals(200, profileGet.statusCode());
            assertTrue(profileGet.body().contains("Media Lab Lending Desk"));

            HttpResponse<String> listingsGet = client.send(
                    HttpRequest.newBuilder(URI.create(base2 + "/api/listings/by-owner/1")).GET().build(),
                    HttpResponse.BodyHandlers.ofString()
            );
            assertEquals(200, listingsGet.statusCode());
            assertTrue(listingsGet.body().contains("Camera CAM-014"));
        }
    }
}
