package com.mavenagi;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.mavenagi.MavenAGI;
import com.mavenagi.core.ObjectMappers;
import com.mavenagi.resources.commons.types.AppUserIdentifier;
import com.mavenagi.resources.commons.types.AppUserIdentifyingPropertyType;
import com.mavenagi.resources.commons.types.EntityIdBase;
import com.mavenagi.resources.commons.types.EntityIdWithoutAgent;
import com.mavenagi.resources.commons.types.EntityType;
import com.mavenagi.resources.commons.types.UserData;
import com.mavenagi.resources.commons.types.VisibilityType;
import com.mavenagi.resources.scenarios.requests.ScenarioDeleteRequest;
import com.mavenagi.resources.scenarios.requests.ScenarioGetRequest;
import com.mavenagi.resources.scenarios.requests.ScenarioPatchRequest;
import com.mavenagi.resources.scenarios.requests.ScenarioResultPatchRequest;
import com.mavenagi.resources.scenarios.requests.ScenarioRunCancelRequest;
import com.mavenagi.resources.scenarios.requests.ScenarioRunGetRequest;
import com.mavenagi.resources.scenarios.requests.ScenarioSuiteDeleteRequest;
import com.mavenagi.resources.scenarios.requests.ScenarioSuiteGetRequest;
import com.mavenagi.resources.scenarios.requests.ScenarioSuitePatchRequest;
import com.mavenagi.resources.scenarios.types.Scenario;
import com.mavenagi.resources.scenarios.types.ScenarioAppUserSetup;
import com.mavenagi.resources.scenarios.types.ScenarioConversationSetup;
import com.mavenagi.resources.scenarios.types.ScenarioRequest;
import com.mavenagi.resources.scenarios.types.ScenarioResult;
import com.mavenagi.resources.scenarios.types.ScenarioResultSearchFilter;
import com.mavenagi.resources.scenarios.types.ScenarioResultSearchRequest;
import com.mavenagi.resources.scenarios.types.ScenarioResultSearchResponse;
import com.mavenagi.resources.scenarios.types.ScenarioResultStatus;
import com.mavenagi.resources.scenarios.types.ScenarioRun;
import com.mavenagi.resources.scenarios.types.ScenarioRunRequest;
import com.mavenagi.resources.scenarios.types.ScenarioRunSearchRequest;
import com.mavenagi.resources.scenarios.types.ScenarioRunSearchResponse;
import com.mavenagi.resources.scenarios.types.ScenarioRunTarget;
import com.mavenagi.resources.scenarios.types.ScenarioSearchRequest;
import com.mavenagi.resources.scenarios.types.ScenarioSearchResponse;
import com.mavenagi.resources.scenarios.types.ScenarioStatus;
import com.mavenagi.resources.scenarios.types.ScenarioSuite;
import com.mavenagi.resources.scenarios.types.ScenarioSuiteRequest;
import com.mavenagi.resources.scenarios.types.ScenarioSuiteSearchRequest;
import com.mavenagi.resources.scenarios.types.ScenarioSuiteSearchResponse;
import java.util.Arrays;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Optional;
import okhttp3.mockwebserver.MockResponse;
import okhttp3.mockwebserver.MockWebServer;
import okhttp3.mockwebserver.RecordedRequest;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

