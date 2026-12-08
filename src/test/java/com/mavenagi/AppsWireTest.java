package com.mavenagi;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.mavenagi.MavenAGI;
import com.mavenagi.core.ObjectMappers;
import com.mavenagi.resources.apps.types.AppPatchRequest;
import com.mavenagi.resources.apps.types.AppRequest;
import com.mavenagi.resources.apps.types.AppsSearchRequest;
import com.mavenagi.resources.apps.types.AppsSearchResponse;
import com.mavenagi.resources.commons.types.SettingsSchemaEntry;
import com.mavenagi.resources.commons.types.TextSettingsSchemaEntry;
import com.mavenagi.resources.developerscommons.types.App;
import com.mavenagi.resources.developerscommons.types.AppCapability;
import com.mavenagi.resources.developerscommons.types.AppCategory;
import com.mavenagi.resources.developerscommons.types.AppResponse;
import com.mavenagi.resources.developerscommons.types.Link;
import java.util.Arrays;
import java.util.Optional;
import okhttp3.mockwebserver.MockResponse;
import okhttp3.mockwebserver.MockWebServer;
import okhttp3.mockwebserver.RecordedRequest;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

public class AppsWireTest {
    private MockWebServer server;
    private MavenAGI client;
    private ObjectMapper objectMapper = ObjectMappers.JSON_MAPPER;
    @BeforeEach
    public void setup() throws Exception {
        server = new MockWebServer();
        server.start();
        client = MavenAGI.builder()
            .url(server.url("/").toString())
            .token("test-token")
            .build();
    }
    @AfterEach
    public void teardown() throws Exception {
        server.shutdown();
    }
    @Test
    public void testCreateOrUpdate() throws Exception {
        server.enqueue(new MockResponse()
            .setResponseCode(200)
            .setBody("{\"id\":\"order-lookup\",\"name\":\"Order lookup\",\"developerOrganizationId\":\"acme\",\"visibility\":\"IN_DEVELOPMENT\",\"shortDescription\":\"Looks up an order's status.\",\"categories\":[\"CUSTOMER_SUPPORT\"],\"capabilities\":[\"ACTIONS\"],\"links\":[],\"settingsSchema\":[{\"key\":\"apiKey\",\"type\":\"text\",\"displayName\":\"API key\"}],\"requestedPermissions\":[\"read:conversations\"],\"installCount\":0}"));
        AppResponse response = client.apps().createOrUpdate(
            AppRequest
                .builder()
                .id("order-lookup")
                .name("Order lookup")
                .categories(
                    Arrays.asList(AppCategory.CUSTOMER_SUPPORT)
                )
                .capabilities(
                    Arrays.asList(AppCapability.ACTIONS)
                )
                .links(
                    new ArrayList<Link>()
                )
                .settingsSchema(
                    Arrays.asList(
                        SettingsSchemaEntry.text(
                            TextSettingsSchemaEntry
                                .builder()
                                .key("apiKey")
                                .displayName("API key")
                                .build()
                        )
                    )
                )
                .shortDescription("Looks up an order's status.")
                .requestedPermissions(
                    Optional.of(
                        Arrays.asList("read:conversations")
                    )
                )
                .build()
        );
        RecordedRequest request = server.takeRequest();
        Assertions.assertNotNull(request);
        Assertions.assertEquals("PUT", request.getMethod());
        // Validate request body
        String actualRequestBody = request.getBody().readUtf8();
        String expectedRequestBody = ""
            + "{\n"
            + "  \"id\": \"order-lookup\",\n"
            + "  \"name\": \"Order lookup\",\n"
            + "  \"shortDescription\": \"Looks up an order's status.\",\n"
            + "  \"categories\": [\n"
            + "    \"CUSTOMER_SUPPORT\"\n"
            + "  ],\n"
            + "  \"capabilities\": [\n"
            + "    \"ACTIONS\"\n"
            + "  ],\n"
            + "  \"links\": [],\n"
            + "  \"settingsSchema\": [\n"
            + "    {\n"
            + "      \"key\": \"apiKey\",\n"
            + "      \"type\": \"text\",\n"
            + "      \"displayName\": \"API key\"\n"
            + "    }\n"
            + "  ],\n"
            + "  \"requestedPermissions\": [\n"
            + "    \"read:conversations\"\n"
            + "  ]\n"
            + "}";
        JsonNode actualJson = objectMapper.readTree(actualRequestBody);
        JsonNode expectedJson = objectMapper.readTree(expectedRequestBody);
        Assertions.assertEquals(expectedJson, actualJson, "Request body structure does not match expected");
        if (actualJson.has("type") || actualJson.has("_type") || actualJson.has("kind")) {
            String discriminator = null;
            if (actualJson.has("type")) discriminator = actualJson.get("type").asText();
            else if (actualJson.has("_type")) discriminator = actualJson.get("_type").asText();
            else if (actualJson.has("kind")) discriminator = actualJson.get("kind").asText();
            Assertions.assertNotNull(discriminator, "Union type should have a discriminator field");
            Assertions.assertFalse(discriminator.isEmpty(), "Union discriminator should not be empty");
        }
        
        if (!actualJson.isNull()) {
            Assertions.assertTrue(actualJson.isObject() || actualJson.isArray() || actualJson.isValueNode(), "request should be a valid JSON value");
        }
        
        if (actualJson.isArray()) {
            Assertions.assertTrue(actualJson.size() >= 0, "Array should have valid size");
        }
        if (actualJson.isObject()) {
            Assertions.assertTrue(actualJson.size() >= 0, "Object should have valid field count");
        }
        
        // Validate response body
        Assertions.assertNotNull(response, "Response should not be null");
        String actualResponseJson = objectMapper.writeValueAsString(response);
        String expectedResponseBody = ""
            + "{\n"
            + "  \"id\": \"order-lookup\",\n"
            + "  \"name\": \"Order lookup\",\n"
            + "  \"developerOrganizationId\": \"acme\",\n"
            + "  \"visibility\": \"IN_DEVELOPMENT\",\n"
            + "  \"shortDescription\": \"Looks up an order's status.\",\n"
            + "  \"categories\": [\n"
            + "    \"CUSTOMER_SUPPORT\"\n"
            + "  ],\n"
            + "  \"capabilities\": [\n"
            + "    \"ACTIONS\"\n"
            + "  ],\n"
            + "  \"links\": [],\n"
            + "  \"settingsSchema\": [\n"
            + "    {\n"
            + "      \"key\": \"apiKey\",\n"
            + "      \"type\": \"text\",\n"
            + "      \"displayName\": \"API key\"\n"
            + "    }\n"
            + "  ],\n"
            + "  \"requestedPermissions\": [\n"
            + "    \"read:conversations\"\n"
            + "  ],\n"
            + "  \"installCount\": 0\n"
            + "}";
        JsonNode actualResponseNode = objectMapper.readTree(actualResponseJson);
        JsonNode expectedResponseNode = objectMapper.readTree(expectedResponseBody);
        Assertions.assertEquals(expectedResponseNode, actualResponseNode, "Response body structure does not match expected");
        if (actualResponseNode.has("type") || actualResponseNode.has("_type") || actualResponseNode.has("kind")) {
            String discriminator = null;
            if (actualResponseNode.has("type")) discriminator = actualResponseNode.get("type").asText();
            else if (actualResponseNode.has("_type")) discriminator = actualResponseNode.get("_type").asText();
            else if (actualResponseNode.has("kind")) discriminator = actualResponseNode.get("kind").asText();
            Assertions.assertNotNull(discriminator, "Union type should have a discriminator field");
            Assertions.assertFalse(discriminator.isEmpty(), "Union discriminator should not be empty");
        }
        
        if (!actualResponseNode.isNull()) {
            Assertions.assertTrue(actualResponseNode.isObject() || actualResponseNode.isArray() || actualResponseNode.isValueNode(), "response should be a valid JSON value");
        }
        
        if (actualResponseNode.isArray()) {
            Assertions.assertTrue(actualResponseNode.size() >= 0, "Array should have valid size");
        }
        if (actualResponseNode.isObject()) {
            Assertions.assertTrue(actualResponseNode.size() >= 0, "Object should have valid field count");
        }
    }
    @Test
    public void testGet() throws Exception {
        server.enqueue(new MockResponse()
            .setResponseCode(200)
            .setBody("{\"requestedPermissions\":[\"requestedPermissions\",\"requestedPermissions\"],\"installCount\":1,\"previewUrl\":\"previewUrl\",\"id\":\"id\",\"name\":\"name\",\"developerOrganizationId\":\"developerOrganizationId\",\"creator\":{\"organizationId\":\"organizationId\",\"name\":\"name\",\"website\":\"website\",\"email\":\"email\",\"phone\":\"phone\"},\"visibility\":\"IN_DEVELOPMENT\",\"logoUrl\":\"logoUrl\",\"isAgentApp\":true,\"description\":\"description\",\"shortDescription\":\"shortDescription\",\"categories\":[\"COMMUNICATION\",\"COMMUNICATION\"],\"capabilities\":[\"ACTIONS\",\"ACTIONS\"],\"installationInstructions\":\"installationInstructions\",\"instructions\":\"instructions\",\"links\":[{\"title\":\"title\",\"description\":\"description\",\"url\":\"url\"},{\"title\":\"title\",\"description\":\"description\",\"url\":\"url\"}],\"settingsSchema\":[{\"type\":\"text\",\"defaultValue\":\"defaultValue\",\"validation\":{\"pattern\":\"pattern\",\"errorMessage\":\"errorMessage\"},\"validations\":[{\"pattern\":\"pattern\",\"errorMessage\":\"errorMessage\"},{\"pattern\":\"pattern\",\"errorMessage\":\"errorMessage\"}],\"key\":\"key\",\"displayName\":\"displayName\",\"description\":\"description\",\"visibility\":\"VISIBLE\",\"required\":true},{\"type\":\"text\",\"defaultValue\":\"defaultValue\",\"validation\":{\"pattern\":\"pattern\",\"errorMessage\":\"errorMessage\"},\"validations\":[{\"pattern\":\"pattern\",\"errorMessage\":\"errorMessage\"},{\"pattern\":\"pattern\",\"errorMessage\":\"errorMessage\"}],\"key\":\"key\",\"displayName\":\"displayName\",\"description\":\"description\",\"visibility\":\"VISIBLE\",\"required\":true}]}"));
        App response = client.apps().get("appId");
        RecordedRequest request = server.takeRequest();
        Assertions.assertNotNull(request);
        Assertions.assertEquals("GET", request.getMethod());
        
        // Validate response body
        Assertions.assertNotNull(response, "Response should not be null");
        String actualResponseJson = objectMapper.writeValueAsString(response);
        String expectedResponseBody = ""
            + "{\n"
            + "  \"requestedPermissions\": [\n"
            + "    \"requestedPermissions\",\n"
            + "    \"requestedPermissions\"\n"
            + "  ],\n"
            + "  \"installCount\": 1,\n"
            + "  \"previewUrl\": \"previewUrl\",\n"
            + "  \"id\": \"id\",\n"
            + "  \"name\": \"name\",\n"
            + "  \"developerOrganizationId\": \"developerOrganizationId\",\n"
            + "  \"creator\": {\n"
            + "    \"organizationId\": \"organizationId\",\n"
            + "    \"name\": \"name\",\n"
            + "    \"website\": \"website\",\n"
            + "    \"email\": \"email\",\n"
            + "    \"phone\": \"phone\"\n"
            + "  },\n"
            + "  \"visibility\": \"IN_DEVELOPMENT\",\n"
            + "  \"logoUrl\": \"logoUrl\",\n"
            + "  \"isAgentApp\": true,\n"
            + "  \"description\": \"description\",\n"
            + "  \"shortDescription\": \"shortDescription\",\n"
            + "  \"categories\": [\n"
            + "    \"COMMUNICATION\",\n"
            + "    \"COMMUNICATION\"\n"
            + "  ],\n"
            + "  \"capabilities\": [\n"
            + "    \"ACTIONS\",\n"
            + "    \"ACTIONS\"\n"
            + "  ],\n"
            + "  \"installationInstructions\": \"installationInstructions\",\n"
            + "  \"instructions\": \"instructions\",\n"
            + "  \"links\": [\n"
            + "    {\n"
            + "      \"title\": \"title\",\n"
            + "      \"description\": \"description\",\n"
            + "      \"url\": \"url\"\n"
            + "    },\n"
            + "    {\n"
            + "      \"title\": \"title\",\n"
            + "      \"description\": \"description\",\n"
            + "      \"url\": \"url\"\n"
            + "    }\n"
            + "  ],\n"
            + "  \"settingsSchema\": [\n"
            + "    {\n"
            + "      \"type\": \"text\",\n"
            + "      \"defaultValue\": \"defaultValue\",\n"
            + "      \"validation\": {\n"
            + "        \"pattern\": \"pattern\",\n"
            + "        \"errorMessage\": \"errorMessage\"\n"
            + "      },\n"
            + "      \"validations\": [\n"
            + "        {\n"
            + "          \"pattern\": \"pattern\",\n"
            + "          \"errorMessage\": \"errorMessage\"\n"
            + "        },\n"
            + "        {\n"
            + "          \"pattern\": \"pattern\",\n"
            + "          \"errorMessage\": \"errorMessage\"\n"
            + "        }\n"
            + "      ],\n"
            + "      \"key\": \"key\",\n"
            + "      \"displayName\": \"displayName\",\n"
            + "      \"description\": \"description\",\n"
            + "      \"visibility\": \"VISIBLE\",\n"
            + "      \"required\": true\n"
            + "    },\n"
            + "    {\n"
            + "      \"type\": \"text\",\n"
            + "      \"defaultValue\": \"defaultValue\",\n"
            + "      \"validation\": {\n"
            + "        \"pattern\": \"pattern\",\n"
            + "        \"errorMessage\": \"errorMessage\"\n"
            + "      },\n"
            + "      \"validations\": [\n"
            + "        {\n"
            + "          \"pattern\": \"pattern\",\n"
            + "          \"errorMessage\": \"errorMessage\"\n"
            + "        },\n"
            + "        {\n"
            + "          \"pattern\": \"pattern\",\n"
            + "          \"errorMessage\": \"errorMessage\"\n"
            + "        }\n"
            + "      ],\n"
            + "      \"key\": \"key\",\n"
            + "      \"displayName\": \"displayName\",\n"
            + "      \"description\": \"description\",\n"
            + "      \"visibility\": \"VISIBLE\",\n"
            + "      \"required\": true\n"
            + "    }\n"
            + "  ]\n"
            + "}";
        JsonNode actualResponseNode = objectMapper.readTree(actualResponseJson);
        JsonNode expectedResponseNode = objectMapper.readTree(expectedResponseBody);
        Assertions.assertEquals(expectedResponseNode, actualResponseNode, "Response body structure does not match expected");
        if (actualResponseNode.has("type") || actualResponseNode.has("_type") || actualResponseNode.has("kind")) {
            String discriminator = null;
            if (actualResponseNode.has("type")) discriminator = actualResponseNode.get("type").asText();
            else if (actualResponseNode.has("_type")) discriminator = actualResponseNode.get("_type").asText();
            else if (actualResponseNode.has("kind")) discriminator = actualResponseNode.get("kind").asText();
            Assertions.assertNotNull(discriminator, "Union type should have a discriminator field");
            Assertions.assertFalse(discriminator.isEmpty(), "Union discriminator should not be empty");
        }
        
        if (!actualResponseNode.isNull()) {
            Assertions.assertTrue(actualResponseNode.isObject() || actualResponseNode.isArray() || actualResponseNode.isValueNode(), "response should be a valid JSON value");
        }
        
        if (actualResponseNode.isArray()) {
            Assertions.assertTrue(actualResponseNode.size() >= 0, "Array should have valid size");
        }
        if (actualResponseNode.isObject()) {
            Assertions.assertTrue(actualResponseNode.size() >= 0, "Object should have valid field count");
        }
    }
    @Test
    public void testPatch() throws Exception {
        server.enqueue(new MockResponse()
            .setResponseCode(200)
            .setBody("{\"requestedPermissions\":[\"requestedPermissions\",\"requestedPermissions\"],\"installCount\":1,\"previewUrl\":\"previewUrl\",\"id\":\"id\",\"name\":\"name\",\"developerOrganizationId\":\"developerOrganizationId\",\"creator\":{\"organizationId\":\"organizationId\",\"name\":\"name\",\"website\":\"website\",\"email\":\"email\",\"phone\":\"phone\"},\"visibility\":\"IN_DEVELOPMENT\",\"logoUrl\":\"logoUrl\",\"isAgentApp\":true,\"description\":\"description\",\"shortDescription\":\"shortDescription\",\"categories\":[\"COMMUNICATION\",\"COMMUNICATION\"],\"capabilities\":[\"ACTIONS\",\"ACTIONS\"],\"installationInstructions\":\"installationInstructions\",\"instructions\":\"instructions\",\"links\":[{\"title\":\"title\",\"description\":\"description\",\"url\":\"url\"},{\"title\":\"title\",\"description\":\"description\",\"url\":\"url\"}],\"settingsSchema\":[{\"type\":\"text\",\"defaultValue\":\"defaultValue\",\"validation\":{\"pattern\":\"pattern\",\"errorMessage\":\"errorMessage\"},\"validations\":[{\"pattern\":\"pattern\",\"errorMessage\":\"errorMessage\"},{\"pattern\":\"pattern\",\"errorMessage\":\"errorMessage\"}],\"key\":\"key\",\"displayName\":\"displayName\",\"description\":\"description\",\"visibility\":\"VISIBLE\",\"required\":true},{\"type\":\"text\",\"defaultValue\":\"defaultValue\",\"validation\":{\"pattern\":\"pattern\",\"errorMessage\":\"errorMessage\"},\"validations\":[{\"pattern\":\"pattern\",\"errorMessage\":\"errorMessage\"},{\"pattern\":\"pattern\",\"errorMessage\":\"errorMessage\"}],\"key\":\"key\",\"displayName\":\"displayName\",\"description\":\"description\",\"visibility\":\"VISIBLE\",\"required\":true}]}"));
        AppResponse response = client.apps().patch(
            "appId",
            AppPatchRequest
                .builder()
                .build()
        );
        RecordedRequest request = server.takeRequest();
        Assertions.assertNotNull(request);
        Assertions.assertEquals("PATCH", request.getMethod());
        // Validate request body
        String actualRequestBody = request.getBody().readUtf8();
        String expectedRequestBody = ""
            + "{}";
        JsonNode actualJson = objectMapper.readTree(actualRequestBody);
        JsonNode expectedJson = objectMapper.readTree(expectedRequestBody);
        Assertions.assertEquals(expectedJson, actualJson, "Request body structure does not match expected");
        if (actualJson.has("type") || actualJson.has("_type") || actualJson.has("kind")) {
            String discriminator = null;
            if (actualJson.has("type")) discriminator = actualJson.get("type").asText();
            else if (actualJson.has("_type")) discriminator = actualJson.get("_type").asText();
            else if (actualJson.has("kind")) discriminator = actualJson.get("kind").asText();
            Assertions.assertNotNull(discriminator, "Union type should have a discriminator field");
            Assertions.assertFalse(discriminator.isEmpty(), "Union discriminator should not be empty");
        }
        
        if (!actualJson.isNull()) {
            Assertions.assertTrue(actualJson.isObject() || actualJson.isArray() || actualJson.isValueNode(), "request should be a valid JSON value");
        }
        
        if (actualJson.isArray()) {
            Assertions.assertTrue(actualJson.size() >= 0, "Array should have valid size");
        }
        if (actualJson.isObject()) {
            Assertions.assertTrue(actualJson.size() >= 0, "Object should have valid field count");
        }
        
        // Validate response body
        Assertions.assertNotNull(response, "Response should not be null");
        String actualResponseJson = objectMapper.writeValueAsString(response);
        String expectedResponseBody = ""
            + "{\n"
            + "  \"requestedPermissions\": [\n"
            + "    \"requestedPermissions\",\n"
            + "    \"requestedPermissions\"\n"
            + "  ],\n"
            + "  \"installCount\": 1,\n"
            + "  \"previewUrl\": \"previewUrl\",\n"
            + "  \"id\": \"id\",\n"
            + "  \"name\": \"name\",\n"
            + "  \"developerOrganizationId\": \"developerOrganizationId\",\n"
            + "  \"creator\": {\n"
            + "    \"organizationId\": \"organizationId\",\n"
            + "    \"name\": \"name\",\n"
            + "    \"website\": \"website\",\n"
            + "    \"email\": \"email\",\n"
            + "    \"phone\": \"phone\"\n"
            + "  },\n"
            + "  \"visibility\": \"IN_DEVELOPMENT\",\n"
            + "  \"logoUrl\": \"logoUrl\",\n"
            + "  \"isAgentApp\": true,\n"
            + "  \"description\": \"description\",\n"
            + "  \"shortDescription\": \"shortDescription\",\n"
            + "  \"categories\": [\n"
            + "    \"COMMUNICATION\",\n"
            + "    \"COMMUNICATION\"\n"
            + "  ],\n"
            + "  \"capabilities\": [\n"
            + "    \"ACTIONS\",\n"
            + "    \"ACTIONS\"\n"
            + "  ],\n"
            + "  \"installationInstructions\": \"installationInstructions\",\n"
            + "  \"instructions\": \"instructions\",\n"
            + "  \"links\": [\n"
            + "    {\n"
            + "      \"title\": \"title\",\n"
            + "      \"description\": \"description\",\n"
            + "      \"url\": \"url\"\n"
            + "    },\n"
            + "    {\n"
            + "      \"title\": \"title\",\n"
            + "      \"description\": \"description\",\n"
            + "      \"url\": \"url\"\n"
            + "    }\n"
            + "  ],\n"
            + "  \"settingsSchema\": [\n"
            + "    {\n"
            + "      \"type\": \"text\",\n"
            + "      \"defaultValue\": \"defaultValue\",\n"
            + "      \"validation\": {\n"
            + "        \"pattern\": \"pattern\",\n"
            + "        \"errorMessage\": \"errorMessage\"\n"
            + "      },\n"
            + "      \"validations\": [\n"
            + "        {\n"
            + "          \"pattern\": \"pattern\",\n"
            + "          \"errorMessage\": \"errorMessage\"\n"
            + "        },\n"
            + "        {\n"
            + "          \"pattern\": \"pattern\",\n"
            + "          \"errorMessage\": \"errorMessage\"\n"
            + "        }\n"
            + "      ],\n"
            + "      \"key\": \"key\",\n"
            + "      \"displayName\": \"displayName\",\n"
            + "      \"description\": \"description\",\n"
            + "      \"visibility\": \"VISIBLE\",\n"
            + "      \"required\": true\n"
            + "    },\n"
            + "    {\n"
            + "      \"type\": \"text\",\n"
            + "      \"defaultValue\": \"defaultValue\",\n"
            + "      \"validation\": {\n"
            + "        \"pattern\": \"pattern\",\n"
            + "        \"errorMessage\": \"errorMessage\"\n"
            + "      },\n"
            + "      \"validations\": [\n"
            + "        {\n"
            + "          \"pattern\": \"pattern\",\n"
            + "          \"errorMessage\": \"errorMessage\"\n"
            + "        },\n"
            + "        {\n"
            + "          \"pattern\": \"pattern\",\n"
            + "          \"errorMessage\": \"errorMessage\"\n"
            + "        }\n"
            + "      ],\n"
            + "      \"key\": \"key\",\n"
            + "      \"displayName\": \"displayName\",\n"
            + "      \"description\": \"description\",\n"
            + "      \"visibility\": \"VISIBLE\",\n"
            + "      \"required\": true\n"
            + "    }\n"
            + "  ]\n"
            + "}";
        JsonNode actualResponseNode = objectMapper.readTree(actualResponseJson);
        JsonNode expectedResponseNode = objectMapper.readTree(expectedResponseBody);
        Assertions.assertEquals(expectedResponseNode, actualResponseNode, "Response body structure does not match expected");
        if (actualResponseNode.has("type") || actualResponseNode.has("_type") || actualResponseNode.has("kind")) {
            String discriminator = null;
            if (actualResponseNode.has("type")) discriminator = actualResponseNode.get("type").asText();
            else if (actualResponseNode.has("_type")) discriminator = actualResponseNode.get("_type").asText();
            else if (actualResponseNode.has("kind")) discriminator = actualResponseNode.get("kind").asText();
            Assertions.assertNotNull(discriminator, "Union type should have a discriminator field");
            Assertions.assertFalse(discriminator.isEmpty(), "Union discriminator should not be empty");
        }
        
        if (!actualResponseNode.isNull()) {
            Assertions.assertTrue(actualResponseNode.isObject() || actualResponseNode.isArray() || actualResponseNode.isValueNode(), "response should be a valid JSON value");
        }
        
        if (actualResponseNode.isArray()) {
            Assertions.assertTrue(actualResponseNode.size() >= 0, "Array should have valid size");
        }
        if (actualResponseNode.isObject()) {
            Assertions.assertTrue(actualResponseNode.size() >= 0, "Object should have valid field count");
        }
    }
    @Test
    public void testSearch() throws Exception {
        server.enqueue(new MockResponse()
            .setResponseCode(200)
            .setBody("{\"apps\":[{\"requestedPermissions\":[\"requestedPermissions\",\"requestedPermissions\"],\"installCount\":1,\"previewUrl\":\"previewUrl\",\"id\":\"id\",\"name\":\"name\",\"developerOrganizationId\":\"developerOrganizationId\",\"creator\":{\"organizationId\":\"organizationId\",\"name\":\"name\",\"website\":\"website\",\"email\":\"email\",\"phone\":\"phone\"},\"visibility\":\"IN_DEVELOPMENT\",\"logoUrl\":\"logoUrl\",\"isAgentApp\":true,\"description\":\"description\",\"shortDescription\":\"shortDescription\",\"categories\":[\"COMMUNICATION\",\"COMMUNICATION\"],\"capabilities\":[\"ACTIONS\",\"ACTIONS\"],\"installationInstructions\":\"installationInstructions\",\"instructions\":\"instructions\",\"links\":[{\"title\":\"title\",\"description\":\"description\",\"url\":\"url\"},{\"title\":\"title\",\"description\":\"description\",\"url\":\"url\"}],\"settingsSchema\":[{\"type\":\"text\",\"defaultValue\":\"defaultValue\",\"validation\":{\"pattern\":\"pattern\",\"errorMessage\":\"errorMessage\"},\"validations\":[{\"pattern\":\"pattern\",\"errorMessage\":\"errorMessage\"},{\"pattern\":\"pattern\",\"errorMessage\":\"errorMessage\"}],\"key\":\"key\",\"displayName\":\"displayName\",\"description\":\"description\",\"visibility\":\"VISIBLE\",\"required\":true},{\"type\":\"text\",\"defaultValue\":\"defaultValue\",\"validation\":{\"pattern\":\"pattern\",\"errorMessage\":\"errorMessage\"},\"validations\":[{\"pattern\":\"pattern\",\"errorMessage\":\"errorMessage\"},{\"pattern\":\"pattern\",\"errorMessage\":\"errorMessage\"}],\"key\":\"key\",\"displayName\":\"displayName\",\"description\":\"description\",\"visibility\":\"VISIBLE\",\"required\":true}]},{\"requestedPermissions\":[\"requestedPermissions\",\"requestedPermissions\"],\"installCount\":1,\"previewUrl\":\"previewUrl\",\"id\":\"id\",\"name\":\"name\",\"developerOrganizationId\":\"developerOrganizationId\",\"creator\":{\"organizationId\":\"organizationId\",\"name\":\"name\",\"website\":\"website\",\"email\":\"email\",\"phone\":\"phone\"},\"visibility\":\"IN_DEVELOPMENT\",\"logoUrl\":\"logoUrl\",\"isAgentApp\":true,\"description\":\"description\",\"shortDescription\":\"shortDescription\",\"categories\":[\"COMMUNICATION\",\"COMMUNICATION\"],\"capabilities\":[\"ACTIONS\",\"ACTIONS\"],\"installationInstructions\":\"installationInstructions\",\"instructions\":\"instructions\",\"links\":[{\"title\":\"title\",\"description\":\"description\",\"url\":\"url\"},{\"title\":\"title\",\"description\":\"description\",\"url\":\"url\"}],\"settingsSchema\":[{\"type\":\"text\",\"defaultValue\":\"defaultValue\",\"validation\":{\"pattern\":\"pattern\",\"errorMessage\":\"errorMessage\"},\"validations\":[{\"pattern\":\"pattern\",\"errorMessage\":\"errorMessage\"},{\"pattern\":\"pattern\",\"errorMessage\":\"errorMessage\"}],\"key\":\"key\",\"displayName\":\"displayName\",\"description\":\"description\",\"visibility\":\"VISIBLE\",\"required\":true},{\"type\":\"text\",\"defaultValue\":\"defaultValue\",\"validation\":{\"pattern\":\"pattern\",\"errorMessage\":\"errorMessage\"},\"validations\":[{\"pattern\":\"pattern\",\"errorMessage\":\"errorMessage\"},{\"pattern\":\"pattern\",\"errorMessage\":\"errorMessage\"}],\"key\":\"key\",\"displayName\":\"displayName\",\"description\":\"description\",\"visibility\":\"VISIBLE\",\"required\":true}]}],\"number\":1,\"size\":1,\"totalElements\":1000000,\"totalPages\":1}"));
        AppsSearchResponse response = client.apps().search(
            AppsSearchRequest
                .builder()
                .build()
        );
        RecordedRequest request = server.takeRequest();
        Assertions.assertNotNull(request);
        Assertions.assertEquals("POST", request.getMethod());
        // Validate request body
        String actualRequestBody = request.getBody().readUtf8();
        String expectedRequestBody = ""
            + "{}";
        JsonNode actualJson = objectMapper.readTree(actualRequestBody);
        JsonNode expectedJson = objectMapper.readTree(expectedRequestBody);
        Assertions.assertEquals(expectedJson, actualJson, "Request body structure does not match expected");
        if (actualJson.has("type") || actualJson.has("_type") || actualJson.has("kind")) {
            String discriminator = null;
            if (actualJson.has("type")) discriminator = actualJson.get("type").asText();
            else if (actualJson.has("_type")) discriminator = actualJson.get("_type").asText();
            else if (actualJson.has("kind")) discriminator = actualJson.get("kind").asText();
            Assertions.assertNotNull(discriminator, "Union type should have a discriminator field");
            Assertions.assertFalse(discriminator.isEmpty(), "Union discriminator should not be empty");
        }
        
        if (!actualJson.isNull()) {
            Assertions.assertTrue(actualJson.isObject() || actualJson.isArray() || actualJson.isValueNode(), "request should be a valid JSON value");
        }
        
        if (actualJson.isArray()) {
            Assertions.assertTrue(actualJson.size() >= 0, "Array should have valid size");
        }
        if (actualJson.isObject()) {
            Assertions.assertTrue(actualJson.size() >= 0, "Object should have valid field count");
        }
        
        // Validate response body
        Assertions.assertNotNull(response, "Response should not be null");
        String actualResponseJson = objectMapper.writeValueAsString(response);
        String expectedResponseBody = ""
            + "{\n"
            + "  \"apps\": [\n"
            + "    {\n"
            + "      \"requestedPermissions\": [\n"
            + "        \"requestedPermissions\",\n"
            + "        \"requestedPermissions\"\n"
            + "      ],\n"
            + "      \"installCount\": 1,\n"
            + "      \"previewUrl\": \"previewUrl\",\n"
            + "      \"id\": \"id\",\n"
            + "      \"name\": \"name\",\n"
            + "      \"developerOrganizationId\": \"developerOrganizationId\",\n"
            + "      \"creator\": {\n"
            + "        \"organizationId\": \"organizationId\",\n"
            + "        \"name\": \"name\",\n"
            + "        \"website\": \"website\",\n"
            + "        \"email\": \"email\",\n"
            + "        \"phone\": \"phone\"\n"
            + "      },\n"
            + "      \"visibility\": \"IN_DEVELOPMENT\",\n"
            + "      \"logoUrl\": \"logoUrl\",\n"
            + "      \"isAgentApp\": true,\n"
            + "      \"description\": \"description\",\n"
            + "      \"shortDescription\": \"shortDescription\",\n"
            + "      \"categories\": [\n"
            + "        \"COMMUNICATION\",\n"
            + "        \"COMMUNICATION\"\n"
            + "      ],\n"
            + "      \"capabilities\": [\n"
            + "        \"ACTIONS\",\n"
            + "        \"ACTIONS\"\n"
            + "      ],\n"
            + "      \"installationInstructions\": \"installationInstructions\",\n"
            + "      \"instructions\": \"instructions\",\n"
            + "      \"links\": [\n"
            + "        {\n"
            + "          \"title\": \"title\",\n"
            + "          \"description\": \"description\",\n"
            + "          \"url\": \"url\"\n"
            + "        },\n"
            + "        {\n"
            + "          \"title\": \"title\",\n"
            + "          \"description\": \"description\",\n"
            + "          \"url\": \"url\"\n"
            + "        }\n"
            + "      ],\n"
            + "      \"settingsSchema\": [\n"
            + "        {\n"
            + "          \"type\": \"text\",\n"
            + "          \"defaultValue\": \"defaultValue\",\n"
            + "          \"validation\": {\n"
            + "            \"pattern\": \"pattern\",\n"
            + "            \"errorMessage\": \"errorMessage\"\n"
            + "          },\n"
            + "          \"validations\": [\n"
            + "            {\n"
            + "              \"pattern\": \"pattern\",\n"
            + "              \"errorMessage\": \"errorMessage\"\n"
            + "            },\n"
            + "            {\n"
            + "              \"pattern\": \"pattern\",\n"
            + "              \"errorMessage\": \"errorMessage\"\n"
            + "            }\n"
            + "          ],\n"
            + "          \"key\": \"key\",\n"
            + "          \"displayName\": \"displayName\",\n"
            + "          \"description\": \"description\",\n"
            + "          \"visibility\": \"VISIBLE\",\n"
            + "          \"required\": true\n"
            + "        },\n"
            + "        {\n"
            + "          \"type\": \"text\",\n"
            + "          \"defaultValue\": \"defaultValue\",\n"
            + "          \"validation\": {\n"
            + "            \"pattern\": \"pattern\",\n"
            + "            \"errorMessage\": \"errorMessage\"\n"
            + "          },\n"
            + "          \"validations\": [\n"
            + "            {\n"
            + "              \"pattern\": \"pattern\",\n"
            + "              \"errorMessage\": \"errorMessage\"\n"
            + "            },\n"
            + "            {\n"
            + "              \"pattern\": \"pattern\",\n"
            + "              \"errorMessage\": \"errorMessage\"\n"
            + "            }\n"
            + "          ],\n"
            + "          \"key\": \"key\",\n"
            + "          \"displayName\": \"displayName\",\n"
            + "          \"description\": \"description\",\n"
            + "          \"visibility\": \"VISIBLE\",\n"
            + "          \"required\": true\n"
            + "        }\n"
            + "      ]\n"
            + "    },\n"
            + "    {\n"
            + "      \"requestedPermissions\": [\n"
            + "        \"requestedPermissions\",\n"
            + "        \"requestedPermissions\"\n"
            + "      ],\n"
            + "      \"installCount\": 1,\n"
            + "      \"previewUrl\": \"previewUrl\",\n"
            + "      \"id\": \"id\",\n"
            + "      \"name\": \"name\",\n"
            + "      \"developerOrganizationId\": \"developerOrganizationId\",\n"
            + "      \"creator\": {\n"
            + "        \"organizationId\": \"organizationId\",\n"
            + "        \"name\": \"name\",\n"
            + "        \"website\": \"website\",\n"
            + "        \"email\": \"email\",\n"
            + "        \"phone\": \"phone\"\n"
            + "      },\n"
            + "      \"visibility\": \"IN_DEVELOPMENT\",\n"
            + "      \"logoUrl\": \"logoUrl\",\n"
            + "      \"isAgentApp\": true,\n"
            + "      \"description\": \"description\",\n"
            + "      \"shortDescription\": \"shortDescription\",\n"
            + "      \"categories\": [\n"
            + "        \"COMMUNICATION\",\n"
            + "        \"COMMUNICATION\"\n"
            + "      ],\n"
            + "      \"capabilities\": [\n"
            + "        \"ACTIONS\",\n"
            + "        \"ACTIONS\"\n"
            + "      ],\n"
            + "      \"installationInstructions\": \"installationInstructions\",\n"
            + "      \"instructions\": \"instructions\",\n"
            + "      \"links\": [\n"
            + "        {\n"
            + "          \"title\": \"title\",\n"
            + "          \"description\": \"description\",\n"
            + "          \"url\": \"url\"\n"
            + "        },\n"
            + "        {\n"
            + "          \"title\": \"title\",\n"
            + "          \"description\": \"description\",\n"
            + "          \"url\": \"url\"\n"
            + "        }\n"
            + "      ],\n"
            + "      \"settingsSchema\": [\n"
            + "        {\n"
            + "          \"type\": \"text\",\n"
            + "          \"defaultValue\": \"defaultValue\",\n"
            + "          \"validation\": {\n"
            + "            \"pattern\": \"pattern\",\n"
            + "            \"errorMessage\": \"errorMessage\"\n"
            + "          },\n"
            + "          \"validations\": [\n"
            + "            {\n"
            + "              \"pattern\": \"pattern\",\n"
            + "              \"errorMessage\": \"errorMessage\"\n"
            + "            },\n"
            + "            {\n"
            + "              \"pattern\": \"pattern\",\n"
            + "              \"errorMessage\": \"errorMessage\"\n"
            + "            }\n"
            + "          ],\n"
            + "          \"key\": \"key\",\n"
            + "          \"displayName\": \"displayName\",\n"
            + "          \"description\": \"description\",\n"
            + "          \"visibility\": \"VISIBLE\",\n"
            + "          \"required\": true\n"
            + "        },\n"
            + "        {\n"
            + "          \"type\": \"text\",\n"
            + "          \"defaultValue\": \"defaultValue\",\n"
            + "          \"validation\": {\n"
            + "            \"pattern\": \"pattern\",\n"
            + "            \"errorMessage\": \"errorMessage\"\n"
            + "          },\n"
            + "          \"validations\": [\n"
            + "            {\n"
            + "              \"pattern\": \"pattern\",\n"
            + "              \"errorMessage\": \"errorMessage\"\n"
            + "            },\n"
            + "            {\n"
            + "              \"pattern\": \"pattern\",\n"
            + "              \"errorMessage\": \"errorMessage\"\n"
            + "            }\n"
            + "          ],\n"
            + "          \"key\": \"key\",\n"
            + "          \"displayName\": \"displayName\",\n"
            + "          \"description\": \"description\",\n"
            + "          \"visibility\": \"VISIBLE\",\n"
            + "          \"required\": true\n"
            + "        }\n"
            + "      ]\n"
            + "    }\n"
            + "  ],\n"
            + "  \"number\": 1,\n"
            + "  \"size\": 1,\n"
            + "  \"totalElements\": 1000000,\n"
            + "  \"totalPages\": 1\n"
            + "}";
        JsonNode actualResponseNode = objectMapper.readTree(actualResponseJson);
        JsonNode expectedResponseNode = objectMapper.readTree(expectedResponseBody);
        Assertions.assertEquals(expectedResponseNode, actualResponseNode, "Response body structure does not match expected");
        if (actualResponseNode.has("type") || actualResponseNode.has("_type") || actualResponseNode.has("kind")) {
            String discriminator = null;
            if (actualResponseNode.has("type")) discriminator = actualResponseNode.get("type").asText();
            else if (actualResponseNode.has("_type")) discriminator = actualResponseNode.get("_type").asText();
            else if (actualResponseNode.has("kind")) discriminator = actualResponseNode.get("kind").asText();
            Assertions.assertNotNull(discriminator, "Union type should have a discriminator field");
            Assertions.assertFalse(discriminator.isEmpty(), "Union discriminator should not be empty");
        }
        
        if (!actualResponseNode.isNull()) {
            Assertions.assertTrue(actualResponseNode.isObject() || actualResponseNode.isArray() || actualResponseNode.isValueNode(), "response should be a valid JSON value");
        }
        
        if (actualResponseNode.isArray()) {
            Assertions.assertTrue(actualResponseNode.size() >= 0, "Array should have valid size");
        }
        if (actualResponseNode.isObject()) {
            Assertions.assertTrue(actualResponseNode.size() >= 0, "Object should have valid field count");
        }
    }
    @Test
    public void testDelete() throws Exception {
        server.enqueue(new MockResponse()
            .setResponseCode(200)
            .setBody("{}"));
        client.apps().delete("appId");
        RecordedRequest request = server.takeRequest();
        Assertions.assertNotNull(request);
        Assertions.assertEquals("DELETE", request.getMethod());
    }
}
