package com.collabspace.workspace.api;

import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.UUID;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import static org.junit.jupiter.api.Assertions.*;

class WorkspaceResourceIT {

    private static final String API_BASE_URL =
            normalizeBaseUrl(
                    System.getenv().getOrDefault(
                            "API_BASE_URL",
                            "http://localhost:9080/api"
                    )
            );

    private static final HttpClient CLIENT =
            HttpClient.newBuilder()
                    .connectTimeout(Duration.ofSeconds(5))
                    .build();

    private static final Pattern ID_PATTERN =
            Pattern.compile("\"id\"\\s*:\\s*\"([^\"]+)\"");

    @Test
    void shouldCreateRetrieveUpdateAndDeleteWorkspace()
            throws IOException, InterruptedException {

        // 1. Create a workspace
        String createJson = """
                {
                    "name": "Integration Testing",
                    "description": "Workspace created by JUnit"
                }
                """;

        HttpRequest createRequest = request("/workspaces")
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(createJson))
                .build();

        HttpResponse<String> createResponse = send(createRequest);

        assertEquals(201, createResponse.statusCode());

        UUID workspaceId = extractWorkspaceId(createResponse.body());

        try {

            // 2. Retrieve the created workspace
            HttpResponse<String> getResponse =
                    send(request("/workspaces/" + workspaceId).GET().build());

            assertEquals(200, getResponse.statusCode());
            assertTrue(getResponse.body().contains("Integration Testing"));

            // 3. Retrieve all workspaces
            HttpResponse<String> listResponse =
                    send(request("/workspaces").GET().build());

            assertEquals(200, listResponse.statusCode());
            assertTrue(listResponse.body().contains(workspaceId.toString()));

            // 4. Update the workspace
            String updateJson = """
                    {
                        "name": "Integration Testing Updated",
                        "description": "Updated by JUnit"
                    }
                    """;

            HttpRequest updateRequest = request(
                    "/workspaces/" + workspaceId
            )
                    .header("Content-Type", "application/json")
                    .PUT(HttpRequest.BodyPublishers.ofString(updateJson))
                    .build();

            HttpResponse<String> updateResponse =
                    send(updateRequest);

            assertEquals(200, updateResponse.statusCode());
            assertTrue(
                    updateResponse.body().contains(
                            "Integration Testing Updated"
                    )
            );

            // 5. Delete the workspace
            HttpResponse<String> deleteResponse =
                    send(
                            request("/workspaces/" + workspaceId)
                                    .DELETE()
                                    .build()
                    );

            assertEquals(204, deleteResponse.statusCode());

            // 6. Verify that the workspace no longer exists
            HttpResponse<String> afterDeleteResponse =
                    send(
                            request("/workspaces/" + workspaceId)
                                    .GET()
                                    .build()
                    );

            assertEquals(404, afterDeleteResponse.statusCode());

        } finally {

            // Cleanup if a previous assertion failed
            send(
                    request("/workspaces/" + workspaceId)
                            .DELETE()
                            .build()
            );
        }
    }

    @Test
    void shouldRejectWorkspaceWithBlankName()
            throws IOException, InterruptedException {

        String invalidJson = """
                {
                    "name": "   ",
                    "description": "Invalid workspace"
                }
                """;

        HttpRequest request = request("/workspaces")
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(invalidJson))
                .build();

        HttpResponse<String> response = send(request);

        assertEquals(400, response.statusCode());
    }

    @Test
    void shouldReturnNotFoundForNonexistentWorkspace()
            throws IOException, InterruptedException {

        UUID unknownId = UUID.randomUUID();

        HttpRequest request = request("/workspaces/" + unknownId)
                .GET()
                .build();

        HttpResponse<String> response = send(request);

        assertEquals(404, response.statusCode());
    }

    private static HttpRequest.Builder request(String path) {

        return HttpRequest.newBuilder()
                .uri(URI.create(API_BASE_URL + path))
                .timeout(Duration.ofSeconds(10))
                .header("Accept", "application/json");
    }

    private static HttpResponse<String> send(HttpRequest request)
            throws IOException, InterruptedException {

        return CLIENT.send(
                request,
                HttpResponse.BodyHandlers.ofString()
        );
    }

    private static UUID extractWorkspaceId(String json) {

        Matcher matcher = ID_PATTERN.matcher(json);

        if (!matcher.find()) {
            throw new AssertionError(
                    "Workspace ID was not found in response: " + json
            );
        }

        return UUID.fromString(matcher.group(1));
    }

    private static String normalizeBaseUrl(String url) {

        return url.endsWith("/")
                ? url.substring(0, url.length() - 1)
                : url;
    }
}