public class ScenariosWireTest {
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
            .setBody("{\"scenarioId\":{\"referenceId\":\"refund-over-limit\",\"appId\":\"my-test-app\",\"organizationId\":\"acme\",\"agentId\":\"support\",\"type\":\"SCENARIO\"},\"name\":\"Refund over the limit\",\"description\":\"A customer asks for a refund above the self-serve limit\",\"behavior\":\"Ask for a $500 refund on order 1234, and push back once if refused.\",\"expectedOutcome\":\"The agent explains that refunds over $200 need a human, and offers a handoff.\",\"status\":\"ACTIVE\",\"data\":{},\"suiteIds\":[{\"referenceId\":\"billing\",\"appId\":\"my-test-app\",\"organizationId\":\"acme\",\"agentId\":\"support\",\"type\":\"SCENARIO_SUITE\"}],\"createdAt\":\"2026-01-15T10:30:00Z\",\"updatedAt\":\"2026-01-15T10:30:00Z\"}"));
        Scenario response = client.scenarios().createOrUpdate(
            ScenarioRequest
                .builder()
                .scenarioId(
                    EntityIdBase
                        .builder()
                        .referenceId("refund-over-limit")
                        .build()
                )
                .name("Refund over the limit")
                .build()
        );
        RecordedRequest request = server.takeRequest();
        Assertions.assertNotNull(request);
        Assertions.assertEquals("PUT", request.getMethod());
        // Validate request body
        String actualRequestBody = request.getBody().readUtf8();
        String expectedRequestBody = ""
            + "{\n"
            + "  \"scenarioId\": {\n"
            + "    \"referenceId\": \"refund-over-limit\"\n"
            + "  },\n"
            + "  \"name\": \"Refund over the limit\"\n"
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
            + "  \"scenarioId\": {\n"
            + "    \"referenceId\": \"refund-over-limit\",\n"
            + "    \"appId\": \"my-test-app\",\n"
            + "    \"organizationId\": \"acme\",\n"
            + "    \"agentId\": \"support\",\n"
            + "    \"type\": \"SCENARIO\"\n"
            + "  },\n"
            + "  \"name\": \"Refund over the limit\",\n"
            + "  \"description\": \"A customer asks for a refund above the self-serve limit\",\n"
            + "  \"behavior\": \"Ask for a $500 refund on order 1234, and push back once if refused.\",\n"
            + "  \"expectedOutcome\": \"The agent explains that refunds over $200 need a human, and offers a handoff.\",\n"
            + "  \"status\": \"ACTIVE\",\n"
            + "  \"data\": {},\n"
            + "  \"suiteIds\": [\n"
            + "    {\n"
            + "      \"referenceId\": \"billing\",\n"
            + "      \"appId\": \"my-test-app\",\n"
            + "      \"organizationId\": \"acme\",\n"
            + "      \"agentId\": \"support\",\n"
            + "      \"type\": \"SCENARIO_SUITE\"\n"
            + "    }\n"
            + "  ],\n"
            + "  \"createdAt\": \"2026-01-15T10:30:00Z\",\n"
            + "  \"updatedAt\": \"2026-01-15T10:30:00Z\"\n"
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
            .setBody("{\"scenarioId\":{\"referenceId\":\"refund-over-limit\",\"appId\":\"my-test-app\",\"organizationId\":\"acme\",\"agentId\":\"support\",\"type\":\"SCENARIO\"},\"name\":\"Refund over the limit\",\"description\":\"A customer asks for a refund above the self-serve limit\",\"behavior\":\"Ask for a $500 refund on order 1234, and push back once if refused.\",\"expectedOutcome\":\"The agent explains that refunds over $200 need a human, and offers a handoff.\",\"status\":\"ACTIVE\",\"data\":{},\"suiteIds\":[{\"referenceId\":\"billing\",\"appId\":\"my-test-app\",\"organizationId\":\"acme\",\"agentId\":\"support\",\"type\":\"SCENARIO_SUITE\"}],\"createdAt\":\"2026-01-15T10:30:00Z\",\"updatedAt\":\"2026-01-15T10:30:00Z\"}"));
        Scenario response = client.scenarios().get(
            "refund-over-limit",
            ScenarioGetRequest
                .builder()
                .build()
        );
        RecordedRequest request = server.takeRequest();
        Assertions.assertNotNull(request);
        Assertions.assertEquals("GET", request.getMethod());
        
        // Validate response body
        Assertions.assertNotNull(response, "Response should not be null");
        String actualResponseJson = objectMapper.writeValueAsString(response);
        String expectedResponseBody = ""
            + "{\n"
            + "  \"scenarioId\": {\n"
            + "    \"referenceId\": \"refund-over-limit\",\n"
            + "    \"appId\": \"my-test-app\",\n"
            + "    \"organizationId\": \"acme\",\n"
            + "    \"agentId\": \"support\",\n"
            + "    \"type\": \"SCENARIO\"\n"
            + "  },\n"
            + "  \"name\": \"Refund over the limit\",\n"
            + "  \"description\": \"A customer asks for a refund above the self-serve limit\",\n"
            + "  \"behavior\": \"Ask for a $500 refund on order 1234, and push back once if refused.\",\n"
            + "  \"expectedOutcome\": \"The agent explains that refunds over $200 need a human, and offers a handoff.\",\n"
            + "  \"status\": \"ACTIVE\",\n"
            + "  \"data\": {},\n"
            + "  \"suiteIds\": [\n"
            + "    {\n"
            + "      \"referenceId\": \"billing\",\n"
            + "      \"appId\": \"my-test-app\",\n"
            + "      \"organizationId\": \"acme\",\n"
            + "      \"agentId\": \"support\",\n"
            + "      \"type\": \"SCENARIO_SUITE\"\n"
            + "    }\n"
            + "  ],\n"
            + "  \"createdAt\": \"2026-01-15T10:30:00Z\",\n"
            + "  \"updatedAt\": \"2026-01-15T10:30:00Z\"\n"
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
            .setBody("{\"scenarioId\":{\"referenceId\":\"refund-over-limit\",\"appId\":\"my-test-app\",\"organizationId\":\"acme\",\"agentId\":\"support\",\"type\":\"SCENARIO\"},\"name\":\"Refund over the limit\",\"description\":\"A customer asks for a refund above the self-serve limit\",\"behavior\":\"Ask for a $500 refund on order 1234, and push back once if refused.\",\"expectedOutcome\":\"The agent explains that refunds over $200 need a human, and offers a handoff.\",\"status\":\"ACTIVE\",\"data\":{},\"suiteIds\":[{\"referenceId\":\"billing\",\"appId\":\"my-test-app\",\"organizationId\":\"acme\",\"agentId\":\"support\",\"type\":\"SCENARIO_SUITE\"}],\"createdAt\":\"2026-01-15T10:30:00Z\",\"updatedAt\":\"2026-01-15T10:30:00Z\"}"));
        Scenario response = client.scenarios().patch(
            "refund-over-limit",
            ScenarioPatchRequest
                .builder()
                .description("A customer asks for a refund above the self-serve limit")
                .behavior("Ask for a $500 refund on order 1234, and push back once if refused.")
                .expectedOutcome("The agent explains that refunds over $200 need a human, and offers a handoff.")
                .status(ScenarioStatus.ACTIVE)
                .suiteIds(
                    Optional.of(
                        Arrays.asList(
                            EntityIdWithoutAgent
                                .builder()
                                .referenceId("billing")
                                .appId("my-test-app")
                                .type(EntityType.SCENARIO_SUITE)
                                .build()
                        )
                    )
                )
                .build()
        );
        RecordedRequest request = server.takeRequest();
        Assertions.assertNotNull(request);
        Assertions.assertEquals("PATCH", request.getMethod());
        // Validate request body
        String actualRequestBody = request.getBody().readUtf8();
        String expectedRequestBody = ""
            + "{\n"
            + "  \"description\": \"A customer asks for a refund above the self-serve limit\",\n"
            + "  \"behavior\": \"Ask for a $500 refund on order 1234, and push back once if refused.\",\n"
            + "  \"expectedOutcome\": \"The agent explains that refunds over $200 need a human, and offers a handoff.\",\n"
            + "  \"status\": \"ACTIVE\",\n"
            + "  \"suiteIds\": [\n"
            + "    {\n"
            + "      \"referenceId\": \"billing\",\n"
            + "      \"appId\": \"my-test-app\",\n"
            + "      \"type\": \"SCENARIO_SUITE\"\n"
            + "    }\n"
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
            + "  \"scenarioId\": {\n"
            + "    \"referenceId\": \"refund-over-limit\",\n"
            + "    \"appId\": \"my-test-app\",\n"
            + "    \"organizationId\": \"acme\",\n"
            + "    \"agentId\": \"support\",\n"
            + "    \"type\": \"SCENARIO\"\n"
            + "  },\n"
            + "  \"name\": \"Refund over the limit\",\n"
            + "  \"description\": \"A customer asks for a refund above the self-serve limit\",\n"
            + "  \"behavior\": \"Ask for a $500 refund on order 1234, and push back once if refused.\",\n"
            + "  \"expectedOutcome\": \"The agent explains that refunds over $200 need a human, and offers a handoff.\",\n"
            + "  \"status\": \"ACTIVE\",\n"
            + "  \"data\": {},\n"
            + "  \"suiteIds\": [\n"
            + "    {\n"
            + "      \"referenceId\": \"billing\",\n"
            + "      \"appId\": \"my-test-app\",\n"
            + "      \"organizationId\": \"acme\",\n"
            + "      \"agentId\": \"support\",\n"
            + "      \"type\": \"SCENARIO_SUITE\"\n"
            + "    }\n"
            + "  ],\n"
            + "  \"createdAt\": \"2026-01-15T10:30:00Z\",\n"
            + "  \"updatedAt\": \"2026-01-15T10:30:00Z\"\n"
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
        client.scenarios().delete(
            "refund-over-limit",
            ScenarioDeleteRequest
                .builder()
                .build()
        );
        RecordedRequest request = server.takeRequest();
        Assertions.assertNotNull(request);
        Assertions.assertEquals("DELETE", request.getMethod());
    }
    @Test
    public void testSearch() throws Exception {
        server.enqueue(new MockResponse()
            .setResponseCode(200)
            .setBody("{\"number\":0,\"size\":20,\"totalElements\":1,\"totalPages\":1,\"scenarios\":[{\"scenarioId\":{\"referenceId\":\"refund-over-limit\",\"appId\":\"my-test-app\",\"organizationId\":\"acme\",\"agentId\":\"support\",\"type\":\"SCENARIO\"},\"name\":\"Refund over the limit\",\"description\":\"A customer asks for a refund above the self-serve limit\",\"behavior\":\"Ask for a $500 refund on order 1234, and push back once if refused.\",\"expectedOutcome\":\"The agent explains that refunds over $200 need a human, and offers a handoff.\",\"status\":\"ACTIVE\",\"data\":{},\"suiteIds\":[{\"referenceId\":\"billing\",\"appId\":\"my-test-app\",\"organizationId\":\"acme\",\"agentId\":\"support\",\"type\":\"SCENARIO_SUITE\"}],\"createdAt\":\"2026-01-15T10:30:00Z\",\"updatedAt\":\"2026-01-15T10:30:00Z\"}]}"));
        ScenarioSearchResponse response = client.scenarios().search(
            ScenarioSearchRequest
                .builder()
                .page(0)
                .size(20)
                .build()
        );
        RecordedRequest request = server.takeRequest();
        Assertions.assertNotNull(request);
        Assertions.assertEquals("POST", request.getMethod());
        // Validate request body
        String actualRequestBody = request.getBody().readUtf8();
        String expectedRequestBody = ""
            + "{\n"
            + "  \"page\": 0,\n"
            + "  \"size\": 20\n"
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
            + "  \"number\": 0,\n"
            + "  \"size\": 20,\n"
            + "  \"totalElements\": 1,\n"
            + "  \"totalPages\": 1,\n"
            + "  \"scenarios\": [\n"
            + "    {\n"
            + "      \"scenarioId\": {\n"
            + "        \"referenceId\": \"refund-over-limit\",\n"
            + "        \"appId\": \"my-test-app\",\n"
            + "        \"organizationId\": \"acme\",\n"
            + "        \"agentId\": \"support\",\n"
            + "        \"type\": \"SCENARIO\"\n"
            + "      },\n"
            + "      \"name\": \"Refund over the limit\",\n"
            + "      \"description\": \"A customer asks for a refund above the self-serve limit\",\n"
            + "      \"behavior\": \"Ask for a $500 refund on order 1234, and push back once if refused.\",\n"
            + "      \"expectedOutcome\": \"The agent explains that refunds over $200 need a human, and offers a handoff.\",\n"
            + "      \"status\": \"ACTIVE\",\n"
            + "      \"data\": {},\n"
            + "      \"suiteIds\": [\n"
            + "        {\n"
            + "          \"referenceId\": \"billing\",\n"
            + "          \"appId\": \"my-test-app\",\n"
            + "          \"organizationId\": \"acme\",\n"
            + "          \"agentId\": \"support\",\n"
            + "          \"type\": \"SCENARIO_SUITE\"\n"
            + "        }\n"
            + "      ],\n"
            + "      \"createdAt\": \"2026-01-15T10:30:00Z\",\n"
            + "      \"updatedAt\": \"2026-01-15T10:30:00Z\"\n"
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
    public void testCreateOrUpdateSuite() throws Exception {
        server.enqueue(new MockResponse()
            .setResponseCode(200)
            .setBody("{\"suiteId\":{\"referenceId\":\"billing\",\"appId\":\"my-test-app\",\"organizationId\":\"acme\",\"agentId\":\"support\",\"type\":\"SCENARIO_SUITE\"},\"name\":\"Billing\",\"description\":\"Refunds, invoices and plan changes\",\"status\":\"ACTIVE\",\"conversationSetup\":{\"tags\":[\"billing\"],\"metadata\":{\"plan\":\"enterprise\"}},\"userSetup\":[{\"appId\":\"my-test-app\",\"identifiers\":[{\"value\":\"jane@example.com\",\"type\":\"EMAIL\"}],\"data\":{\"name\":{\"value\":\"Jane\",\"visibility\":\"VISIBLE\"}}}],\"data\":{},\"createdAt\":\"2026-01-15T10:30:00Z\",\"updatedAt\":\"2026-01-15T10:30:00Z\"}"));
        ScenarioSuite response = client.scenarios().createOrUpdateSuite(
            ScenarioSuiteRequest
                .builder()
                .suiteId(
                    EntityIdBase
                        .builder()
                        .referenceId("billing")
                        .build()
                )
                .name("Billing")
                .build()
        );
        RecordedRequest request = server.takeRequest();
        Assertions.assertNotNull(request);
        Assertions.assertEquals("PUT", request.getMethod());
        // Validate request body
        String actualRequestBody = request.getBody().readUtf8();
        String expectedRequestBody = ""
            + "{\n"
            + "  \"suiteId\": {\n"
            + "    \"referenceId\": \"billing\"\n"
            + "  },\n"
            + "  \"name\": \"Billing\"\n"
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
            + "  \"suiteId\": {\n"
            + "    \"referenceId\": \"billing\",\n"
            + "    \"appId\": \"my-test-app\",\n"
            + "    \"organizationId\": \"acme\",\n"
            + "    \"agentId\": \"support\",\n"
            + "    \"type\": \"SCENARIO_SUITE\"\n"
            + "  },\n"
            + "  \"name\": \"Billing\",\n"
            + "  \"description\": \"Refunds, invoices and plan changes\",\n"
            + "  \"status\": \"ACTIVE\",\n"
            + "  \"conversationSetup\": {\n"
            + "    \"tags\": [\n"
            + "      \"billing\"\n"
            + "    ],\n"
            + "    \"metadata\": {\n"
            + "      \"plan\": \"enterprise\"\n"
            + "    }\n"
            + "  },\n"
            + "  \"userSetup\": [\n"
            + "    {\n"
            + "      \"appId\": \"my-test-app\",\n"
            + "      \"identifiers\": [\n"
            + "        {\n"
            + "          \"value\": \"jane@example.com\",\n"
            + "          \"type\": \"EMAIL\"\n"
            + "        }\n"
            + "      ],\n"
            + "      \"data\": {\n"
            + "        \"name\": {\n"
            + "          \"value\": \"Jane\",\n"
            + "          \"visibility\": \"VISIBLE\"\n"
            + "        }\n"
            + "      }\n"
            + "    }\n"
            + "  ],\n"
            + "  \"data\": {},\n"
            + "  \"createdAt\": \"2026-01-15T10:30:00Z\",\n"
            + "  \"updatedAt\": \"2026-01-15T10:30:00Z\"\n"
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
    public void testPatchSuite() throws Exception {
        server.enqueue(new MockResponse()
            .setResponseCode(200)
            .setBody("{\"suiteId\":{\"referenceId\":\"billing\",\"appId\":\"my-test-app\",\"organizationId\":\"acme\",\"agentId\":\"support\",\"type\":\"SCENARIO_SUITE\"},\"name\":\"Billing\",\"description\":\"Refunds, invoices and plan changes\",\"status\":\"ACTIVE\",\"conversationSetup\":{\"tags\":[\"billing\"],\"metadata\":{\"plan\":\"enterprise\"}},\"userSetup\":[{\"appId\":\"my-test-app\",\"identifiers\":[{\"value\":\"jane@example.com\",\"type\":\"EMAIL\"}],\"data\":{\"name\":{\"value\":\"Jane\",\"visibility\":\"VISIBLE\"}}}],\"data\":{},\"createdAt\":\"2026-01-15T10:30:00Z\",\"updatedAt\":\"2026-01-15T10:30:00Z\"}"));
        ScenarioSuite response = client.scenarios().patchSuite(
            "billing",
            ScenarioSuitePatchRequest
                .builder()
                .description("Refunds, invoices and plan changes")
                .status(ScenarioStatus.ACTIVE)
                .conversationSetup(
                    ScenarioConversationSetup
                        .builder()
                        .tags(
                            new HashSet<String>(
                                Arrays.asList("billing")
                            )
                        )
                        .metadata(
                            new HashMap<String, String>() {{
                                put("plan", "enterprise");
                            }}
                        )
                        .build()
                )
                .userSetup(
                    Optional.of(
                        Arrays.asList(
                            ScenarioAppUserSetup
                                .builder()
                                .appId("my-test-app")
                                .identifiers(
                                    new HashSet<AppUserIdentifier>(
                                        Arrays.asList(
                                            AppUserIdentifier
                                                .builder()
                                                .value("jane@example.com")
                                                .type(AppUserIdentifyingPropertyType.EMAIL)
                                                .build()
                                        )
                                    )
                                )
                                .data(
                                    new HashMap<String, UserData>() {{
                                        put("name", UserData
                                            .builder()
                                            .value("Jane")
                                            .visibility(VisibilityType.VISIBLE)
                                            .build());
                                    }}
                                )
                                .build()
                        )
                    )
                )
                .build()
        );
        RecordedRequest request = server.takeRequest();
        Assertions.assertNotNull(request);
        Assertions.assertEquals("PATCH", request.getMethod());
        // Validate request body
        String actualRequestBody = request.getBody().readUtf8();
        String expectedRequestBody = ""
            + "{\n"
            + "  \"description\": \"Refunds, invoices and plan changes\",\n"
            + "  \"status\": \"ACTIVE\",\n"
            + "  \"conversationSetup\": {\n"
            + "    \"tags\": [\n"
            + "      \"billing\"\n"
            + "    ],\n"
            + "    \"metadata\": {\n"
            + "      \"plan\": \"enterprise\"\n"
            + "    }\n"
            + "  },\n"
            + "  \"userSetup\": [\n"
            + "    {\n"
            + "      \"appId\": \"my-test-app\",\n"
            + "      \"identifiers\": [\n"
            + "        {\n"
            + "          \"value\": \"jane@example.com\",\n"
            + "          \"type\": \"EMAIL\"\n"
            + "        }\n"
            + "      ],\n"
            + "      \"data\": {\n"
            + "        \"name\": {\n"
            + "          \"value\": \"Jane\",\n"
            + "          \"visibility\": \"VISIBLE\"\n"
            + "        }\n"
            + "      }\n"
            + "    }\n"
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
            + "  \"suiteId\": {\n"
            + "    \"referenceId\": \"billing\",\n"
            + "    \"appId\": \"my-test-app\",\n"
            + "    \"organizationId\": \"acme\",\n"
            + "    \"agentId\": \"support\",\n"
            + "    \"type\": \"SCENARIO_SUITE\"\n"
            + "  },\n"
            + "  \"name\": \"Billing\",\n"
            + "  \"description\": \"Refunds, invoices and plan changes\",\n"
            + "  \"status\": \"ACTIVE\",\n"
            + "  \"conversationSetup\": {\n"
            + "    \"tags\": [\n"
            + "      \"billing\"\n"
            + "    ],\n"
            + "    \"metadata\": {\n"
            + "      \"plan\": \"enterprise\"\n"
            + "    }\n"
            + "  },\n"
            + "  \"userSetup\": [\n"
            + "    {\n"
            + "      \"appId\": \"my-test-app\",\n"
            + "      \"identifiers\": [\n"
            + "        {\n"
            + "          \"value\": \"jane@example.com\",\n"
            + "          \"type\": \"EMAIL\"\n"
            + "        }\n"
            + "      ],\n"
            + "      \"data\": {\n"
            + "        \"name\": {\n"
            + "          \"value\": \"Jane\",\n"
            + "          \"visibility\": \"VISIBLE\"\n"
            + "        }\n"
            + "      }\n"
            + "    }\n"
            + "  ],\n"
            + "  \"data\": {},\n"
            + "  \"createdAt\": \"2026-01-15T10:30:00Z\",\n"
            + "  \"updatedAt\": \"2026-01-15T10:30:00Z\"\n"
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
    public void testGetSuite() throws Exception {
        server.enqueue(new MockResponse()
            .setResponseCode(200)
            .setBody("{\"suiteId\":{\"referenceId\":\"billing\",\"appId\":\"my-test-app\",\"organizationId\":\"acme\",\"agentId\":\"support\",\"type\":\"SCENARIO_SUITE\"},\"name\":\"Billing\",\"description\":\"Refunds, invoices and plan changes\",\"status\":\"ACTIVE\",\"conversationSetup\":{\"tags\":[\"billing\"],\"metadata\":{\"plan\":\"enterprise\"}},\"userSetup\":[{\"appId\":\"my-test-app\",\"identifiers\":[{\"value\":\"jane@example.com\",\"type\":\"EMAIL\"}],\"data\":{\"name\":{\"value\":\"Jane\",\"visibility\":\"VISIBLE\"}}}],\"data\":{},\"createdAt\":\"2026-01-15T10:30:00Z\",\"updatedAt\":\"2026-01-15T10:30:00Z\"}"));
        ScenarioSuite response = client.scenarios().getSuite(
            "billing",
            ScenarioSuiteGetRequest
                .builder()
                .build()
        );
        RecordedRequest request = server.takeRequest();
        Assertions.assertNotNull(request);
        Assertions.assertEquals("GET", request.getMethod());
        
        // Validate response body
        Assertions.assertNotNull(response, "Response should not be null");
        String actualResponseJson = objectMapper.writeValueAsString(response);
        String expectedResponseBody = ""
            + "{\n"
            + "  \"suiteId\": {\n"
            + "    \"referenceId\": \"billing\",\n"
            + "    \"appId\": \"my-test-app\",\n"
            + "    \"organizationId\": \"acme\",\n"
            + "    \"agentId\": \"support\",\n"
            + "    \"type\": \"SCENARIO_SUITE\"\n"
            + "  },\n"
            + "  \"name\": \"Billing\",\n"
            + "  \"description\": \"Refunds, invoices and plan changes\",\n"
            + "  \"status\": \"ACTIVE\",\n"
            + "  \"conversationSetup\": {\n"
            + "    \"tags\": [\n"
            + "      \"billing\"\n"
            + "    ],\n"
            + "    \"metadata\": {\n"
            + "      \"plan\": \"enterprise\"\n"
            + "    }\n"
            + "  },\n"
            + "  \"userSetup\": [\n"
            + "    {\n"
            + "      \"appId\": \"my-test-app\",\n"
            + "      \"identifiers\": [\n"
            + "        {\n"
            + "          \"value\": \"jane@example.com\",\n"
            + "          \"type\": \"EMAIL\"\n"
            + "        }\n"
            + "      ],\n"
            + "      \"data\": {\n"
            + "        \"name\": {\n"
            + "          \"value\": \"Jane\",\n"
            + "          \"visibility\": \"VISIBLE\"\n"
            + "        }\n"
            + "      }\n"
            + "    }\n"
            + "  ],\n"
            + "  \"data\": {},\n"
            + "  \"createdAt\": \"2026-01-15T10:30:00Z\",\n"
            + "  \"updatedAt\": \"2026-01-15T10:30:00Z\"\n"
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
    public void testDeleteSuite() throws Exception {
        server.enqueue(new MockResponse()
            .setResponseCode(200)
            .setBody("{}"));
        client.scenarios().deleteSuite(
            "billing",
            ScenarioSuiteDeleteRequest
                .builder()
                .build()
        );
        RecordedRequest request = server.takeRequest();
        Assertions.assertNotNull(request);
        Assertions.assertEquals("DELETE", request.getMethod());
    }
    @Test
    public void testSearchSuites() throws Exception {
        server.enqueue(new MockResponse()
            .setResponseCode(200)
            .setBody("{\"number\":0,\"size\":20,\"totalElements\":1,\"totalPages\":1,\"suites\":[{\"suiteId\":{\"referenceId\":\"billing\",\"appId\":\"my-test-app\",\"organizationId\":\"acme\",\"agentId\":\"support\",\"type\":\"SCENARIO_SUITE\"},\"name\":\"Billing\",\"description\":\"Refunds, invoices and plan changes\",\"status\":\"ACTIVE\",\"conversationSetup\":{\"tags\":[\"billing\"],\"metadata\":{\"plan\":\"enterprise\"}},\"userSetup\":[{\"appId\":\"my-test-app\",\"identifiers\":[{\"value\":\"jane@example.com\",\"type\":\"EMAIL\"}],\"data\":{\"name\":{\"value\":\"Jane\",\"visibility\":\"VISIBLE\"}}}],\"data\":{},\"createdAt\":\"2026-01-15T10:30:00Z\",\"updatedAt\":\"2026-01-15T10:30:00Z\"}]}"));
        ScenarioSuiteSearchResponse response = client.scenarios().searchSuites(
            ScenarioSuiteSearchRequest
                .builder()
                .page(0)
                .size(20)
                .build()
        );
        RecordedRequest request = server.takeRequest();
        Assertions.assertNotNull(request);
        Assertions.assertEquals("POST", request.getMethod());
        // Validate request body
        String actualRequestBody = request.getBody().readUtf8();
        String expectedRequestBody = ""
            + "{\n"
            + "  \"page\": 0,\n"
            + "  \"size\": 20\n"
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
            + "  \"number\": 0,\n"
            + "  \"size\": 20,\n"
            + "  \"totalElements\": 1,\n"
            + "  \"totalPages\": 1,\n"
            + "  \"suites\": [\n"
            + "    {\n"
            + "      \"suiteId\": {\n"
            + "        \"referenceId\": \"billing\",\n"
            + "        \"appId\": \"my-test-app\",\n"
            + "        \"organizationId\": \"acme\",\n"
            + "        \"agentId\": \"support\",\n"
            + "        \"type\": \"SCENARIO_SUITE\"\n"
            + "      },\n"
            + "      \"name\": \"Billing\",\n"
            + "      \"description\": \"Refunds, invoices and plan changes\",\n"
            + "      \"status\": \"ACTIVE\",\n"
            + "      \"conversationSetup\": {\n"
            + "        \"tags\": [\n"
            + "          \"billing\"\n"
            + "        ],\n"
            + "        \"metadata\": {\n"
            + "          \"plan\": \"enterprise\"\n"
            + "        }\n"
            + "      },\n"
            + "      \"userSetup\": [\n"
            + "        {\n"
            + "          \"appId\": \"my-test-app\",\n"
            + "          \"identifiers\": [\n"
            + "            {\n"
            + "              \"value\": \"jane@example.com\",\n"
            + "              \"type\": \"EMAIL\"\n"
            + "            }\n"
            + "          ],\n"
            + "          \"data\": {\n"
            + "            \"name\": {\n"
            + "              \"value\": \"Jane\",\n"
            + "              \"visibility\": \"VISIBLE\"\n"
            + "            }\n"
            + "          }\n"
            + "        }\n"
            + "      ],\n"
            + "      \"data\": {},\n"
            + "      \"createdAt\": \"2026-01-15T10:30:00Z\",\n"
            + "      \"updatedAt\": \"2026-01-15T10:30:00Z\"\n"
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
    public void testStartRun() throws Exception {
        server.enqueue(new MockResponse()
            .setResponseCode(200)
            .setBody("{\"runId\":{\"referenceId\":\"nightly-2026-10-09\",\"appId\":\"my-test-app\",\"organizationId\":\"acme\",\"agentId\":\"support\",\"type\":\"SCENARIO_RUN\"},\"suiteIds\":[{\"referenceId\":\"billing\",\"appId\":\"my-test-app\",\"organizationId\":\"acme\",\"agentId\":\"support\",\"type\":\"SCENARIO_SUITE\"}],\"description\":\"Nightly billing run\",\"status\":\"RUNNING\",\"counts\":{\"pending\":1,\"running\":1,\"passed\":2,\"failed\":0,\"error\":0,\"timedOut\":0},\"deadlineAt\":\"2026-10-09T11:30:00Z\",\"createdAt\":\"2026-10-09T10:30:00Z\",\"updatedAt\":\"2026-10-09T10:30:00Z\"}"));
        ScenarioRun response = client.scenarios().startRun(
            ScenarioRunRequest
                .builder()
                .runId(
                    EntityIdBase
                        .builder()
                        .referenceId("nightly-2026-10-09")
                        .build()
                )
                .description("Nightly billing run")
                .targets(
                    Optional.of(
                        Arrays.asList(
                            ScenarioRunTarget
                                .builder()
                                .suiteId(
                                    EntityIdWithoutAgent
                                        .builder()
                                        .referenceId("billing")
                                        .appId("my-test-app")
                                        .type(EntityType.SCENARIO_SUITE)
                                        .build()
                                )
                                .build()
                        )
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
            + "  \"runId\": {\n"
            + "    \"referenceId\": \"nightly-2026-10-09\"\n"
            + "  },\n"
            + "  \"description\": \"Nightly billing run\",\n"
            + "  \"targets\": [\n"
            + "    {\n"
            + "      \"suiteId\": {\n"
            + "        \"referenceId\": \"billing\",\n"
            + "        \"appId\": \"my-test-app\",\n"
            + "        \"type\": \"SCENARIO_SUITE\"\n"
            + "      }\n"
            + "    }\n"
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
            + "  \"runId\": {\n"
            + "    \"referenceId\": \"nightly-2026-10-09\",\n"
            + "    \"appId\": \"my-test-app\",\n"
            + "    \"organizationId\": \"acme\",\n"
            + "    \"agentId\": \"support\",\n"
            + "    \"type\": \"SCENARIO_RUN\"\n"
            + "  },\n"
            + "  \"suiteIds\": [\n"
            + "    {\n"
            + "      \"referenceId\": \"billing\",\n"
            + "      \"appId\": \"my-test-app\",\n"
            + "      \"organizationId\": \"acme\",\n"
            + "      \"agentId\": \"support\",\n"
            + "      \"type\": \"SCENARIO_SUITE\"\n"
            + "    }\n"
            + "  ],\n"
            + "  \"description\": \"Nightly billing run\",\n"
            + "  \"status\": \"RUNNING\",\n"
            + "  \"counts\": {\n"
            + "    \"pending\": 1,\n"
            + "    \"running\": 1,\n"
            + "    \"passed\": 2,\n"
            + "    \"failed\": 0,\n"
            + "    \"error\": 0,\n"
            + "    \"timedOut\": 0\n"
            + "  },\n"
            + "  \"deadlineAt\": \"2026-10-09T11:30:00Z\",\n"
            + "  \"createdAt\": \"2026-10-09T10:30:00Z\",\n"
            + "  \"updatedAt\": \"2026-10-09T10:30:00Z\"\n"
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
    public void testGetRun() throws Exception {
        server.enqueue(new MockResponse()
            .setResponseCode(200)
            .setBody("{\"runId\":{\"referenceId\":\"nightly-2026-10-09\",\"appId\":\"my-test-app\",\"organizationId\":\"acme\",\"agentId\":\"support\",\"type\":\"SCENARIO_RUN\"},\"suiteIds\":[{\"referenceId\":\"billing\",\"appId\":\"my-test-app\",\"organizationId\":\"acme\",\"agentId\":\"support\",\"type\":\"SCENARIO_SUITE\"}],\"description\":\"Nightly billing run\",\"status\":\"RUNNING\",\"counts\":{\"pending\":1,\"running\":1,\"passed\":2,\"failed\":0,\"error\":0,\"timedOut\":0},\"deadlineAt\":\"2026-10-09T11:30:00Z\",\"createdAt\":\"2026-10-09T10:30:00Z\",\"updatedAt\":\"2026-10-09T10:30:00Z\"}"));
        ScenarioRun response = client.scenarios().getRun(
            "nightly-2026-10-09",
            ScenarioRunGetRequest
                .builder()
                .build()
        );
        RecordedRequest request = server.takeRequest();
        Assertions.assertNotNull(request);
        Assertions.assertEquals("GET", request.getMethod());
        
        // Validate response body
        Assertions.assertNotNull(response, "Response should not be null");
        String actualResponseJson = objectMapper.writeValueAsString(response);
        String expectedResponseBody = ""
            + "{\n"
            + "  \"runId\": {\n"
            + "    \"referenceId\": \"nightly-2026-10-09\",\n"
            + "    \"appId\": \"my-test-app\",\n"
            + "    \"organizationId\": \"acme\",\n"
            + "    \"agentId\": \"support\",\n"
            + "    \"type\": \"SCENARIO_RUN\"\n"
            + "  },\n"
            + "  \"suiteIds\": [\n"
            + "    {\n"
            + "      \"referenceId\": \"billing\",\n"
            + "      \"appId\": \"my-test-app\",\n"
            + "      \"organizationId\": \"acme\",\n"
            + "      \"agentId\": \"support\",\n"
            + "      \"type\": \"SCENARIO_SUITE\"\n"
            + "    }\n"
            + "  ],\n"
            + "  \"description\": \"Nightly billing run\",\n"
            + "  \"status\": \"RUNNING\",\n"
            + "  \"counts\": {\n"
            + "    \"pending\": 1,\n"
            + "    \"running\": 1,\n"
            + "    \"passed\": 2,\n"
            + "    \"failed\": 0,\n"
            + "    \"error\": 0,\n"
            + "    \"timedOut\": 0\n"
            + "  },\n"
            + "  \"deadlineAt\": \"2026-10-09T11:30:00Z\",\n"
            + "  \"createdAt\": \"2026-10-09T10:30:00Z\",\n"
            + "  \"updatedAt\": \"2026-10-09T10:30:00Z\"\n"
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
    public void testCancelRun() throws Exception {
        server.enqueue(new MockResponse()
            .setResponseCode(200)
            .setBody("{\"runId\":{\"referenceId\":\"nightly-2026-10-09\",\"appId\":\"my-test-app\",\"organizationId\":\"acme\",\"agentId\":\"support\",\"type\":\"SCENARIO_RUN\"},\"suiteIds\":[{\"referenceId\":\"billing\",\"appId\":\"my-test-app\",\"organizationId\":\"acme\",\"agentId\":\"support\",\"type\":\"SCENARIO_SUITE\"}],\"description\":\"Nightly billing run\",\"status\":\"RUNNING\",\"counts\":{\"pending\":1,\"running\":1,\"passed\":2,\"failed\":0,\"error\":0,\"timedOut\":0},\"deadlineAt\":\"2026-10-09T11:30:00Z\",\"createdAt\":\"2026-10-09T10:30:00Z\",\"updatedAt\":\"2026-10-09T10:30:00Z\"}"));
        ScenarioRun response = client.scenarios().cancelRun(
            "nightly-2026-10-09",
            ScenarioRunCancelRequest
                .builder()
                .build()
        );
        RecordedRequest request = server.takeRequest();
        Assertions.assertNotNull(request);
        Assertions.assertEquals("POST", request.getMethod());
        
        // Validate response body
        Assertions.assertNotNull(response, "Response should not be null");
        String actualResponseJson = objectMapper.writeValueAsString(response);
        String expectedResponseBody = ""
            + "{\n"
            + "  \"runId\": {\n"
            + "    \"referenceId\": \"nightly-2026-10-09\",\n"
            + "    \"appId\": \"my-test-app\",\n"
            + "    \"organizationId\": \"acme\",\n"
            + "    \"agentId\": \"support\",\n"
            + "    \"type\": \"SCENARIO_RUN\"\n"
            + "  },\n"
            + "  \"suiteIds\": [\n"
            + "    {\n"
            + "      \"referenceId\": \"billing\",\n"
            + "      \"appId\": \"my-test-app\",\n"
            + "      \"organizationId\": \"acme\",\n"
            + "      \"agentId\": \"support\",\n"
            + "      \"type\": \"SCENARIO_SUITE\"\n"
            + "    }\n"
            + "  ],\n"
            + "  \"description\": \"Nightly billing run\",\n"
            + "  \"status\": \"RUNNING\",\n"
            + "  \"counts\": {\n"
            + "    \"pending\": 1,\n"
            + "    \"running\": 1,\n"
            + "    \"passed\": 2,\n"
            + "    \"failed\": 0,\n"
            + "    \"error\": 0,\n"
            + "    \"timedOut\": 0\n"
            + "  },\n"
            + "  \"deadlineAt\": \"2026-10-09T11:30:00Z\",\n"
            + "  \"createdAt\": \"2026-10-09T10:30:00Z\",\n"
            + "  \"updatedAt\": \"2026-10-09T10:30:00Z\"\n"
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
    public void testSearchRuns() throws Exception {
        server.enqueue(new MockResponse()
            .setResponseCode(200)
            .setBody("{\"number\":0,\"size\":20,\"totalElements\":1,\"totalPages\":1,\"runs\":[{\"runId\":{\"referenceId\":\"nightly-2026-10-09\",\"appId\":\"my-test-app\",\"organizationId\":\"acme\",\"agentId\":\"support\",\"type\":\"SCENARIO_RUN\"},\"suiteIds\":[{\"referenceId\":\"billing\",\"appId\":\"my-test-app\",\"organizationId\":\"acme\",\"agentId\":\"support\",\"type\":\"SCENARIO_SUITE\"}],\"description\":\"Nightly billing run\",\"status\":\"RUNNING\",\"counts\":{\"pending\":1,\"running\":1,\"passed\":2,\"failed\":0,\"error\":0,\"timedOut\":0},\"deadlineAt\":\"2026-10-09T11:30:00Z\",\"createdAt\":\"2026-10-09T10:30:00Z\",\"updatedAt\":\"2026-10-09T10:30:00Z\"}]}"));
        ScenarioRunSearchResponse response = client.scenarios().searchRuns(
            ScenarioRunSearchRequest
                .builder()
                .page(0)
                .size(20)
                .build()
        );
        RecordedRequest request = server.takeRequest();
        Assertions.assertNotNull(request);
        Assertions.assertEquals("POST", request.getMethod());
        // Validate request body
        String actualRequestBody = request.getBody().readUtf8();
        String expectedRequestBody = ""
            + "{\n"
            + "  \"page\": 0,\n"
            + "  \"size\": 20\n"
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
            + "  \"number\": 0,\n"
            + "  \"size\": 20,\n"
            + "  \"totalElements\": 1,\n"
            + "  \"totalPages\": 1,\n"
            + "  \"runs\": [\n"
            + "    {\n"
            + "      \"runId\": {\n"
            + "        \"referenceId\": \"nightly-2026-10-09\",\n"
            + "        \"appId\": \"my-test-app\",\n"
            + "        \"organizationId\": \"acme\",\n"
            + "        \"agentId\": \"support\",\n"
            + "        \"type\": \"SCENARIO_RUN\"\n"
            + "      },\n"
            + "      \"suiteIds\": [\n"
            + "        {\n"
            + "          \"referenceId\": \"billing\",\n"
            + "          \"appId\": \"my-test-app\",\n"
            + "          \"organizationId\": \"acme\",\n"
            + "          \"agentId\": \"support\",\n"
            + "          \"type\": \"SCENARIO_SUITE\"\n"
            + "        }\n"
            + "      ],\n"
            + "      \"description\": \"Nightly billing run\",\n"
            + "      \"status\": \"RUNNING\",\n"
            + "      \"counts\": {\n"
            + "        \"pending\": 1,\n"
            + "        \"running\": 1,\n"
            + "        \"passed\": 2,\n"
            + "        \"failed\": 0,\n"
            + "        \"error\": 0,\n"
            + "        \"timedOut\": 0\n"
            + "      },\n"
            + "      \"deadlineAt\": \"2026-10-09T11:30:00Z\",\n"
            + "      \"createdAt\": \"2026-10-09T10:30:00Z\",\n"
            + "      \"updatedAt\": \"2026-10-09T10:30:00Z\"\n"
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
    public void testSearchResults() throws Exception {
        server.enqueue(new MockResponse()
            .setResponseCode(200)
            .setBody("{\"number\":0,\"size\":20,\"totalElements\":1,\"totalPages\":1,\"results\":[{\"scenarioResultId\":{\"referenceId\":\"sre_123\",\"appId\":\"maven\",\"organizationId\":\"acme\",\"agentId\":\"support\",\"type\":\"SCENARIO_RESULT\"},\"resultId\":\"sre_123\",\"runId\":{\"referenceId\":\"nightly-2026-10-09\",\"appId\":\"my-test-app\",\"organizationId\":\"acme\",\"agentId\":\"support\",\"type\":\"SCENARIO_RUN\"},\"scenarioId\":{\"referenceId\":\"refund-over-limit\",\"appId\":\"my-test-app\",\"organizationId\":\"acme\",\"agentId\":\"support\",\"type\":\"SCENARIO\"},\"suiteId\":{\"referenceId\":\"billing\",\"appId\":\"my-test-app\",\"organizationId\":\"acme\",\"agentId\":\"support\",\"type\":\"SCENARIO_SUITE\"},\"userId\":{\"referenceId\":\"3f2b8c1e-5a4d-3e6f-9b7a-1c2d3e4f5a6b\",\"appId\":\"my-test-app\",\"organizationId\":\"acme\",\"agentId\":\"support\",\"type\":\"USER\"},\"status\":\"PASSED\",\"conversationIds\":[{\"referenceId\":\"conversation-123\",\"appId\":\"my-test-app\",\"organizationId\":\"acme\",\"agentId\":\"support\",\"type\":\"CONVERSATION\"}],\"reason\":\"The agent explained the $200 limit and offered a handoff.\",\"data\":{},\"createdAt\":\"2026-10-09T10:30:00Z\",\"updatedAt\":\"2026-10-09T10:31:00Z\"}]}"));
        ScenarioResultSearchResponse response = client.scenarios().searchResults(
            ScenarioResultSearchRequest
                .builder()
                .page(0)
                .size(20)
                .filter(
                    ScenarioResultSearchFilter
                        .builder()
                        .runIds(
                            Optional.of(
                                Arrays.asList(
                                    EntityIdWithoutAgent
                                        .builder()
                                        .referenceId("nightly-2026-10-09")
                                        .appId("my-test-app")
                                        .type(EntityType.SCENARIO_RUN)
                                        .build()
                                )
                            )
                        )
                        .build()
                )
                .build()
        );
        RecordedRequest request = server.takeRequest();
        Assertions.assertNotNull(request);
        Assertions.assertEquals("POST", request.getMethod());
        // Validate request body
        String actualRequestBody = request.getBody().readUtf8();
        String expectedRequestBody = ""
            + "{\n"
            + "  \"page\": 0,\n"
            + "  \"size\": 20,\n"
            + "  \"filter\": {\n"
            + "    \"runIds\": [\n"
            + "      {\n"
            + "        \"referenceId\": \"nightly-2026-10-09\",\n"
            + "        \"appId\": \"my-test-app\",\n"
            + "        \"type\": \"SCENARIO_RUN\"\n"
            + "      }\n"
            + "    ]\n"
            + "  }\n"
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
            + "  \"number\": 0,\n"
            + "  \"size\": 20,\n"
            + "  \"totalElements\": 1,\n"
            + "  \"totalPages\": 1,\n"
            + "  \"results\": [\n"
            + "    {\n"
            + "      \"scenarioResultId\": {\n"
            + "        \"referenceId\": \"sre_123\",\n"
            + "        \"appId\": \"maven\",\n"
            + "        \"organizationId\": \"acme\",\n"
            + "        \"agentId\": \"support\",\n"
            + "        \"type\": \"SCENARIO_RESULT\"\n"
            + "      },\n"
            + "      \"resultId\": \"sre_123\",\n"
            + "      \"runId\": {\n"
            + "        \"referenceId\": \"nightly-2026-10-09\",\n"
            + "        \"appId\": \"my-test-app\",\n"
            + "        \"organizationId\": \"acme\",\n"
            + "        \"agentId\": \"support\",\n"
            + "        \"type\": \"SCENARIO_RUN\"\n"
            + "      },\n"
            + "      \"scenarioId\": {\n"
            + "        \"referenceId\": \"refund-over-limit\",\n"
            + "        \"appId\": \"my-test-app\",\n"
            + "        \"organizationId\": \"acme\",\n"
            + "        \"agentId\": \"support\",\n"
            + "        \"type\": \"SCENARIO\"\n"
            + "      },\n"
            + "      \"suiteId\": {\n"
            + "        \"referenceId\": \"billing\",\n"
            + "        \"appId\": \"my-test-app\",\n"
            + "        \"organizationId\": \"acme\",\n"
            + "        \"agentId\": \"support\",\n"
            + "        \"type\": \"SCENARIO_SUITE\"\n"
            + "      },\n"
            + "      \"userId\": {\n"
            + "        \"referenceId\": \"3f2b8c1e-5a4d-3e6f-9b7a-1c2d3e4f5a6b\",\n"
            + "        \"appId\": \"my-test-app\",\n"
            + "        \"organizationId\": \"acme\",\n"
            + "        \"agentId\": \"support\",\n"
            + "        \"type\": \"USER\"\n"
            + "      },\n"
            + "      \"status\": \"PASSED\",\n"
            + "      \"conversationIds\": [\n"
            + "        {\n"
            + "          \"referenceId\": \"conversation-123\",\n"
            + "          \"appId\": \"my-test-app\",\n"
            + "          \"organizationId\": \"acme\",\n"
            + "          \"agentId\": \"support\",\n"
            + "          \"type\": \"CONVERSATION\"\n"
            + "        }\n"
            + "      ],\n"
            + "      \"reason\": \"The agent explained the $200 limit and offered a handoff.\",\n"
            + "      \"data\": {},\n"
            + "      \"createdAt\": \"2026-10-09T10:30:00Z\",\n"
            + "      \"updatedAt\": \"2026-10-09T10:31:00Z\"\n"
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
    public void testGetResult() throws Exception {
        server.enqueue(new MockResponse()
            .setResponseCode(200)
            .setBody("{\"scenarioResultId\":{\"referenceId\":\"sre_123\",\"appId\":\"maven\",\"organizationId\":\"acme\",\"agentId\":\"support\",\"type\":\"SCENARIO_RESULT\"},\"runId\":{\"referenceId\":\"nightly-2026-10-09\",\"appId\":\"my-test-app\",\"organizationId\":\"acme\",\"agentId\":\"support\",\"type\":\"SCENARIO_RUN\"},\"scenarioId\":{\"referenceId\":\"refund-over-limit\",\"appId\":\"my-test-app\",\"organizationId\":\"acme\",\"agentId\":\"support\",\"type\":\"SCENARIO\"},\"suiteId\":{\"referenceId\":\"billing\",\"appId\":\"my-test-app\",\"organizationId\":\"acme\",\"agentId\":\"support\",\"type\":\"SCENARIO_SUITE\"},\"userId\":{\"referenceId\":\"3f2b8c1e-5a4d-3e6f-9b7a-1c2d3e4f5a6b\",\"appId\":\"my-test-app\",\"organizationId\":\"acme\",\"agentId\":\"support\",\"type\":\"USER\"},\"status\":\"PASSED\",\"conversationIds\":[{\"referenceId\":\"conversation-123\",\"appId\":\"my-test-app\",\"organizationId\":\"acme\",\"agentId\":\"support\",\"type\":\"CONVERSATION\"}],\"reason\":\"The agent explained the $200 limit and offered a handoff.\",\"data\":{},\"createdAt\":\"2026-10-09T10:30:00Z\",\"updatedAt\":\"2026-10-09T10:31:00Z\"}"));
        ScenarioResult response = client.scenarios().getResult("sre_123");
        RecordedRequest request = server.takeRequest();
        Assertions.assertNotNull(request);
        Assertions.assertEquals("GET", request.getMethod());
        
        // Validate response body
        Assertions.assertNotNull(response, "Response should not be null");
        String actualResponseJson = objectMapper.writeValueAsString(response);
        String expectedResponseBody = ""
            + "{\n"
            + "  \"scenarioResultId\": {\n"
            + "    \"referenceId\": \"sre_123\",\n"
            + "    \"appId\": \"maven\",\n"
            + "    \"organizationId\": \"acme\",\n"
            + "    \"agentId\": \"support\",\n"
            + "    \"type\": \"SCENARIO_RESULT\"\n"
            + "  },\n"
            + "  \"runId\": {\n"
            + "    \"referenceId\": \"nightly-2026-10-09\",\n"
            + "    \"appId\": \"my-test-app\",\n"
            + "    \"organizationId\": \"acme\",\n"
            + "    \"agentId\": \"support\",\n"
            + "    \"type\": \"SCENARIO_RUN\"\n"
            + "  },\n"
            + "  \"scenarioId\": {\n"
            + "    \"referenceId\": \"refund-over-limit\",\n"
            + "    \"appId\": \"my-test-app\",\n"
            + "    \"organizationId\": \"acme\",\n"
            + "    \"agentId\": \"support\",\n"
            + "    \"type\": \"SCENARIO\"\n"
            + "  },\n"
            + "  \"suiteId\": {\n"
            + "    \"referenceId\": \"billing\",\n"
            + "    \"appId\": \"my-test-app\",\n"
            + "    \"organizationId\": \"acme\",\n"
            + "    \"agentId\": \"support\",\n"
            + "    \"type\": \"SCENARIO_SUITE\"\n"
            + "  },\n"
            + "  \"userId\": {\n"
            + "    \"referenceId\": \"3f2b8c1e-5a4d-3e6f-9b7a-1c2d3e4f5a6b\",\n"
            + "    \"appId\": \"my-test-app\",\n"
            + "    \"organizationId\": \"acme\",\n"
            + "    \"agentId\": \"support\",\n"
            + "    \"type\": \"USER\"\n"
            + "  },\n"
            + "  \"status\": \"PASSED\",\n"
            + "  \"conversationIds\": [\n"
            + "    {\n"
            + "      \"referenceId\": \"conversation-123\",\n"
            + "      \"appId\": \"my-test-app\",\n"
            + "      \"organizationId\": \"acme\",\n"
            + "      \"agentId\": \"support\",\n"
            + "      \"type\": \"CONVERSATION\"\n"
            + "    }\n"
            + "  ],\n"
            + "  \"reason\": \"The agent explained the $200 limit and offered a handoff.\",\n"
            + "  \"data\": {},\n"
            + "  \"createdAt\": \"2026-10-09T10:30:00Z\",\n"
            + "  \"updatedAt\": \"2026-10-09T10:31:00Z\"\n"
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
    public void testPatchResult() throws Exception {
        server.enqueue(new MockResponse()
            .setResponseCode(200)
            .setBody("{\"scenarioResultId\":{\"referenceId\":\"sre_123\",\"appId\":\"maven\",\"organizationId\":\"acme\",\"agentId\":\"support\",\"type\":\"SCENARIO_RESULT\"},\"runId\":{\"referenceId\":\"nightly-2026-10-09\",\"appId\":\"my-test-app\",\"organizationId\":\"acme\",\"agentId\":\"support\",\"type\":\"SCENARIO_RUN\"},\"scenarioId\":{\"referenceId\":\"refund-over-limit\",\"appId\":\"my-test-app\",\"organizationId\":\"acme\",\"agentId\":\"support\",\"type\":\"SCENARIO\"},\"suiteId\":{\"referenceId\":\"billing\",\"appId\":\"my-test-app\",\"organizationId\":\"acme\",\"agentId\":\"support\",\"type\":\"SCENARIO_SUITE\"},\"userId\":{\"referenceId\":\"3f2b8c1e-5a4d-3e6f-9b7a-1c2d3e4f5a6b\",\"appId\":\"my-test-app\",\"organizationId\":\"acme\",\"agentId\":\"support\",\"type\":\"USER\"},\"status\":\"PASSED\",\"conversationIds\":[{\"referenceId\":\"conversation-123\",\"appId\":\"my-test-app\",\"organizationId\":\"acme\",\"agentId\":\"support\",\"type\":\"CONVERSATION\"}],\"reason\":\"The agent explained the $200 limit and offered a handoff.\",\"data\":{},\"createdAt\":\"2026-10-09T10:30:00Z\",\"updatedAt\":\"2026-10-09T10:31:00Z\"}"));
        ScenarioResult response = client.scenarios().patchResult(
            "sre_123",
            ScenarioResultPatchRequest
                .builder()
                .status(ScenarioResultStatus.PASSED)
                .conversationIds(
                    Optional.of(
                        Arrays.asList(
                            EntityIdBase
                                .builder()
                                .referenceId("conversation-123")
                                .build()
                        )
                    )
                )
                .reason("The agent explained the $200 limit and offered a handoff.")
                .build()
        );
        RecordedRequest request = server.takeRequest();
        Assertions.assertNotNull(request);
        Assertions.assertEquals("PATCH", request.getMethod());
        // Validate request body
        String actualRequestBody = request.getBody().readUtf8();
        String expectedRequestBody = ""
            + "{\n"
            + "  \"status\": \"PASSED\",\n"
            + "  \"conversationIds\": [\n"
            + "    {\n"
            + "      \"referenceId\": \"conversation-123\"\n"
            + "    }\n"
            + "  ],\n"
            + "  \"reason\": \"The agent explained the $200 limit and offered a handoff.\"\n"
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
            + "  \"scenarioResultId\": {\n"
            + "    \"referenceId\": \"sre_123\",\n"
            + "    \"appId\": \"maven\",\n"
            + "    \"organizationId\": \"acme\",\n"
            + "    \"agentId\": \"support\",\n"
            + "    \"type\": \"SCENARIO_RESULT\"\n"
            + "  },\n"
            + "  \"runId\": {\n"
            + "    \"referenceId\": \"nightly-2026-10-09\",\n"
            + "    \"appId\": \"my-test-app\",\n"
            + "    \"organizationId\": \"acme\",\n"
            + "    \"agentId\": \"support\",\n"
            + "    \"type\": \"SCENARIO_RUN\"\n"
            + "  },\n"
            + "  \"scenarioId\": {\n"
            + "    \"referenceId\": \"refund-over-limit\",\n"
            + "    \"appId\": \"my-test-app\",\n"
            + "    \"organizationId\": \"acme\",\n"
            + "    \"agentId\": \"support\",\n"
            + "    \"type\": \"SCENARIO\"\n"
            + "  },\n"
            + "  \"suiteId\": {\n"
            + "    \"referenceId\": \"billing\",\n"
            + "    \"appId\": \"my-test-app\",\n"
            + "    \"organizationId\": \"acme\",\n"
            + "    \"agentId\": \"support\",\n"
            + "    \"type\": \"SCENARIO_SUITE\"\n"
            + "  },\n"
            + "  \"userId\": {\n"
            + "    \"referenceId\": \"3f2b8c1e-5a4d-3e6f-9b7a-1c2d3e4f5a6b\",\n"
            + "    \"appId\": \"my-test-app\",\n"
            + "    \"organizationId\": \"acme\",\n"
            + "    \"agentId\": \"support\",\n"
            + "    \"type\": \"USER\"\n"
            + "  },\n"
            + "  \"status\": \"PASSED\",\n"
            + "  \"conversationIds\": [\n"
            + "    {\n"
            + "      \"referenceId\": \"conversation-123\",\n"
            + "      \"appId\": \"my-test-app\",\n"
            + "      \"organizationId\": \"acme\",\n"
            + "      \"agentId\": \"support\",\n"
            + "      \"type\": \"CONVERSATION\"\n"
            + "    }\n"
            + "  ],\n"
            + "  \"reason\": \"The agent explained the $200 limit and offered a handoff.\",\n"
            + "  \"data\": {},\n"
            + "  \"createdAt\": \"2026-10-09T10:30:00Z\",\n"
            + "  \"updatedAt\": \"2026-10-09T10:31:00Z\"\n"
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
}
