package com.mavenagi;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.mavenagi.MavenAGI;
import com.mavenagi.core.ObjectMappers;
import com.mavenagi.resources.agents.types.AgentSettingName;
import com.mavenagi.resources.agentvariants.requests.AgentVariantBaseGetRequest;
import com.mavenagi.resources.agentvariants.requests.AgentVariantCommitRequest;
import com.mavenagi.resources.agentvariants.requests.AgentVariantDeleteRequest;
import com.mavenagi.resources.agentvariants.requests.DiscardWorkingSetEditsRequest;
import com.mavenagi.resources.agentvariants.requests.GetEntityEditByIdRequest;
import com.mavenagi.resources.agentvariants.requests.GetSettingEditRequest;
import com.mavenagi.resources.agentvariants.requests.GetTrafficConfigRequest;
import com.mavenagi.resources.agentvariants.requests.ListTrafficConfigsRequest;
import com.mavenagi.resources.agentvariants.requests.PatchAgentVariantRequest;
import com.mavenagi.resources.agentvariants.requests.WorkingSetDiffRequest;
import com.mavenagi.resources.agentvariants.types.AgentSettingEdits;
import com.mavenagi.resources.agentvariants.types.AgentVariantCompareRequest;
import com.mavenagi.resources.agentvariants.types.AgentVariantCompareResponse;
import com.mavenagi.resources.agentvariants.types.AgentVariantFilter;
import com.mavenagi.resources.agentvariants.types.AgentVariantListRequest;
import com.mavenagi.resources.agentvariants.types.AgentVariantRequest;
import com.mavenagi.resources.agentvariants.types.AgentVariantResponse;
import com.mavenagi.resources.agentvariants.types.AgentVariantsSearchRequest;
import com.mavenagi.resources.agentvariants.types.AgentVariantsSearchResponse;
import com.mavenagi.resources.agentvariants.types.EntityEditResponse;
import com.mavenagi.resources.agentvariants.types.ListAgentVariantsResponse;
import com.mavenagi.resources.agentvariants.types.ListTrafficConfigsResponse;
import com.mavenagi.resources.agentvariants.types.TrafficConfigResponse;
import com.mavenagi.resources.agentvariants.types.TrafficRule;
import com.mavenagi.resources.agentvariants.types.UpdateTrafficConfigRequest;
import com.mavenagi.resources.agentvariants.types.WorkingSetDiffResponse;
import com.mavenagi.resources.agentvariants.types.WorkingSetEditsRequest;
import com.mavenagi.resources.agentvariants.types.WorkingSetEditsResponse;
import com.mavenagi.resources.commons.types.EntityId;
import com.mavenagi.resources.commons.types.EntityIdBase;
import com.mavenagi.resources.commons.types.EntityIdWithoutAgent;
import com.mavenagi.resources.commons.types.EntityType;
import java.util.Arrays;
import okhttp3.mockwebserver.MockResponse;
import okhttp3.mockwebserver.MockWebServer;
import okhttp3.mockwebserver.RecordedRequest;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

public class AgentVariantsWireTest {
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
            .setBody("{\"variantId\":{\"referenceId\":\"variant_123\",\"appId\":\"zendesk\",\"organizationId\":\"acme\",\"agentId\":\"support\",\"type\":\"AGENT_VARIANT\"},\"status\":\"ACTIVE\",\"title\":\"Agent Variant 123\",\"description\":\"This variant is used for support agents.\",\"workingSetRevision\":0,\"createdAt\":\"2024-01-01T12:00:00Z\",\"updatedAt\":\"2024-01-02T12:00:00Z\"}"));
        AgentVariantResponse response = client.agentVariants().createOrUpdate(
            AgentVariantRequest
                .builder()
                .variantId(
                    EntityIdBase
                        .builder()
                        .referenceId("variant_789")
                        .build()
                )
                .title("Support agent Working 2")
                .baseVariantId(
                    EntityIdWithoutAgent
                        .builder()
                        .referenceId("variant_456")
                        .appId("zendesk")
                        .type(EntityType.AGENT_VARIANT)
                        .build()
                )
                .description("")
                .build()
        );
        RecordedRequest request = server.takeRequest();
        Assertions.assertNotNull(request);
        Assertions.assertEquals("PUT", request.getMethod());
        // Validate request body
        String actualRequestBody = request.getBody().readUtf8();
        String expectedRequestBody = ""
            + "{\n"
            + "  \"baseVariantId\": {\n"
            + "    \"referenceId\": \"variant_456\",\n"
            + "    \"appId\": \"zendesk\",\n"
            + "    \"type\": \"AGENT_VARIANT\"\n"
            + "  },\n"
            + "  \"variantId\": {\n"
            + "    \"referenceId\": \"variant_789\"\n"
            + "  },\n"
            + "  \"title\": \"Support agent Working 2\",\n"
            + "  \"description\": \"\"\n"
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
            + "  \"variantId\": {\n"
            + "    \"referenceId\": \"variant_123\",\n"
            + "    \"appId\": \"zendesk\",\n"
            + "    \"organizationId\": \"acme\",\n"
            + "    \"agentId\": \"support\",\n"
            + "    \"type\": \"AGENT_VARIANT\"\n"
            + "  },\n"
            + "  \"status\": \"ACTIVE\",\n"
            + "  \"title\": \"Agent Variant 123\",\n"
            + "  \"description\": \"This variant is used for support agents.\",\n"
            + "  \"workingSetRevision\": 0,\n"
            + "  \"createdAt\": \"2024-01-01T12:00:00Z\",\n"
            + "  \"updatedAt\": \"2024-01-02T12:00:00Z\"\n"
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
    public void testList() throws Exception {
        server.enqueue(new MockResponse()
            .setResponseCode(200)
            .setBody("{\"number\":0,\"size\":2,\"totalElements\":2,\"totalPages\":1,\"data\":[{\"variantId\":{\"referenceId\":\"variant_123\",\"appId\":\"zendesk\",\"organizationId\":\"acme\",\"agentId\":\"support\",\"type\":\"AGENT_VARIANT\"},\"status\":\"ACTIVE\",\"title\":\"Support Agent Variant 123\",\"description\":\"This variant is used for testing.\",\"baseVariantId\":null,\"workingSetRevision\":0,\"createdAt\":\"2024-01-01T12:00:00Z\",\"updatedAt\":\"2024-01-02T12:00:00Z\"},{\"variantId\":{\"referenceId\":\"variant_456\",\"appId\":\"zendesk\",\"organizationId\":\"acme\",\"agentId\":\"support\",\"type\":\"AGENT_VARIANT\"},\"status\":\"INACTIVE\",\"title\":\"Sales Agent Variant 456\",\"description\":\"This variant is used for sales agents.\",\"baseVariantId\":null,\"workingSetRevision\":0,\"createdAt\":\"2024-02-01T12:00:00Z\",\"updatedAt\":\"2024-02-02T12:00:00Z\"}]}"));
        ListAgentVariantsResponse response = client.agentVariants().list(
            AgentVariantListRequest
                .builder()
                .page(0)
                .size(20)
                .sortDesc(true)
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
            + "  \"sortDesc\": true\n"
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
            + "  \"size\": 2,\n"
            + "  \"totalElements\": 2,\n"
            + "  \"totalPages\": 1,\n"
            + "  \"data\": [\n"
            + "    {\n"
            + "      \"variantId\": {\n"
            + "        \"referenceId\": \"variant_123\",\n"
            + "        \"appId\": \"zendesk\",\n"
            + "        \"organizationId\": \"acme\",\n"
            + "        \"agentId\": \"support\",\n"
            + "        \"type\": \"AGENT_VARIANT\"\n"
            + "      },\n"
            + "      \"status\": \"ACTIVE\",\n"
            + "      \"title\": \"Support Agent Variant 123\",\n"
            + "      \"description\": \"This variant is used for testing.\",\n"
            + "      \"baseVariantId\": null,\n"
            + "      \"workingSetRevision\": 0,\n"
            + "      \"createdAt\": \"2024-01-01T12:00:00Z\",\n"
            + "      \"updatedAt\": \"2024-01-02T12:00:00Z\"\n"
            + "    },\n"
            + "    {\n"
            + "      \"variantId\": {\n"
            + "        \"referenceId\": \"variant_456\",\n"
            + "        \"appId\": \"zendesk\",\n"
            + "        \"organizationId\": \"acme\",\n"
            + "        \"agentId\": \"support\",\n"
            + "        \"type\": \"AGENT_VARIANT\"\n"
            + "      },\n"
            + "      \"status\": \"INACTIVE\",\n"
            + "      \"title\": \"Sales Agent Variant 456\",\n"
            + "      \"description\": \"This variant is used for sales agents.\",\n"
            + "      \"baseVariantId\": null,\n"
            + "      \"workingSetRevision\": 0,\n"
            + "      \"createdAt\": \"2024-02-01T12:00:00Z\",\n"
            + "      \"updatedAt\": \"2024-02-02T12:00:00Z\"\n"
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
            .setBody("{\"number\":0,\"size\":20,\"totalElements\":2,\"totalPages\":1,\"data\":[{\"variantId\":{\"referenceId\":\"variant_123\",\"appId\":\"zendesk\",\"organizationId\":\"acme\",\"agentId\":\"support\",\"type\":\"AGENT_VARIANT\"},\"status\":\"ACTIVE\",\"title\":\"Support agent\",\"workingSetRevision\":0,\"createdAt\":\"2024-01-01T12:00:00Z\",\"updatedAt\":\"2024-01-02T12:00:00Z\",\"traffic\":{\"hasLiveTraffic\":true,\"allocation\":{\"type\":\"fraction\",\"fraction\":0.95}},\"stagedEditCount\":0},{\"variantId\":{\"referenceId\":\"variant_456\",\"appId\":\"zendesk\",\"organizationId\":\"acme\",\"agentId\":\"support\",\"type\":\"AGENT_VARIANT\"},\"status\":\"ACTIVE\",\"title\":\"Support agent, shorter greeting\",\"baseVariantId\":{\"referenceId\":\"variant_123\",\"appId\":\"zendesk\",\"organizationId\":\"acme\",\"agentId\":\"support\",\"type\":\"AGENT_VARIANT\"},\"workingSetRevision\":0,\"createdAt\":\"2024-01-03T12:00:00Z\",\"updatedAt\":\"2024-01-04T12:00:00Z\",\"traffic\":{\"hasLiveTraffic\":true,\"allocation\":{\"type\":\"fraction\",\"fraction\":0.05}},\"stagedEditCount\":0}]}"));
        AgentVariantsSearchResponse response = client.agentVariants().search(
            AgentVariantsSearchRequest
                .builder()
                .filter(
                    AgentVariantFilter
                        .builder()
                        .live(true)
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
            + "  \"filter\": {\n"
            + "    \"live\": true\n"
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
            + "  \"totalElements\": 2,\n"
            + "  \"totalPages\": 1,\n"
            + "  \"data\": [\n"
            + "    {\n"
            + "      \"variantId\": {\n"
            + "        \"referenceId\": \"variant_123\",\n"
            + "        \"appId\": \"zendesk\",\n"
            + "        \"organizationId\": \"acme\",\n"
            + "        \"agentId\": \"support\",\n"
            + "        \"type\": \"AGENT_VARIANT\"\n"
            + "      },\n"
            + "      \"status\": \"ACTIVE\",\n"
            + "      \"title\": \"Support agent\",\n"
            + "      \"workingSetRevision\": 0,\n"
            + "      \"createdAt\": \"2024-01-01T12:00:00Z\",\n"
            + "      \"updatedAt\": \"2024-01-02T12:00:00Z\",\n"
            + "      \"traffic\": {\n"
            + "        \"hasLiveTraffic\": true,\n"
            + "        \"allocation\": {\n"
            + "          \"type\": \"fraction\",\n"
            + "          \"fraction\": 0.95\n"
            + "        }\n"
            + "      },\n"
            + "      \"stagedEditCount\": 0\n"
            + "    },\n"
            + "    {\n"
            + "      \"variantId\": {\n"
            + "        \"referenceId\": \"variant_456\",\n"
            + "        \"appId\": \"zendesk\",\n"
            + "        \"organizationId\": \"acme\",\n"
            + "        \"agentId\": \"support\",\n"
            + "        \"type\": \"AGENT_VARIANT\"\n"
            + "      },\n"
            + "      \"status\": \"ACTIVE\",\n"
            + "      \"title\": \"Support agent, shorter greeting\",\n"
            + "      \"baseVariantId\": {\n"
            + "        \"referenceId\": \"variant_123\",\n"
            + "        \"appId\": \"zendesk\",\n"
            + "        \"organizationId\": \"acme\",\n"
            + "        \"agentId\": \"support\",\n"
            + "        \"type\": \"AGENT_VARIANT\"\n"
            + "      },\n"
            + "      \"workingSetRevision\": 0,\n"
            + "      \"createdAt\": \"2024-01-03T12:00:00Z\",\n"
            + "      \"updatedAt\": \"2024-01-04T12:00:00Z\",\n"
            + "      \"traffic\": {\n"
            + "        \"hasLiveTraffic\": true,\n"
            + "        \"allocation\": {\n"
            + "          \"type\": \"fraction\",\n"
            + "          \"fraction\": 0.05\n"
            + "        }\n"
            + "      },\n"
            + "      \"stagedEditCount\": 0\n"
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
    public void testGet() throws Exception {
        server.enqueue(new MockResponse()
            .setResponseCode(200)
            .setBody("{\"variantId\":{\"referenceId\":\"variant_123\",\"appId\":\"zendesk\",\"organizationId\":\"acme\",\"agentId\":\"support\",\"type\":\"AGENT_VARIANT\"},\"status\":\"ACTIVE\",\"title\":\"Agent Variant 123\",\"description\":\"This variant is used for support agents.\",\"workingSetRevision\":0,\"createdAt\":\"2024-01-01T12:00:00Z\",\"updatedAt\":\"2024-01-02T12:00:00Z\"}"));
        AgentVariantResponse response = client.agentVariants().get(
            "variantReferenceId_123",
            AgentVariantBaseGetRequest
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
            + "  \"variantId\": {\n"
            + "    \"referenceId\": \"variant_123\",\n"
            + "    \"appId\": \"zendesk\",\n"
            + "    \"organizationId\": \"acme\",\n"
            + "    \"agentId\": \"support\",\n"
            + "    \"type\": \"AGENT_VARIANT\"\n"
            + "  },\n"
            + "  \"status\": \"ACTIVE\",\n"
            + "  \"title\": \"Agent Variant 123\",\n"
            + "  \"description\": \"This variant is used for support agents.\",\n"
            + "  \"workingSetRevision\": 0,\n"
            + "  \"createdAt\": \"2024-01-01T12:00:00Z\",\n"
            + "  \"updatedAt\": \"2024-01-02T12:00:00Z\"\n"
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
            .setBody("{\"variantId\":{\"organizationId\":\"organizationId\",\"agentId\":\"agentId\",\"type\":\"AGENT\",\"appId\":\"appId\",\"referenceId\":\"x\"},\"status\":\"ACTIVE\",\"title\":\"title\",\"description\":\"description\",\"baseVariantId\":{\"organizationId\":\"organizationId\",\"agentId\":\"agentId\",\"type\":\"AGENT\",\"appId\":\"appId\",\"referenceId\":\"x\"},\"committedFromVariantId\":{\"organizationId\":\"organizationId\",\"agentId\":\"agentId\",\"type\":\"AGENT\",\"appId\":\"appId\",\"referenceId\":\"x\"},\"workingSetRevision\":1000000,\"createdAt\":\"2024-01-15T09:30:00Z\",\"createdBy\":{\"mavenUserId\":{\"level\":\"AGENT\",\"organizationId\":\"organizationId\",\"agentId\":\"agentId\",\"type\":\"AGENT\",\"appId\":\"appId\",\"referenceId\":\"x\"},\"name\":\"name\",\"actingAppId\":\"actingAppId\"},\"updatedAt\":\"2024-01-15T09:30:00Z\",\"updatedBy\":{\"mavenUserId\":{\"level\":\"AGENT\",\"organizationId\":\"organizationId\",\"agentId\":\"agentId\",\"type\":\"AGENT\",\"appId\":\"appId\",\"referenceId\":\"x\"},\"name\":\"name\",\"actingAppId\":\"actingAppId\"}}"));
        AgentVariantResponse response = client.agentVariants().patch(
            "variantReferenceId",
            PatchAgentVariantRequest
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
            + "  \"variantId\": {\n"
            + "    \"organizationId\": \"organizationId\",\n"
            + "    \"agentId\": \"agentId\",\n"
            + "    \"type\": \"AGENT\",\n"
            + "    \"appId\": \"appId\",\n"
            + "    \"referenceId\": \"x\"\n"
            + "  },\n"
            + "  \"status\": \"ACTIVE\",\n"
            + "  \"title\": \"title\",\n"
            + "  \"description\": \"description\",\n"
            + "  \"baseVariantId\": {\n"
            + "    \"organizationId\": \"organizationId\",\n"
            + "    \"agentId\": \"agentId\",\n"
            + "    \"type\": \"AGENT\",\n"
            + "    \"appId\": \"appId\",\n"
            + "    \"referenceId\": \"x\"\n"
            + "  },\n"
            + "  \"committedFromVariantId\": {\n"
            + "    \"organizationId\": \"organizationId\",\n"
            + "    \"agentId\": \"agentId\",\n"
            + "    \"type\": \"AGENT\",\n"
            + "    \"appId\": \"appId\",\n"
            + "    \"referenceId\": \"x\"\n"
            + "  },\n"
            + "  \"workingSetRevision\": 1000000,\n"
            + "  \"createdAt\": \"2024-01-15T09:30:00Z\",\n"
            + "  \"createdBy\": {\n"
            + "    \"mavenUserId\": {\n"
            + "      \"level\": \"AGENT\",\n"
            + "      \"organizationId\": \"organizationId\",\n"
            + "      \"agentId\": \"agentId\",\n"
            + "      \"type\": \"AGENT\",\n"
            + "      \"appId\": \"appId\",\n"
            + "      \"referenceId\": \"x\"\n"
            + "    },\n"
            + "    \"name\": \"name\",\n"
            + "    \"actingAppId\": \"actingAppId\"\n"
            + "  },\n"
            + "  \"updatedAt\": \"2024-01-15T09:30:00Z\",\n"
            + "  \"updatedBy\": {\n"
            + "    \"mavenUserId\": {\n"
            + "      \"level\": \"AGENT\",\n"
            + "      \"organizationId\": \"organizationId\",\n"
            + "      \"agentId\": \"agentId\",\n"
            + "      \"type\": \"AGENT\",\n"
            + "      \"appId\": \"appId\",\n"
            + "      \"referenceId\": \"x\"\n"
            + "    },\n"
            + "    \"name\": \"name\",\n"
            + "    \"actingAppId\": \"actingAppId\"\n"
            + "  }\n"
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
    public void testUpdateTrafficConfig() throws Exception {
        server.enqueue(new MockResponse()
            .setResponseCode(200)
            .setBody("{\"trafficConfigId\":{\"organizationId\":\"organizationId\",\"agentId\":\"agentId\",\"type\":\"AGENT\",\"appId\":\"appId\",\"referenceId\":\"x\"},\"revisionSequence\":1000000,\"rules\":[{\"variantId\":{\"organizationId\":\"organizationId\",\"agentId\":\"agentId\",\"type\":\"AGENT\",\"appId\":\"appId\",\"referenceId\":\"x\"},\"percentage\":1.1,\"condition\":\"condition\"},{\"variantId\":{\"organizationId\":\"organizationId\",\"agentId\":\"agentId\",\"type\":\"AGENT\",\"appId\":\"appId\",\"referenceId\":\"x\"},\"percentage\":1.1,\"condition\":\"condition\"}],\"createdAt\":\"2024-01-15T09:30:00Z\",\"createdBy\":{\"mavenUserId\":{\"level\":\"AGENT\",\"organizationId\":\"organizationId\",\"agentId\":\"agentId\",\"type\":\"AGENT\",\"appId\":\"appId\",\"referenceId\":\"x\"},\"name\":\"name\",\"actingAppId\":\"actingAppId\"}}"));
        TrafficConfigResponse response = client.agentVariants().updateTrafficConfig(
            UpdateTrafficConfigRequest
                .builder()
                .rules(
                    Arrays.asList(
                        TrafficRule
                            .builder()
                            .variantId(
                                EntityId
                                    .builder()
                                    .organizationId("organizationId")
                                    .agentId("agentId")
                                    .type(EntityType.AGENT)
                                    .appId("appId")
                                    .referenceId("x")
                                    .build()
                            )
                            .percentage(1.1)
                            .condition("condition")
                            .build(),
                        TrafficRule
                            .builder()
                            .variantId(
                                EntityId
                                    .builder()
                                    .organizationId("organizationId")
                                    .agentId("agentId")
                                    .type(EntityType.AGENT)
                                    .appId("appId")
                                    .referenceId("x")
                                    .build()
                            )
                            .percentage(1.1)
                            .condition("condition")
                            .build()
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
            + "  \"rules\": [\n"
            + "    {\n"
            + "      \"variantId\": {\n"
            + "        \"organizationId\": \"organizationId\",\n"
            + "        \"agentId\": \"agentId\",\n"
            + "        \"type\": \"AGENT\",\n"
            + "        \"appId\": \"appId\",\n"
            + "        \"referenceId\": \"x\"\n"
            + "      },\n"
            + "      \"percentage\": 1.1,\n"
            + "      \"condition\": \"condition\"\n"
            + "    },\n"
            + "    {\n"
            + "      \"variantId\": {\n"
            + "        \"organizationId\": \"organizationId\",\n"
            + "        \"agentId\": \"agentId\",\n"
            + "        \"type\": \"AGENT\",\n"
            + "        \"appId\": \"appId\",\n"
            + "        \"referenceId\": \"x\"\n"
            + "      },\n"
            + "      \"percentage\": 1.1,\n"
            + "      \"condition\": \"condition\"\n"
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
            + "  \"trafficConfigId\": {\n"
            + "    \"organizationId\": \"organizationId\",\n"
            + "    \"agentId\": \"agentId\",\n"
            + "    \"type\": \"AGENT\",\n"
            + "    \"appId\": \"appId\",\n"
            + "    \"referenceId\": \"x\"\n"
            + "  },\n"
            + "  \"revisionSequence\": 1000000,\n"
            + "  \"rules\": [\n"
            + "    {\n"
            + "      \"variantId\": {\n"
            + "        \"organizationId\": \"organizationId\",\n"
            + "        \"agentId\": \"agentId\",\n"
            + "        \"type\": \"AGENT\",\n"
            + "        \"appId\": \"appId\",\n"
            + "        \"referenceId\": \"x\"\n"
            + "      },\n"
            + "      \"percentage\": 1.1,\n"
            + "      \"condition\": \"condition\"\n"
            + "    },\n"
            + "    {\n"
            + "      \"variantId\": {\n"
            + "        \"organizationId\": \"organizationId\",\n"
            + "        \"agentId\": \"agentId\",\n"
            + "        \"type\": \"AGENT\",\n"
            + "        \"appId\": \"appId\",\n"
            + "        \"referenceId\": \"x\"\n"
            + "      },\n"
            + "      \"percentage\": 1.1,\n"
            + "      \"condition\": \"condition\"\n"
            + "    }\n"
            + "  ],\n"
            + "  \"createdAt\": \"2024-01-15T09:30:00Z\",\n"
            + "  \"createdBy\": {\n"
            + "    \"mavenUserId\": {\n"
            + "      \"level\": \"AGENT\",\n"
            + "      \"organizationId\": \"organizationId\",\n"
            + "      \"agentId\": \"agentId\",\n"
            + "      \"type\": \"AGENT\",\n"
            + "      \"appId\": \"appId\",\n"
            + "      \"referenceId\": \"x\"\n"
            + "    },\n"
            + "    \"name\": \"name\",\n"
            + "    \"actingAppId\": \"actingAppId\"\n"
            + "  }\n"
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
    public void testGetTrafficConfig() throws Exception {
        server.enqueue(new MockResponse()
            .setResponseCode(200)
            .setBody("{\"trafficConfigId\":{\"organizationId\":\"organizationId\",\"agentId\":\"agentId\",\"type\":\"AGENT\",\"appId\":\"appId\",\"referenceId\":\"x\"},\"revisionSequence\":1000000,\"rules\":[{\"variantId\":{\"organizationId\":\"organizationId\",\"agentId\":\"agentId\",\"type\":\"AGENT\",\"appId\":\"appId\",\"referenceId\":\"x\"},\"percentage\":1.1,\"condition\":\"condition\"},{\"variantId\":{\"organizationId\":\"organizationId\",\"agentId\":\"agentId\",\"type\":\"AGENT\",\"appId\":\"appId\",\"referenceId\":\"x\"},\"percentage\":1.1,\"condition\":\"condition\"}],\"createdAt\":\"2024-01-15T09:30:00Z\",\"createdBy\":{\"mavenUserId\":{\"level\":\"AGENT\",\"organizationId\":\"organizationId\",\"agentId\":\"agentId\",\"type\":\"AGENT\",\"appId\":\"appId\",\"referenceId\":\"x\"},\"name\":\"name\",\"actingAppId\":\"actingAppId\"}}"));
        TrafficConfigResponse response = client.agentVariants().getTrafficConfig(
            "trafficConfigReferenceId",
            GetTrafficConfigRequest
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
            + "  \"trafficConfigId\": {\n"
            + "    \"organizationId\": \"organizationId\",\n"
            + "    \"agentId\": \"agentId\",\n"
            + "    \"type\": \"AGENT\",\n"
            + "    \"appId\": \"appId\",\n"
            + "    \"referenceId\": \"x\"\n"
            + "  },\n"
            + "  \"revisionSequence\": 1000000,\n"
            + "  \"rules\": [\n"
            + "    {\n"
            + "      \"variantId\": {\n"
            + "        \"organizationId\": \"organizationId\",\n"
            + "        \"agentId\": \"agentId\",\n"
            + "        \"type\": \"AGENT\",\n"
            + "        \"appId\": \"appId\",\n"
            + "        \"referenceId\": \"x\"\n"
            + "      },\n"
            + "      \"percentage\": 1.1,\n"
            + "      \"condition\": \"condition\"\n"
            + "    },\n"
            + "    {\n"
            + "      \"variantId\": {\n"
            + "        \"organizationId\": \"organizationId\",\n"
            + "        \"agentId\": \"agentId\",\n"
            + "        \"type\": \"AGENT\",\n"
            + "        \"appId\": \"appId\",\n"
            + "        \"referenceId\": \"x\"\n"
            + "      },\n"
            + "      \"percentage\": 1.1,\n"
            + "      \"condition\": \"condition\"\n"
            + "    }\n"
            + "  ],\n"
            + "  \"createdAt\": \"2024-01-15T09:30:00Z\",\n"
            + "  \"createdBy\": {\n"
            + "    \"mavenUserId\": {\n"
            + "      \"level\": \"AGENT\",\n"
            + "      \"organizationId\": \"organizationId\",\n"
            + "      \"agentId\": \"agentId\",\n"
            + "      \"type\": \"AGENT\",\n"
            + "      \"appId\": \"appId\",\n"
            + "      \"referenceId\": \"x\"\n"
            + "    },\n"
            + "    \"name\": \"name\",\n"
            + "    \"actingAppId\": \"actingAppId\"\n"
            + "  }\n"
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
    public void testGetActiveTrafficConfig() throws Exception {
        server.enqueue(new MockResponse()
            .setResponseCode(200)
            .setBody("{\"trafficConfigId\":{\"organizationId\":\"organizationId\",\"agentId\":\"agentId\",\"type\":\"AGENT\",\"appId\":\"appId\",\"referenceId\":\"x\"},\"revisionSequence\":1000000,\"rules\":[{\"variantId\":{\"organizationId\":\"organizationId\",\"agentId\":\"agentId\",\"type\":\"AGENT\",\"appId\":\"appId\",\"referenceId\":\"x\"},\"percentage\":1.1,\"condition\":\"condition\"},{\"variantId\":{\"organizationId\":\"organizationId\",\"agentId\":\"agentId\",\"type\":\"AGENT\",\"appId\":\"appId\",\"referenceId\":\"x\"},\"percentage\":1.1,\"condition\":\"condition\"}],\"createdAt\":\"2024-01-15T09:30:00Z\",\"createdBy\":{\"mavenUserId\":{\"level\":\"AGENT\",\"organizationId\":\"organizationId\",\"agentId\":\"agentId\",\"type\":\"AGENT\",\"appId\":\"appId\",\"referenceId\":\"x\"},\"name\":\"name\",\"actingAppId\":\"actingAppId\"}}"));
        TrafficConfigResponse response = client.agentVariants().getActiveTrafficConfig();
        RecordedRequest request = server.takeRequest();
        Assertions.assertNotNull(request);
        Assertions.assertEquals("GET", request.getMethod());
        
        // Validate response body
        Assertions.assertNotNull(response, "Response should not be null");
        String actualResponseJson = objectMapper.writeValueAsString(response);
        String expectedResponseBody = ""
            + "{\n"
            + "  \"trafficConfigId\": {\n"
            + "    \"organizationId\": \"organizationId\",\n"
            + "    \"agentId\": \"agentId\",\n"
            + "    \"type\": \"AGENT\",\n"
            + "    \"appId\": \"appId\",\n"
            + "    \"referenceId\": \"x\"\n"
            + "  },\n"
            + "  \"revisionSequence\": 1000000,\n"
            + "  \"rules\": [\n"
            + "    {\n"
            + "      \"variantId\": {\n"
            + "        \"organizationId\": \"organizationId\",\n"
            + "        \"agentId\": \"agentId\",\n"
            + "        \"type\": \"AGENT\",\n"
            + "        \"appId\": \"appId\",\n"
            + "        \"referenceId\": \"x\"\n"
            + "      },\n"
            + "      \"percentage\": 1.1,\n"
            + "      \"condition\": \"condition\"\n"
            + "    },\n"
            + "    {\n"
            + "      \"variantId\": {\n"
            + "        \"organizationId\": \"organizationId\",\n"
            + "        \"agentId\": \"agentId\",\n"
            + "        \"type\": \"AGENT\",\n"
            + "        \"appId\": \"appId\",\n"
            + "        \"referenceId\": \"x\"\n"
            + "      },\n"
            + "      \"percentage\": 1.1,\n"
            + "      \"condition\": \"condition\"\n"
            + "    }\n"
            + "  ],\n"
            + "  \"createdAt\": \"2024-01-15T09:30:00Z\",\n"
            + "  \"createdBy\": {\n"
            + "    \"mavenUserId\": {\n"
            + "      \"level\": \"AGENT\",\n"
            + "      \"organizationId\": \"organizationId\",\n"
            + "      \"agentId\": \"agentId\",\n"
            + "      \"type\": \"AGENT\",\n"
            + "      \"appId\": \"appId\",\n"
            + "      \"referenceId\": \"x\"\n"
            + "    },\n"
            + "    \"name\": \"name\",\n"
            + "    \"actingAppId\": \"actingAppId\"\n"
            + "  }\n"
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
    public void testListTrafficConfigs() throws Exception {
        server.enqueue(new MockResponse()
            .setResponseCode(200)
            .setBody("{\"data\":[{\"trafficConfigId\":{\"organizationId\":\"organizationId\",\"agentId\":\"agentId\",\"type\":\"AGENT\",\"appId\":\"appId\",\"referenceId\":\"x\"},\"revisionSequence\":1000000,\"rules\":[{\"variantId\":{\"organizationId\":\"organizationId\",\"agentId\":\"agentId\",\"type\":\"AGENT\",\"appId\":\"appId\",\"referenceId\":\"x\"},\"percentage\":1.1,\"condition\":\"condition\"},{\"variantId\":{\"organizationId\":\"organizationId\",\"agentId\":\"agentId\",\"type\":\"AGENT\",\"appId\":\"appId\",\"referenceId\":\"x\"},\"percentage\":1.1,\"condition\":\"condition\"}],\"createdAt\":\"2024-01-15T09:30:00Z\",\"createdBy\":{\"mavenUserId\":{\"level\":\"AGENT\",\"organizationId\":\"organizationId\",\"agentId\":\"agentId\",\"type\":\"AGENT\",\"appId\":\"appId\",\"referenceId\":\"x\"},\"name\":\"name\",\"actingAppId\":\"actingAppId\"}},{\"trafficConfigId\":{\"organizationId\":\"organizationId\",\"agentId\":\"agentId\",\"type\":\"AGENT\",\"appId\":\"appId\",\"referenceId\":\"x\"},\"revisionSequence\":1000000,\"rules\":[{\"variantId\":{\"organizationId\":\"organizationId\",\"agentId\":\"agentId\",\"type\":\"AGENT\",\"appId\":\"appId\",\"referenceId\":\"x\"},\"percentage\":1.1,\"condition\":\"condition\"},{\"variantId\":{\"organizationId\":\"organizationId\",\"agentId\":\"agentId\",\"type\":\"AGENT\",\"appId\":\"appId\",\"referenceId\":\"x\"},\"percentage\":1.1,\"condition\":\"condition\"}],\"createdAt\":\"2024-01-15T09:30:00Z\",\"createdBy\":{\"mavenUserId\":{\"level\":\"AGENT\",\"organizationId\":\"organizationId\",\"agentId\":\"agentId\",\"type\":\"AGENT\",\"appId\":\"appId\",\"referenceId\":\"x\"},\"name\":\"name\",\"actingAppId\":\"actingAppId\"}}],\"number\":1,\"size\":1,\"totalElements\":1000000,\"totalPages\":1}"));
        ListTrafficConfigsResponse response = client.agentVariants().listTrafficConfigs(
            ListTrafficConfigsRequest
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
            + "  \"data\": [\n"
            + "    {\n"
            + "      \"trafficConfigId\": {\n"
            + "        \"organizationId\": \"organizationId\",\n"
            + "        \"agentId\": \"agentId\",\n"
            + "        \"type\": \"AGENT\",\n"
            + "        \"appId\": \"appId\",\n"
            + "        \"referenceId\": \"x\"\n"
            + "      },\n"
            + "      \"revisionSequence\": 1000000,\n"
            + "      \"rules\": [\n"
            + "        {\n"
            + "          \"variantId\": {\n"
            + "            \"organizationId\": \"organizationId\",\n"
            + "            \"agentId\": \"agentId\",\n"
            + "            \"type\": \"AGENT\",\n"
            + "            \"appId\": \"appId\",\n"
            + "            \"referenceId\": \"x\"\n"
            + "          },\n"
            + "          \"percentage\": 1.1,\n"
            + "          \"condition\": \"condition\"\n"
            + "        },\n"
            + "        {\n"
            + "          \"variantId\": {\n"
            + "            \"organizationId\": \"organizationId\",\n"
            + "            \"agentId\": \"agentId\",\n"
            + "            \"type\": \"AGENT\",\n"
            + "            \"appId\": \"appId\",\n"
            + "            \"referenceId\": \"x\"\n"
            + "          },\n"
            + "          \"percentage\": 1.1,\n"
            + "          \"condition\": \"condition\"\n"
            + "        }\n"
            + "      ],\n"
            + "      \"createdAt\": \"2024-01-15T09:30:00Z\",\n"
            + "      \"createdBy\": {\n"
            + "        \"mavenUserId\": {\n"
            + "          \"level\": \"AGENT\",\n"
            + "          \"organizationId\": \"organizationId\",\n"
            + "          \"agentId\": \"agentId\",\n"
            + "          \"type\": \"AGENT\",\n"
            + "          \"appId\": \"appId\",\n"
            + "          \"referenceId\": \"x\"\n"
            + "        },\n"
            + "        \"name\": \"name\",\n"
            + "        \"actingAppId\": \"actingAppId\"\n"
            + "      }\n"
            + "    },\n"
            + "    {\n"
            + "      \"trafficConfigId\": {\n"
            + "        \"organizationId\": \"organizationId\",\n"
            + "        \"agentId\": \"agentId\",\n"
            + "        \"type\": \"AGENT\",\n"
            + "        \"appId\": \"appId\",\n"
            + "        \"referenceId\": \"x\"\n"
            + "      },\n"
            + "      \"revisionSequence\": 1000000,\n"
            + "      \"rules\": [\n"
            + "        {\n"
            + "          \"variantId\": {\n"
            + "            \"organizationId\": \"organizationId\",\n"
            + "            \"agentId\": \"agentId\",\n"
            + "            \"type\": \"AGENT\",\n"
            + "            \"appId\": \"appId\",\n"
            + "            \"referenceId\": \"x\"\n"
            + "          },\n"
            + "          \"percentage\": 1.1,\n"
            + "          \"condition\": \"condition\"\n"
            + "        },\n"
            + "        {\n"
            + "          \"variantId\": {\n"
            + "            \"organizationId\": \"organizationId\",\n"
            + "            \"agentId\": \"agentId\",\n"
            + "            \"type\": \"AGENT\",\n"
            + "            \"appId\": \"appId\",\n"
            + "            \"referenceId\": \"x\"\n"
            + "          },\n"
            + "          \"percentage\": 1.1,\n"
            + "          \"condition\": \"condition\"\n"
            + "        }\n"
            + "      ],\n"
            + "      \"createdAt\": \"2024-01-15T09:30:00Z\",\n"
            + "      \"createdBy\": {\n"
            + "        \"mavenUserId\": {\n"
            + "          \"level\": \"AGENT\",\n"
            + "          \"organizationId\": \"organizationId\",\n"
            + "          \"agentId\": \"agentId\",\n"
            + "          \"type\": \"AGENT\",\n"
            + "          \"appId\": \"appId\",\n"
            + "          \"referenceId\": \"x\"\n"
            + "        },\n"
            + "        \"name\": \"name\",\n"
            + "        \"actingAppId\": \"actingAppId\"\n"
            + "      }\n"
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
    public void testListEdits() throws Exception {
        server.enqueue(new MockResponse()
            .setResponseCode(200)
            .setBody("{\"variantId\":{\"organizationId\":\"organizationId\",\"agentId\":\"agentId\",\"type\":\"AGENT\",\"appId\":\"appId\",\"referenceId\":\"x\"},\"workingSetRevision\":1000000,\"data\":[{\"editType\":\"intelligentField\",\"edit\":{\"entityId\":{\"type\":\"AGENT\",\"appId\":\"appId\",\"referenceId\":\"x\"},\"debugInfo\":{\"version\":1000000,\"parentVersion\":1000000},\"payload\":{\"name\":\"name\",\"description\":\"description\",\"status\":\"ACTIVE\",\"validationType\":\"STRING\",\"definition\":\"definition\",\"enumOptions\":[{\"value\":\"value\",\"label\":\"label\",\"description\":\"description\"},{\"value\":\"value\",\"label\":\"label\",\"description\":\"description\"}]},\"updatedAt\":\"2024-01-15T09:30:00Z\",\"updatedBy\":{\"mavenUserId\":{\"level\":\"AGENT\",\"organizationId\":\"organizationId\",\"agentId\":\"agentId\",\"type\":\"AGENT\",\"appId\":\"appId\",\"referenceId\":\"x\"},\"name\":\"name\",\"actingAppId\":\"actingAppId\"}}},{\"editType\":\"intelligentField\",\"edit\":{\"entityId\":{\"type\":\"AGENT\",\"appId\":\"appId\",\"referenceId\":\"x\"},\"debugInfo\":{\"version\":1000000,\"parentVersion\":1000000},\"payload\":{\"name\":\"name\",\"description\":\"description\",\"status\":\"ACTIVE\",\"validationType\":\"STRING\",\"definition\":\"definition\",\"enumOptions\":[{\"value\":\"value\",\"label\":\"label\",\"description\":\"description\"},{\"value\":\"value\",\"label\":\"label\",\"description\":\"description\"}]},\"updatedAt\":\"2024-01-15T09:30:00Z\",\"updatedBy\":{\"mavenUserId\":{\"level\":\"AGENT\",\"organizationId\":\"organizationId\",\"agentId\":\"agentId\",\"type\":\"AGENT\",\"appId\":\"appId\",\"referenceId\":\"x\"},\"name\":\"name\",\"actingAppId\":\"actingAppId\"}}}],\"agentSettingEdits\":{\"staged\":{\"systemFallbackMessage\":\"systemFallbackMessage\",\"contentSafetyViolationResponsePromptText\":\"contentSafetyViolationResponsePromptText\"},\"cleared\":[\"SYSTEM_FALLBACK_MESSAGE\"],\"debugInfo\":{\"SYSTEM_FALLBACK_MESSAGE\":{\"version\":1000000,\"parentVersion\":1000000}},\"updatedAt\":{\"SYSTEM_FALLBACK_MESSAGE\":\"2024-01-15T09:30:00Z\"},\"updatedBy\":{\"SYSTEM_FALLBACK_MESSAGE\":{\"mavenUserId\":{\"level\":\"AGENT\",\"organizationId\":\"organizationId\",\"agentId\":\"agentId\",\"type\":\"AGENT\",\"appId\":\"appId\",\"referenceId\":\"x\"},\"name\":\"name\",\"actingAppId\":\"actingAppId\"}}},\"number\":1,\"size\":1,\"totalElements\":1000000,\"totalPages\":1}"));
        WorkingSetEditsResponse response = client.agentVariants().listEdits(
            "variantReferenceId",
            WorkingSetEditsRequest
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
            + "  \"variantId\": {\n"
            + "    \"organizationId\": \"organizationId\",\n"
            + "    \"agentId\": \"agentId\",\n"
            + "    \"type\": \"AGENT\",\n"
            + "    \"appId\": \"appId\",\n"
            + "    \"referenceId\": \"x\"\n"
            + "  },\n"
            + "  \"workingSetRevision\": 1000000,\n"
            + "  \"data\": [\n"
            + "    {\n"
            + "      \"editType\": \"intelligentField\",\n"
            + "      \"edit\": {\n"
            + "        \"entityId\": {\n"
            + "          \"type\": \"AGENT\",\n"
            + "          \"appId\": \"appId\",\n"
            + "          \"referenceId\": \"x\"\n"
            + "        },\n"
            + "        \"debugInfo\": {\n"
            + "          \"version\": 1000000,\n"
            + "          \"parentVersion\": 1000000\n"
            + "        },\n"
            + "        \"payload\": {\n"
            + "          \"name\": \"name\",\n"
            + "          \"description\": \"description\",\n"
            + "          \"status\": \"ACTIVE\",\n"
            + "          \"validationType\": \"STRING\",\n"
            + "          \"definition\": \"definition\",\n"
            + "          \"enumOptions\": [\n"
            + "            {\n"
            + "              \"value\": \"value\",\n"
            + "              \"label\": \"label\",\n"
            + "              \"description\": \"description\"\n"
            + "            },\n"
            + "            {\n"
            + "              \"value\": \"value\",\n"
            + "              \"label\": \"label\",\n"
            + "              \"description\": \"description\"\n"
            + "            }\n"
            + "          ]\n"
            + "        },\n"
            + "        \"updatedAt\": \"2024-01-15T09:30:00Z\",\n"
            + "        \"updatedBy\": {\n"
            + "          \"mavenUserId\": {\n"
            + "            \"level\": \"AGENT\",\n"
            + "            \"organizationId\": \"organizationId\",\n"
            + "            \"agentId\": \"agentId\",\n"
            + "            \"type\": \"AGENT\",\n"
            + "            \"appId\": \"appId\",\n"
            + "            \"referenceId\": \"x\"\n"
            + "          },\n"
            + "          \"name\": \"name\",\n"
            + "          \"actingAppId\": \"actingAppId\"\n"
            + "        }\n"
            + "      }\n"
            + "    },\n"
            + "    {\n"
            + "      \"editType\": \"intelligentField\",\n"
            + "      \"edit\": {\n"
            + "        \"entityId\": {\n"
            + "          \"type\": \"AGENT\",\n"
            + "          \"appId\": \"appId\",\n"
            + "          \"referenceId\": \"x\"\n"
            + "        },\n"
            + "        \"debugInfo\": {\n"
            + "          \"version\": 1000000,\n"
            + "          \"parentVersion\": 1000000\n"
            + "        },\n"
            + "        \"payload\": {\n"
            + "          \"name\": \"name\",\n"
            + "          \"description\": \"description\",\n"
            + "          \"status\": \"ACTIVE\",\n"
            + "          \"validationType\": \"STRING\",\n"
            + "          \"definition\": \"definition\",\n"
            + "          \"enumOptions\": [\n"
            + "            {\n"
            + "              \"value\": \"value\",\n"
            + "              \"label\": \"label\",\n"
            + "              \"description\": \"description\"\n"
            + "            },\n"
            + "            {\n"
            + "              \"value\": \"value\",\n"
            + "              \"label\": \"label\",\n"
            + "              \"description\": \"description\"\n"
            + "            }\n"
            + "          ]\n"
            + "        },\n"
            + "        \"updatedAt\": \"2024-01-15T09:30:00Z\",\n"
            + "        \"updatedBy\": {\n"
            + "          \"mavenUserId\": {\n"
            + "            \"level\": \"AGENT\",\n"
            + "            \"organizationId\": \"organizationId\",\n"
            + "            \"agentId\": \"agentId\",\n"
            + "            \"type\": \"AGENT\",\n"
            + "            \"appId\": \"appId\",\n"
            + "            \"referenceId\": \"x\"\n"
            + "          },\n"
            + "          \"name\": \"name\",\n"
            + "          \"actingAppId\": \"actingAppId\"\n"
            + "        }\n"
            + "      }\n"
            + "    }\n"
            + "  ],\n"
            + "  \"agentSettingEdits\": {\n"
            + "    \"staged\": {\n"
            + "      \"systemFallbackMessage\": \"systemFallbackMessage\",\n"
            + "      \"contentSafetyViolationResponsePromptText\": \"contentSafetyViolationResponsePromptText\"\n"
            + "    },\n"
            + "    \"cleared\": [\n"
            + "      \"SYSTEM_FALLBACK_MESSAGE\"\n"
            + "    ],\n"
            + "    \"debugInfo\": {\n"
            + "      \"SYSTEM_FALLBACK_MESSAGE\": {\n"
            + "        \"version\": 1000000,\n"
            + "        \"parentVersion\": 1000000\n"
            + "      }\n"
            + "    },\n"
            + "    \"updatedAt\": {\n"
            + "      \"SYSTEM_FALLBACK_MESSAGE\": \"2024-01-15T09:30:00Z\"\n"
            + "    },\n"
            + "    \"updatedBy\": {\n"
            + "      \"SYSTEM_FALLBACK_MESSAGE\": {\n"
            + "        \"mavenUserId\": {\n"
            + "          \"level\": \"AGENT\",\n"
            + "          \"organizationId\": \"organizationId\",\n"
            + "          \"agentId\": \"agentId\",\n"
            + "          \"type\": \"AGENT\",\n"
            + "          \"appId\": \"appId\",\n"
            + "          \"referenceId\": \"x\"\n"
            + "        },\n"
            + "        \"name\": \"name\",\n"
            + "        \"actingAppId\": \"actingAppId\"\n"
            + "      }\n"
            + "    }\n"
            + "  },\n"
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
    public void testGetEntityEdit() throws Exception {
        server.enqueue(new MockResponse()
            .setResponseCode(200)
            .setBody("{\"entityId\":{\"type\":\"AGENT\",\"appId\":\"appId\",\"referenceId\":\"x\"},\"edit\":{\"editType\":\"intelligentField\",\"edit\":{\"entityId\":{\"type\":\"AGENT\",\"appId\":\"appId\",\"referenceId\":\"x\"},\"debugInfo\":{\"version\":1000000,\"parentVersion\":1000000},\"payload\":{\"name\":\"name\",\"description\":\"description\",\"status\":\"ACTIVE\",\"validationType\":\"STRING\",\"definition\":\"definition\",\"enumOptions\":[{\"value\":\"value\",\"label\":\"label\",\"description\":\"description\"},{\"value\":\"value\",\"label\":\"label\",\"description\":\"description\"}]},\"updatedAt\":\"2024-01-15T09:30:00Z\",\"updatedBy\":{\"mavenUserId\":{\"level\":\"AGENT\",\"organizationId\":\"organizationId\",\"agentId\":\"agentId\",\"type\":\"AGENT\",\"appId\":\"appId\",\"referenceId\":\"x\"},\"name\":\"name\",\"actingAppId\":\"actingAppId\"}}}}"));
        EntityEditResponse response = client.agentVariants().getEntityEdit(
            "variantReferenceId",
            GetEntityEditByIdRequest
                .builder()
                .entityId(
                    EntityIdWithoutAgent
                        .builder()
                        .type(EntityType.AGENT)
                        .appId("appId")
                        .referenceId("x")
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
            + "  \"entityId\": {\n"
            + "    \"type\": \"AGENT\",\n"
            + "    \"appId\": \"appId\",\n"
            + "    \"referenceId\": \"x\"\n"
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
            + "  \"entityId\": {\n"
            + "    \"type\": \"AGENT\",\n"
            + "    \"appId\": \"appId\",\n"
            + "    \"referenceId\": \"x\"\n"
            + "  },\n"
            + "  \"edit\": {\n"
            + "    \"editType\": \"intelligentField\",\n"
            + "    \"edit\": {\n"
            + "      \"entityId\": {\n"
            + "        \"type\": \"AGENT\",\n"
            + "        \"appId\": \"appId\",\n"
            + "        \"referenceId\": \"x\"\n"
            + "      },\n"
            + "      \"debugInfo\": {\n"
            + "        \"version\": 1000000,\n"
            + "        \"parentVersion\": 1000000\n"
            + "      },\n"
            + "      \"payload\": {\n"
            + "        \"name\": \"name\",\n"
            + "        \"description\": \"description\",\n"
            + "        \"status\": \"ACTIVE\",\n"
            + "        \"validationType\": \"STRING\",\n"
            + "        \"definition\": \"definition\",\n"
            + "        \"enumOptions\": [\n"
            + "          {\n"
            + "            \"value\": \"value\",\n"
            + "            \"label\": \"label\",\n"
            + "            \"description\": \"description\"\n"
            + "          },\n"
            + "          {\n"
            + "            \"value\": \"value\",\n"
            + "            \"label\": \"label\",\n"
            + "            \"description\": \"description\"\n"
            + "          }\n"
            + "        ]\n"
            + "      },\n"
            + "      \"updatedAt\": \"2024-01-15T09:30:00Z\",\n"
            + "      \"updatedBy\": {\n"
            + "        \"mavenUserId\": {\n"
            + "          \"level\": \"AGENT\",\n"
            + "          \"organizationId\": \"organizationId\",\n"
            + "          \"agentId\": \"agentId\",\n"
            + "          \"type\": \"AGENT\",\n"
            + "          \"appId\": \"appId\",\n"
            + "          \"referenceId\": \"x\"\n"
            + "        },\n"
            + "        \"name\": \"name\",\n"
            + "        \"actingAppId\": \"actingAppId\"\n"
            + "      }\n"
            + "    }\n"
            + "  }\n"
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
    public void testGetSettingEdit() throws Exception {
        server.enqueue(new MockResponse()
            .setResponseCode(200)
            .setBody("{\"staged\":{\"systemFallbackMessage\":\"systemFallbackMessage\",\"contentSafetyViolationResponsePromptText\":\"contentSafetyViolationResponsePromptText\"},\"cleared\":[\"SYSTEM_FALLBACK_MESSAGE\"],\"debugInfo\":{\"SYSTEM_FALLBACK_MESSAGE\":{\"version\":1000000,\"parentVersion\":1000000}},\"updatedAt\":{\"SYSTEM_FALLBACK_MESSAGE\":\"2024-01-15T09:30:00Z\"},\"updatedBy\":{\"SYSTEM_FALLBACK_MESSAGE\":{\"mavenUserId\":{\"level\":\"AGENT\",\"organizationId\":\"organizationId\",\"agentId\":\"agentId\",\"type\":\"AGENT\",\"appId\":\"appId\",\"referenceId\":\"x\"},\"name\":\"name\",\"actingAppId\":\"actingAppId\"}}}"));
        AgentSettingEdits response = client.agentVariants().getSettingEdit(
            "variantReferenceId",
            GetSettingEditRequest
                .builder()
                .setting(AgentSettingName.SYSTEM_FALLBACK_MESSAGE)
                .build()
        );
        RecordedRequest request = server.takeRequest();
        Assertions.assertNotNull(request);
        Assertions.assertEquals("POST", request.getMethod());
        // Validate request body
        String actualRequestBody = request.getBody().readUtf8();
        String expectedRequestBody = ""
            + "{\n"
            + "  \"setting\": \"SYSTEM_FALLBACK_MESSAGE\"\n"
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
            + "  \"staged\": {\n"
            + "    \"systemFallbackMessage\": \"systemFallbackMessage\",\n"
            + "    \"contentSafetyViolationResponsePromptText\": \"contentSafetyViolationResponsePromptText\"\n"
            + "  },\n"
            + "  \"cleared\": [\n"
            + "    \"SYSTEM_FALLBACK_MESSAGE\"\n"
            + "  ],\n"
            + "  \"debugInfo\": {\n"
            + "    \"SYSTEM_FALLBACK_MESSAGE\": {\n"
            + "      \"version\": 1000000,\n"
            + "      \"parentVersion\": 1000000\n"
            + "    }\n"
            + "  },\n"
            + "  \"updatedAt\": {\n"
            + "    \"SYSTEM_FALLBACK_MESSAGE\": \"2024-01-15T09:30:00Z\"\n"
            + "  },\n"
            + "  \"updatedBy\": {\n"
            + "    \"SYSTEM_FALLBACK_MESSAGE\": {\n"
            + "      \"mavenUserId\": {\n"
            + "        \"level\": \"AGENT\",\n"
            + "        \"organizationId\": \"organizationId\",\n"
            + "        \"agentId\": \"agentId\",\n"
            + "        \"type\": \"AGENT\",\n"
            + "        \"appId\": \"appId\",\n"
            + "        \"referenceId\": \"x\"\n"
            + "      },\n"
            + "      \"name\": \"name\",\n"
            + "      \"actingAppId\": \"actingAppId\"\n"
            + "    }\n"
            + "  }\n"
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
    public void testDiffWorkingSet() throws Exception {
        server.enqueue(new MockResponse()
            .setResponseCode(200)
            .setBody("{\"variantId\":{\"organizationId\":\"organizationId\",\"agentId\":\"agentId\",\"type\":\"AGENT\",\"appId\":\"appId\",\"referenceId\":\"x\"},\"workingSetRevision\":1000000,\"differences\":{\"intelligentFields\":[{\"type\":\"added\",\"after\":{\"fieldId\":{\"organizationId\":\"organizationId\",\"agentId\":\"agentId\",\"type\":\"AGENT\",\"appId\":\"appId\",\"referenceId\":\"x\"},\"entityType\":\"AGENT\",\"variantId\":{\"type\":\"AGENT\",\"appId\":\"appId\",\"referenceId\":\"x\"},\"validationType\":\"STRING\",\"definition\":\"definition\",\"enumOptions\":[{\"value\":\"value\",\"label\":\"label\",\"description\":\"description\"},{\"value\":\"value\",\"label\":\"label\",\"description\":\"description\"}],\"name\":\"name\",\"description\":\"description\",\"createdAt\":\"2024-01-15T09:30:00Z\",\"updatedAt\":\"2024-01-15T09:30:00Z\",\"status\":\"ACTIVE\",\"createdBy\":{\"mavenUserId\":{\"level\":\"AGENT\",\"organizationId\":\"organizationId\",\"agentId\":\"agentId\",\"type\":\"AGENT\",\"appId\":\"appId\",\"referenceId\":\"x\"},\"name\":\"name\",\"actingAppId\":\"actingAppId\"},\"updatedBy\":{\"mavenUserId\":{\"level\":\"AGENT\",\"organizationId\":\"organizationId\",\"agentId\":\"agentId\",\"type\":\"AGENT\",\"appId\":\"appId\",\"referenceId\":\"x\"},\"name\":\"name\",\"actingAppId\":\"actingAppId\"}}},{\"type\":\"added\",\"after\":{\"fieldId\":{\"organizationId\":\"organizationId\",\"agentId\":\"agentId\",\"type\":\"AGENT\",\"appId\":\"appId\",\"referenceId\":\"x\"},\"entityType\":\"AGENT\",\"variantId\":{\"type\":\"AGENT\",\"appId\":\"appId\",\"referenceId\":\"x\"},\"validationType\":\"STRING\",\"definition\":\"definition\",\"enumOptions\":[{\"value\":\"value\",\"label\":\"label\",\"description\":\"description\"},{\"value\":\"value\",\"label\":\"label\",\"description\":\"description\"}],\"name\":\"name\",\"description\":\"description\",\"createdAt\":\"2024-01-15T09:30:00Z\",\"updatedAt\":\"2024-01-15T09:30:00Z\",\"status\":\"ACTIVE\",\"createdBy\":{\"mavenUserId\":{\"level\":\"AGENT\",\"organizationId\":\"organizationId\",\"agentId\":\"agentId\",\"type\":\"AGENT\",\"appId\":\"appId\",\"referenceId\":\"x\"},\"name\":\"name\",\"actingAppId\":\"actingAppId\"},\"updatedBy\":{\"mavenUserId\":{\"level\":\"AGENT\",\"organizationId\":\"organizationId\",\"agentId\":\"agentId\",\"type\":\"AGENT\",\"appId\":\"appId\",\"referenceId\":\"x\"},\"name\":\"name\",\"actingAppId\":\"actingAppId\"}}}],\"charters\":[{\"type\":\"added\",\"after\":{\"charterId\":{\"organizationId\":\"organizationId\",\"agentId\":\"agentId\",\"type\":\"AGENT\",\"appId\":\"appId\",\"referenceId\":\"x\"},\"parentCharterId\":{\"organizationId\":\"organizationId\",\"agentId\":\"agentId\",\"type\":\"AGENT\",\"appId\":\"appId\",\"referenceId\":\"x\"},\"childCharterIds\":[{\"organizationId\":\"organizationId\",\"agentId\":\"agentId\",\"type\":\"AGENT\",\"appId\":\"appId\",\"referenceId\":\"x\"},{\"organizationId\":\"organizationId\",\"agentId\":\"agentId\",\"type\":\"AGENT\",\"appId\":\"appId\",\"referenceId\":\"x\"}],\"segmentId\":{\"organizationId\":\"organizationId\",\"agentId\":\"agentId\",\"type\":\"AGENT\",\"appId\":\"appId\",\"referenceId\":\"x\"},\"precondition\":{\"preconditionType\":\"user\",\"key\":\"key\",\"value\":\"value\",\"values\":[\"values\",\"values\"],\"fieldCondition\":{\"fieldValidationType\":\"string\",\"value\":{\"opType\":\"comparison\",\"operator\":\"EQ\",\"value\":\"value\"}},\"operator\":\"NOT\"},\"status\":\"ACTIVE\",\"type\":\"STANDARD\",\"childrenExclusionPolicy\":\"DEFAULT\",\"userRank\":1,\"references\":{\"knowledgeBaseIds\":[{\"organizationId\":\"organizationId\",\"agentId\":\"agentId\",\"type\":\"AGENT\",\"appId\":\"appId\",\"referenceId\":\"x\"}],\"knowledgeBases\":[{\"knowledgeBaseId\":{\"organizationId\":\"organizationId\",\"agentId\":\"agentId\",\"type\":\"AGENT\",\"appId\":\"appId\",\"referenceId\":\"x\"}},{\"knowledgeBaseId\":{\"organizationId\":\"organizationId\",\"agentId\":\"agentId\",\"type\":\"AGENT\",\"appId\":\"appId\",\"referenceId\":\"x\"}}],\"actionIds\":[{\"organizationId\":\"organizationId\",\"agentId\":\"agentId\",\"type\":\"AGENT\",\"appId\":\"appId\",\"referenceId\":\"x\"}]},\"createdAt\":\"2024-01-15T09:30:00Z\",\"updatedAt\":\"2024-01-15T09:30:00Z\",\"createdBy\":{\"mavenUserId\":{\"level\":\"AGENT\",\"organizationId\":\"organizationId\",\"agentId\":\"agentId\",\"type\":\"AGENT\",\"appId\":\"appId\",\"referenceId\":\"x\"},\"name\":\"name\",\"actingAppId\":\"actingAppId\"},\"updatedBy\":{\"mavenUserId\":{\"level\":\"AGENT\",\"organizationId\":\"organizationId\",\"agentId\":\"agentId\",\"type\":\"AGENT\",\"appId\":\"appId\",\"referenceId\":\"x\"},\"name\":\"name\",\"actingAppId\":\"actingAppId\"},\"name\":\"name\",\"variantId\":{\"type\":\"AGENT\",\"appId\":\"appId\",\"referenceId\":\"x\"},\"description\":\"description\",\"manual\":\"manual\"}},{\"type\":\"added\",\"after\":{\"charterId\":{\"organizationId\":\"organizationId\",\"agentId\":\"agentId\",\"type\":\"AGENT\",\"appId\":\"appId\",\"referenceId\":\"x\"},\"parentCharterId\":{\"organizationId\":\"organizationId\",\"agentId\":\"agentId\",\"type\":\"AGENT\",\"appId\":\"appId\",\"referenceId\":\"x\"},\"childCharterIds\":[{\"organizationId\":\"organizationId\",\"agentId\":\"agentId\",\"type\":\"AGENT\",\"appId\":\"appId\",\"referenceId\":\"x\"},{\"organizationId\":\"organizationId\",\"agentId\":\"agentId\",\"type\":\"AGENT\",\"appId\":\"appId\",\"referenceId\":\"x\"}],\"segmentId\":{\"organizationId\":\"organizationId\",\"agentId\":\"agentId\",\"type\":\"AGENT\",\"appId\":\"appId\",\"referenceId\":\"x\"},\"precondition\":{\"preconditionType\":\"user\",\"key\":\"key\",\"value\":\"value\",\"values\":[\"values\",\"values\"],\"fieldCondition\":{\"fieldValidationType\":\"string\",\"value\":{\"opType\":\"comparison\",\"operator\":\"EQ\",\"value\":\"value\"}},\"operator\":\"NOT\"},\"status\":\"ACTIVE\",\"type\":\"STANDARD\",\"childrenExclusionPolicy\":\"DEFAULT\",\"userRank\":1,\"references\":{\"knowledgeBaseIds\":[{\"organizationId\":\"organizationId\",\"agentId\":\"agentId\",\"type\":\"AGENT\",\"appId\":\"appId\",\"referenceId\":\"x\"}],\"knowledgeBases\":[{\"knowledgeBaseId\":{\"organizationId\":\"organizationId\",\"agentId\":\"agentId\",\"type\":\"AGENT\",\"appId\":\"appId\",\"referenceId\":\"x\"}},{\"knowledgeBaseId\":{\"organizationId\":\"organizationId\",\"agentId\":\"agentId\",\"type\":\"AGENT\",\"appId\":\"appId\",\"referenceId\":\"x\"}}],\"actionIds\":[{\"organizationId\":\"organizationId\",\"agentId\":\"agentId\",\"type\":\"AGENT\",\"appId\":\"appId\",\"referenceId\":\"x\"}]},\"createdAt\":\"2024-01-15T09:30:00Z\",\"updatedAt\":\"2024-01-15T09:30:00Z\",\"createdBy\":{\"mavenUserId\":{\"level\":\"AGENT\",\"organizationId\":\"organizationId\",\"agentId\":\"agentId\",\"type\":\"AGENT\",\"appId\":\"appId\",\"referenceId\":\"x\"},\"name\":\"name\",\"actingAppId\":\"actingAppId\"},\"updatedBy\":{\"mavenUserId\":{\"level\":\"AGENT\",\"organizationId\":\"organizationId\",\"agentId\":\"agentId\",\"type\":\"AGENT\",\"appId\":\"appId\",\"referenceId\":\"x\"},\"name\":\"name\",\"actingAppId\":\"actingAppId\"},\"name\":\"name\",\"variantId\":{\"type\":\"AGENT\",\"appId\":\"appId\",\"referenceId\":\"x\"},\"description\":\"description\",\"manual\":\"manual\"}}],\"agentSettings\":{\"changed\":[\"SYSTEM_FALLBACK_MESSAGE\"],\"before\":{\"systemFallbackMessage\":\"systemFallbackMessage\",\"contentSafetyViolationResponsePromptText\":\"contentSafetyViolationResponsePromptText\"},\"after\":{\"systemFallbackMessage\":\"systemFallbackMessage\",\"contentSafetyViolationResponsePromptText\":\"contentSafetyViolationResponsePromptText\"}}}}"));
        WorkingSetDiffResponse response = client.agentVariants().diffWorkingSet(
            "variantReferenceId",
            WorkingSetDiffRequest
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
            + "  \"variantId\": {\n"
            + "    \"organizationId\": \"organizationId\",\n"
            + "    \"agentId\": \"agentId\",\n"
            + "    \"type\": \"AGENT\",\n"
            + "    \"appId\": \"appId\",\n"
            + "    \"referenceId\": \"x\"\n"
            + "  },\n"
            + "  \"workingSetRevision\": 1000000,\n"
            + "  \"differences\": {\n"
            + "    \"intelligentFields\": [\n"
            + "      {\n"
            + "        \"type\": \"added\",\n"
            + "        \"after\": {\n"
            + "          \"fieldId\": {\n"
            + "            \"organizationId\": \"organizationId\",\n"
            + "            \"agentId\": \"agentId\",\n"
            + "            \"type\": \"AGENT\",\n"
            + "            \"appId\": \"appId\",\n"
            + "            \"referenceId\": \"x\"\n"
            + "          },\n"
            + "          \"entityType\": \"AGENT\",\n"
            + "          \"variantId\": {\n"
            + "            \"type\": \"AGENT\",\n"
            + "            \"appId\": \"appId\",\n"
            + "            \"referenceId\": \"x\"\n"
            + "          },\n"
            + "          \"validationType\": \"STRING\",\n"
            + "          \"definition\": \"definition\",\n"
            + "          \"enumOptions\": [\n"
            + "            {\n"
            + "              \"value\": \"value\",\n"
            + "              \"label\": \"label\",\n"
            + "              \"description\": \"description\"\n"
            + "            },\n"
            + "            {\n"
            + "              \"value\": \"value\",\n"
            + "              \"label\": \"label\",\n"
            + "              \"description\": \"description\"\n"
            + "            }\n"
            + "          ],\n"
            + "          \"name\": \"name\",\n"
            + "          \"description\": \"description\",\n"
            + "          \"createdAt\": \"2024-01-15T09:30:00Z\",\n"
            + "          \"updatedAt\": \"2024-01-15T09:30:00Z\",\n"
            + "          \"status\": \"ACTIVE\",\n"
            + "          \"createdBy\": {\n"
            + "            \"mavenUserId\": {\n"
            + "              \"level\": \"AGENT\",\n"
            + "              \"organizationId\": \"organizationId\",\n"
            + "              \"agentId\": \"agentId\",\n"
            + "              \"type\": \"AGENT\",\n"
            + "              \"appId\": \"appId\",\n"
            + "              \"referenceId\": \"x\"\n"
            + "            },\n"
            + "            \"name\": \"name\",\n"
            + "            \"actingAppId\": \"actingAppId\"\n"
            + "          },\n"
            + "          \"updatedBy\": {\n"
            + "            \"mavenUserId\": {\n"
            + "              \"level\": \"AGENT\",\n"
            + "              \"organizationId\": \"organizationId\",\n"
            + "              \"agentId\": \"agentId\",\n"
            + "              \"type\": \"AGENT\",\n"
            + "              \"appId\": \"appId\",\n"
            + "              \"referenceId\": \"x\"\n"
            + "            },\n"
            + "            \"name\": \"name\",\n"
            + "            \"actingAppId\": \"actingAppId\"\n"
            + "          }\n"
            + "        }\n"
            + "      },\n"
            + "      {\n"
            + "        \"type\": \"added\",\n"
            + "        \"after\": {\n"
            + "          \"fieldId\": {\n"
            + "            \"organizationId\": \"organizationId\",\n"
            + "            \"agentId\": \"agentId\",\n"
            + "            \"type\": \"AGENT\",\n"
            + "            \"appId\": \"appId\",\n"
            + "            \"referenceId\": \"x\"\n"
            + "          },\n"
            + "          \"entityType\": \"AGENT\",\n"
            + "          \"variantId\": {\n"
            + "            \"type\": \"AGENT\",\n"
            + "            \"appId\": \"appId\",\n"
            + "            \"referenceId\": \"x\"\n"
            + "          },\n"
            + "          \"validationType\": \"STRING\",\n"
            + "          \"definition\": \"definition\",\n"
            + "          \"enumOptions\": [\n"
            + "            {\n"
            + "              \"value\": \"value\",\n"
            + "              \"label\": \"label\",\n"
            + "              \"description\": \"description\"\n"
            + "            },\n"
            + "            {\n"
            + "              \"value\": \"value\",\n"
            + "              \"label\": \"label\",\n"
            + "              \"description\": \"description\"\n"
            + "            }\n"
            + "          ],\n"
            + "          \"name\": \"name\",\n"
            + "          \"description\": \"description\",\n"
            + "          \"createdAt\": \"2024-01-15T09:30:00Z\",\n"
            + "          \"updatedAt\": \"2024-01-15T09:30:00Z\",\n"
            + "          \"status\": \"ACTIVE\",\n"
            + "          \"createdBy\": {\n"
            + "            \"mavenUserId\": {\n"
            + "              \"level\": \"AGENT\",\n"
            + "              \"organizationId\": \"organizationId\",\n"
            + "              \"agentId\": \"agentId\",\n"
            + "              \"type\": \"AGENT\",\n"
            + "              \"appId\": \"appId\",\n"
            + "              \"referenceId\": \"x\"\n"
            + "            },\n"
            + "            \"name\": \"name\",\n"
            + "            \"actingAppId\": \"actingAppId\"\n"
            + "          },\n"
            + "          \"updatedBy\": {\n"
            + "            \"mavenUserId\": {\n"
            + "              \"level\": \"AGENT\",\n"
            + "              \"organizationId\": \"organizationId\",\n"
            + "              \"agentId\": \"agentId\",\n"
            + "              \"type\": \"AGENT\",\n"
            + "              \"appId\": \"appId\",\n"
            + "              \"referenceId\": \"x\"\n"
            + "            },\n"
            + "            \"name\": \"name\",\n"
            + "            \"actingAppId\": \"actingAppId\"\n"
            + "          }\n"
            + "        }\n"
            + "      }\n"
            + "    ],\n"
            + "    \"charters\": [\n"
            + "      {\n"
            + "        \"type\": \"added\",\n"
            + "        \"after\": {\n"
            + "          \"charterId\": {\n"
            + "            \"organizationId\": \"organizationId\",\n"
            + "            \"agentId\": \"agentId\",\n"
            + "            \"type\": \"AGENT\",\n"
            + "            \"appId\": \"appId\",\n"
            + "            \"referenceId\": \"x\"\n"
            + "          },\n"
            + "          \"parentCharterId\": {\n"
            + "            \"organizationId\": \"organizationId\",\n"
            + "            \"agentId\": \"agentId\",\n"
            + "            \"type\": \"AGENT\",\n"
            + "            \"appId\": \"appId\",\n"
            + "            \"referenceId\": \"x\"\n"
            + "          },\n"
            + "          \"childCharterIds\": [\n"
            + "            {\n"
            + "              \"organizationId\": \"organizationId\",\n"
            + "              \"agentId\": \"agentId\",\n"
            + "              \"type\": \"AGENT\",\n"
            + "              \"appId\": \"appId\",\n"
            + "              \"referenceId\": \"x\"\n"
            + "            },\n"
            + "            {\n"
            + "              \"organizationId\": \"organizationId\",\n"
            + "              \"agentId\": \"agentId\",\n"
            + "              \"type\": \"AGENT\",\n"
            + "              \"appId\": \"appId\",\n"
            + "              \"referenceId\": \"x\"\n"
            + "            }\n"
            + "          ],\n"
            + "          \"segmentId\": {\n"
            + "            \"organizationId\": \"organizationId\",\n"
            + "            \"agentId\": \"agentId\",\n"
            + "            \"type\": \"AGENT\",\n"
            + "            \"appId\": \"appId\",\n"
            + "            \"referenceId\": \"x\"\n"
            + "          },\n"
            + "          \"precondition\": {\n"
            + "            \"preconditionType\": \"user\",\n"
            + "            \"key\": \"key\",\n"
            + "            \"value\": \"value\",\n"
            + "            \"values\": [\n"
            + "              \"values\",\n"
            + "              \"values\"\n"
            + "            ],\n"
            + "            \"fieldCondition\": {\n"
            + "              \"fieldValidationType\": \"string\",\n"
            + "              \"value\": {\n"
            + "                \"opType\": \"comparison\",\n"
            + "                \"operator\": \"EQ\",\n"
            + "                \"value\": \"value\"\n"
            + "              }\n"
            + "            },\n"
            + "            \"operator\": \"NOT\"\n"
            + "          },\n"
            + "          \"status\": \"ACTIVE\",\n"
            + "          \"type\": \"STANDARD\",\n"
            + "          \"childrenExclusionPolicy\": \"DEFAULT\",\n"
            + "          \"userRank\": 1,\n"
            + "          \"references\": {\n"
            + "            \"knowledgeBaseIds\": [\n"
            + "              {\n"
            + "                \"organizationId\": \"organizationId\",\n"
            + "                \"agentId\": \"agentId\",\n"
            + "                \"type\": \"AGENT\",\n"
            + "                \"appId\": \"appId\",\n"
            + "                \"referenceId\": \"x\"\n"
            + "              }\n"
            + "            ],\n"
            + "            \"knowledgeBases\": [\n"
            + "              {\n"
            + "                \"knowledgeBaseId\": {\n"
            + "                  \"organizationId\": \"organizationId\",\n"
            + "                  \"agentId\": \"agentId\",\n"
            + "                  \"type\": \"AGENT\",\n"
            + "                  \"appId\": \"appId\",\n"
            + "                  \"referenceId\": \"x\"\n"
            + "                }\n"
            + "              },\n"
            + "              {\n"
            + "                \"knowledgeBaseId\": {\n"
            + "                  \"organizationId\": \"organizationId\",\n"
            + "                  \"agentId\": \"agentId\",\n"
            + "                  \"type\": \"AGENT\",\n"
            + "                  \"appId\": \"appId\",\n"
            + "                  \"referenceId\": \"x\"\n"
            + "                }\n"
            + "              }\n"
            + "            ],\n"
            + "            \"actionIds\": [\n"
            + "              {\n"
            + "                \"organizationId\": \"organizationId\",\n"
            + "                \"agentId\": \"agentId\",\n"
            + "                \"type\": \"AGENT\",\n"
            + "                \"appId\": \"appId\",\n"
            + "                \"referenceId\": \"x\"\n"
            + "              }\n"
            + "            ]\n"
            + "          },\n"
            + "          \"createdAt\": \"2024-01-15T09:30:00Z\",\n"
            + "          \"updatedAt\": \"2024-01-15T09:30:00Z\",\n"
            + "          \"createdBy\": {\n"
            + "            \"mavenUserId\": {\n"
            + "              \"level\": \"AGENT\",\n"
            + "              \"organizationId\": \"organizationId\",\n"
            + "              \"agentId\": \"agentId\",\n"
            + "              \"type\": \"AGENT\",\n"
            + "              \"appId\": \"appId\",\n"
            + "              \"referenceId\": \"x\"\n"
            + "            },\n"
            + "            \"name\": \"name\",\n"
            + "            \"actingAppId\": \"actingAppId\"\n"
            + "          },\n"
            + "          \"updatedBy\": {\n"
            + "            \"mavenUserId\": {\n"
            + "              \"level\": \"AGENT\",\n"
            + "              \"organizationId\": \"organizationId\",\n"
            + "              \"agentId\": \"agentId\",\n"
            + "              \"type\": \"AGENT\",\n"
            + "              \"appId\": \"appId\",\n"
            + "              \"referenceId\": \"x\"\n"
            + "            },\n"
            + "            \"name\": \"name\",\n"
            + "            \"actingAppId\": \"actingAppId\"\n"
            + "          },\n"
            + "          \"name\": \"name\",\n"
            + "          \"variantId\": {\n"
            + "            \"type\": \"AGENT\",\n"
            + "            \"appId\": \"appId\",\n"
            + "            \"referenceId\": \"x\"\n"
            + "          },\n"
            + "          \"description\": \"description\",\n"
            + "          \"manual\": \"manual\"\n"
            + "        }\n"
            + "      },\n"
            + "      {\n"
            + "        \"type\": \"added\",\n"
            + "        \"after\": {\n"
            + "          \"charterId\": {\n"
            + "            \"organizationId\": \"organizationId\",\n"
            + "            \"agentId\": \"agentId\",\n"
            + "            \"type\": \"AGENT\",\n"
            + "            \"appId\": \"appId\",\n"
            + "            \"referenceId\": \"x\"\n"
            + "          },\n"
            + "          \"parentCharterId\": {\n"
            + "            \"organizationId\": \"organizationId\",\n"
            + "            \"agentId\": \"agentId\",\n"
            + "            \"type\": \"AGENT\",\n"
            + "            \"appId\": \"appId\",\n"
            + "            \"referenceId\": \"x\"\n"
            + "          },\n"
            + "          \"childCharterIds\": [\n"
            + "            {\n"
            + "              \"organizationId\": \"organizationId\",\n"
            + "              \"agentId\": \"agentId\",\n"
            + "              \"type\": \"AGENT\",\n"
            + "              \"appId\": \"appId\",\n"
            + "              \"referenceId\": \"x\"\n"
            + "            },\n"
            + "            {\n"
            + "              \"organizationId\": \"organizationId\",\n"
            + "              \"agentId\": \"agentId\",\n"
            + "              \"type\": \"AGENT\",\n"
            + "              \"appId\": \"appId\",\n"
            + "              \"referenceId\": \"x\"\n"
            + "            }\n"
            + "          ],\n"
            + "          \"segmentId\": {\n"
            + "            \"organizationId\": \"organizationId\",\n"
            + "            \"agentId\": \"agentId\",\n"
            + "            \"type\": \"AGENT\",\n"
            + "            \"appId\": \"appId\",\n"
            + "            \"referenceId\": \"x\"\n"
            + "          },\n"
            + "          \"precondition\": {\n"
            + "            \"preconditionType\": \"user\",\n"
            + "            \"key\": \"key\",\n"
            + "            \"value\": \"value\",\n"
            + "            \"values\": [\n"
            + "              \"values\",\n"
            + "              \"values\"\n"
            + "            ],\n"
            + "            \"fieldCondition\": {\n"
            + "              \"fieldValidationType\": \"string\",\n"
            + "              \"value\": {\n"
            + "                \"opType\": \"comparison\",\n"
            + "                \"operator\": \"EQ\",\n"
            + "                \"value\": \"value\"\n"
            + "              }\n"
            + "            },\n"
            + "            \"operator\": \"NOT\"\n"
            + "          },\n"
            + "          \"status\": \"ACTIVE\",\n"
            + "          \"type\": \"STANDARD\",\n"
            + "          \"childrenExclusionPolicy\": \"DEFAULT\",\n"
            + "          \"userRank\": 1,\n"
            + "          \"references\": {\n"
            + "            \"knowledgeBaseIds\": [\n"
            + "              {\n"
            + "                \"organizationId\": \"organizationId\",\n"
            + "                \"agentId\": \"agentId\",\n"
            + "                \"type\": \"AGENT\",\n"
            + "                \"appId\": \"appId\",\n"
            + "                \"referenceId\": \"x\"\n"
            + "              }\n"
            + "            ],\n"
            + "            \"knowledgeBases\": [\n"
            + "              {\n"
            + "                \"knowledgeBaseId\": {\n"
            + "                  \"organizationId\": \"organizationId\",\n"
            + "                  \"agentId\": \"agentId\",\n"
            + "                  \"type\": \"AGENT\",\n"
            + "                  \"appId\": \"appId\",\n"
            + "                  \"referenceId\": \"x\"\n"
            + "                }\n"
            + "              },\n"
            + "              {\n"
            + "                \"knowledgeBaseId\": {\n"
            + "                  \"organizationId\": \"organizationId\",\n"
            + "                  \"agentId\": \"agentId\",\n"
            + "                  \"type\": \"AGENT\",\n"
            + "                  \"appId\": \"appId\",\n"
            + "                  \"referenceId\": \"x\"\n"
            + "                }\n"
            + "              }\n"
            + "            ],\n"
            + "            \"actionIds\": [\n"
            + "              {\n"
            + "                \"organizationId\": \"organizationId\",\n"
            + "                \"agentId\": \"agentId\",\n"
            + "                \"type\": \"AGENT\",\n"
            + "                \"appId\": \"appId\",\n"
            + "                \"referenceId\": \"x\"\n"
            + "              }\n"
            + "            ]\n"
            + "          },\n"
            + "          \"createdAt\": \"2024-01-15T09:30:00Z\",\n"
            + "          \"updatedAt\": \"2024-01-15T09:30:00Z\",\n"
            + "          \"createdBy\": {\n"
            + "            \"mavenUserId\": {\n"
            + "              \"level\": \"AGENT\",\n"
            + "              \"organizationId\": \"organizationId\",\n"
            + "              \"agentId\": \"agentId\",\n"
            + "              \"type\": \"AGENT\",\n"
            + "              \"appId\": \"appId\",\n"
            + "              \"referenceId\": \"x\"\n"
            + "            },\n"
            + "            \"name\": \"name\",\n"
            + "            \"actingAppId\": \"actingAppId\"\n"
            + "          },\n"
            + "          \"updatedBy\": {\n"
            + "            \"mavenUserId\": {\n"
            + "              \"level\": \"AGENT\",\n"
            + "              \"organizationId\": \"organizationId\",\n"
            + "              \"agentId\": \"agentId\",\n"
            + "              \"type\": \"AGENT\",\n"
            + "              \"appId\": \"appId\",\n"
            + "              \"referenceId\": \"x\"\n"
            + "            },\n"
            + "            \"name\": \"name\",\n"
            + "            \"actingAppId\": \"actingAppId\"\n"
            + "          },\n"
            + "          \"name\": \"name\",\n"
            + "          \"variantId\": {\n"
            + "            \"type\": \"AGENT\",\n"
            + "            \"appId\": \"appId\",\n"
            + "            \"referenceId\": \"x\"\n"
            + "          },\n"
            + "          \"description\": \"description\",\n"
            + "          \"manual\": \"manual\"\n"
            + "        }\n"
            + "      }\n"
            + "    ],\n"
            + "    \"agentSettings\": {\n"
            + "      \"changed\": [\n"
            + "        \"SYSTEM_FALLBACK_MESSAGE\"\n"
            + "      ],\n"
            + "      \"before\": {\n"
            + "        \"systemFallbackMessage\": \"systemFallbackMessage\",\n"
            + "        \"contentSafetyViolationResponsePromptText\": \"contentSafetyViolationResponsePromptText\"\n"
            + "      },\n"
            + "      \"after\": {\n"
            + "        \"systemFallbackMessage\": \"systemFallbackMessage\",\n"
            + "        \"contentSafetyViolationResponsePromptText\": \"contentSafetyViolationResponsePromptText\"\n"
            + "      }\n"
            + "    }\n"
            + "  }\n"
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
    public void testDiscardEdits() throws Exception {
        server.enqueue(new MockResponse()
            .setResponseCode(200)
            .setBody("{\"variantId\":{\"referenceId\":\"variant_123\",\"appId\":\"zendesk\",\"organizationId\":\"acme\",\"agentId\":\"support\",\"type\":\"AGENT_VARIANT\"},\"status\":\"ACTIVE\",\"title\":\"Agent Variant 123\",\"description\":\"This variant is used for support agents.\",\"workingSetRevision\":0,\"createdAt\":\"2024-01-01T12:00:00Z\",\"updatedAt\":\"2024-01-02T12:00:00Z\"}"));
        AgentVariantResponse response = client.agentVariants().discardEdits(
            "variantReferenceId_123",
            DiscardWorkingSetEditsRequest
                .builder()
                .build()
        );
        RecordedRequest request = server.takeRequest();
        Assertions.assertNotNull(request);
        Assertions.assertEquals("DELETE", request.getMethod());
        
        // Validate response body
        Assertions.assertNotNull(response, "Response should not be null");
        String actualResponseJson = objectMapper.writeValueAsString(response);
        String expectedResponseBody = ""
            + "{\n"
            + "  \"variantId\": {\n"
            + "    \"referenceId\": \"variant_123\",\n"
            + "    \"appId\": \"zendesk\",\n"
            + "    \"organizationId\": \"acme\",\n"
            + "    \"agentId\": \"support\",\n"
            + "    \"type\": \"AGENT_VARIANT\"\n"
            + "  },\n"
            + "  \"status\": \"ACTIVE\",\n"
            + "  \"title\": \"Agent Variant 123\",\n"
            + "  \"description\": \"This variant is used for support agents.\",\n"
            + "  \"workingSetRevision\": 0,\n"
            + "  \"createdAt\": \"2024-01-01T12:00:00Z\",\n"
            + "  \"updatedAt\": \"2024-01-02T12:00:00Z\"\n"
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
            .setBody("{\"variantId\":{\"referenceId\":\"variant_123\",\"appId\":\"zendesk\",\"organizationId\":\"acme\",\"agentId\":\"support\",\"type\":\"AGENT_VARIANT\"},\"status\":\"ACTIVE\",\"title\":\"Agent Variant 123\",\"description\":\"This variant is used for support agents.\",\"workingSetRevision\":0,\"createdAt\":\"2024-01-01T12:00:00Z\",\"updatedAt\":\"2024-01-02T12:00:00Z\"}"));
        AgentVariantResponse response = client.agentVariants().delete(
            "variantReferenceId_123",
            AgentVariantDeleteRequest
                .builder()
                .build()
        );
        RecordedRequest request = server.takeRequest();
        Assertions.assertNotNull(request);
        Assertions.assertEquals("DELETE", request.getMethod());
        
        // Validate response body
        Assertions.assertNotNull(response, "Response should not be null");
        String actualResponseJson = objectMapper.writeValueAsString(response);
        String expectedResponseBody = ""
            + "{\n"
            + "  \"variantId\": {\n"
            + "    \"referenceId\": \"variant_123\",\n"
            + "    \"appId\": \"zendesk\",\n"
            + "    \"organizationId\": \"acme\",\n"
            + "    \"agentId\": \"support\",\n"
            + "    \"type\": \"AGENT_VARIANT\"\n"
            + "  },\n"
            + "  \"status\": \"ACTIVE\",\n"
            + "  \"title\": \"Agent Variant 123\",\n"
            + "  \"description\": \"This variant is used for support agents.\",\n"
            + "  \"workingSetRevision\": 0,\n"
            + "  \"createdAt\": \"2024-01-01T12:00:00Z\",\n"
            + "  \"updatedAt\": \"2024-01-02T12:00:00Z\"\n"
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
    public void testCommit() throws Exception {
        server.enqueue(new MockResponse()
            .setResponseCode(200)
            .setBody("{\"variantId\":{\"organizationId\":\"organizationId\",\"agentId\":\"agentId\",\"type\":\"AGENT\",\"appId\":\"appId\",\"referenceId\":\"x\"},\"status\":\"ACTIVE\",\"title\":\"title\",\"description\":\"description\",\"baseVariantId\":{\"organizationId\":\"organizationId\",\"agentId\":\"agentId\",\"type\":\"AGENT\",\"appId\":\"appId\",\"referenceId\":\"x\"},\"committedFromVariantId\":{\"organizationId\":\"organizationId\",\"agentId\":\"agentId\",\"type\":\"AGENT\",\"appId\":\"appId\",\"referenceId\":\"x\"},\"workingSetRevision\":1000000,\"createdAt\":\"2024-01-15T09:30:00Z\",\"createdBy\":{\"mavenUserId\":{\"level\":\"AGENT\",\"organizationId\":\"organizationId\",\"agentId\":\"agentId\",\"type\":\"AGENT\",\"appId\":\"appId\",\"referenceId\":\"x\"},\"name\":\"name\",\"actingAppId\":\"actingAppId\"},\"updatedAt\":\"2024-01-15T09:30:00Z\",\"updatedBy\":{\"mavenUserId\":{\"level\":\"AGENT\",\"organizationId\":\"organizationId\",\"agentId\":\"agentId\",\"type\":\"AGENT\",\"appId\":\"appId\",\"referenceId\":\"x\"},\"name\":\"name\",\"actingAppId\":\"actingAppId\"}}"));
        AgentVariantResponse response = client.agentVariants().commit(
            "variantReferenceId",
            AgentVariantCommitRequest
                .builder()
                .newVariantId(
                    EntityIdBase
                        .builder()
                        .referenceId("x")
                        .build()
                )
                .expectedWorkingSetRevision(1000000L)
                .title("title")
                .build()
        );
        RecordedRequest request = server.takeRequest();
        Assertions.assertNotNull(request);
        Assertions.assertEquals("POST", request.getMethod());
        // Validate request body
        String actualRequestBody = request.getBody().readUtf8();
        String expectedRequestBody = ""
            + "{\n"
            + "  \"newVariantId\": {\n"
            + "    \"referenceId\": \"x\"\n"
            + "  },\n"
            + "  \"expectedWorkingSetRevision\": 1000000,\n"
            + "  \"title\": \"title\"\n"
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
            + "  \"variantId\": {\n"
            + "    \"organizationId\": \"organizationId\",\n"
            + "    \"agentId\": \"agentId\",\n"
            + "    \"type\": \"AGENT\",\n"
            + "    \"appId\": \"appId\",\n"
            + "    \"referenceId\": \"x\"\n"
            + "  },\n"
            + "  \"status\": \"ACTIVE\",\n"
            + "  \"title\": \"title\",\n"
            + "  \"description\": \"description\",\n"
            + "  \"baseVariantId\": {\n"
            + "    \"organizationId\": \"organizationId\",\n"
            + "    \"agentId\": \"agentId\",\n"
            + "    \"type\": \"AGENT\",\n"
            + "    \"appId\": \"appId\",\n"
            + "    \"referenceId\": \"x\"\n"
            + "  },\n"
            + "  \"committedFromVariantId\": {\n"
            + "    \"organizationId\": \"organizationId\",\n"
            + "    \"agentId\": \"agentId\",\n"
            + "    \"type\": \"AGENT\",\n"
            + "    \"appId\": \"appId\",\n"
            + "    \"referenceId\": \"x\"\n"
            + "  },\n"
            + "  \"workingSetRevision\": 1000000,\n"
            + "  \"createdAt\": \"2024-01-15T09:30:00Z\",\n"
            + "  \"createdBy\": {\n"
            + "    \"mavenUserId\": {\n"
            + "      \"level\": \"AGENT\",\n"
            + "      \"organizationId\": \"organizationId\",\n"
            + "      \"agentId\": \"agentId\",\n"
            + "      \"type\": \"AGENT\",\n"
            + "      \"appId\": \"appId\",\n"
            + "      \"referenceId\": \"x\"\n"
            + "    },\n"
            + "    \"name\": \"name\",\n"
            + "    \"actingAppId\": \"actingAppId\"\n"
            + "  },\n"
            + "  \"updatedAt\": \"2024-01-15T09:30:00Z\",\n"
            + "  \"updatedBy\": {\n"
            + "    \"mavenUserId\": {\n"
            + "      \"level\": \"AGENT\",\n"
            + "      \"organizationId\": \"organizationId\",\n"
            + "      \"agentId\": \"agentId\",\n"
            + "      \"type\": \"AGENT\",\n"
            + "      \"appId\": \"appId\",\n"
            + "      \"referenceId\": \"x\"\n"
            + "    },\n"
            + "    \"name\": \"name\",\n"
            + "    \"actingAppId\": \"actingAppId\"\n"
            + "  }\n"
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
    public void testCompare() throws Exception {
        server.enqueue(new MockResponse()
            .setResponseCode(200)
            .setBody("{\"fromVariantId\":{\"referenceId\":\"variant_123\",\"appId\":\"zendesk\",\"organizationId\":\"acme\",\"agentId\":\"support\",\"type\":\"AGENT_VARIANT\"},\"toVariantId\":{\"referenceId\":\"variant_456\",\"appId\":\"zendesk\",\"organizationId\":\"acme\",\"agentId\":\"support\",\"type\":\"AGENT_VARIANT\"},\"differences\":{\"intelligentFields\":[{\"type\":\"modified\",\"before\":{\"fieldId\":{\"referenceId\":\"ticket-priority\",\"appId\":\"zendesk\",\"organizationId\":\"acme\",\"agentId\":\"support\",\"type\":\"INTELLIGENT_FIELD\"},\"variantId\":{\"referenceId\":\"variant_123\",\"appId\":\"zendesk\",\"type\":\"AGENT_VARIANT\"},\"name\":\"Ticket Priority\",\"status\":\"ACTIVE\",\"entityType\":\"CONVERSATION\",\"validationType\":\"STRING\",\"definition\":\"The priority of the conversation, one of HIGH, MEDIUM, or LOW.\",\"createdAt\":\"2024-01-15T10:30:00Z\",\"updatedAt\":\"2024-01-15T10:30:00Z\"},\"after\":{\"fieldId\":{\"referenceId\":\"ticket-priority\",\"appId\":\"zendesk\",\"organizationId\":\"acme\",\"agentId\":\"support\",\"type\":\"INTELLIGENT_FIELD\"},\"variantId\":{\"referenceId\":\"variant_456\",\"appId\":\"zendesk\",\"type\":\"AGENT_VARIANT\"},\"name\":\"Ticket Priority\",\"status\":\"ACTIVE\",\"entityType\":\"CONVERSATION\",\"validationType\":\"STRING\",\"definition\":\"The priority of the conversation based on its urgency, one of HIGH, MEDIUM, or LOW.\",\"createdAt\":\"2024-01-15T10:30:00Z\",\"updatedAt\":\"2024-02-01T09:00:00Z\"}}],\"charters\":[]}}"));
        AgentVariantCompareResponse response = client.agentVariants().compare(
            AgentVariantCompareRequest
                .builder()
                .fromVariantId(
                    EntityIdWithoutAgent
                        .builder()
                        .referenceId("variant_123")
                        .appId("zendesk")
                        .type(EntityType.AGENT_VARIANT)
                        .build()
                )
                .toVariantId(
                    EntityIdWithoutAgent
                        .builder()
                        .referenceId("variant_456")
                        .appId("zendesk")
                        .type(EntityType.AGENT_VARIANT)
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
            + "  \"fromVariantId\": {\n"
            + "    \"referenceId\": \"variant_123\",\n"
            + "    \"appId\": \"zendesk\",\n"
            + "    \"type\": \"AGENT_VARIANT\"\n"
            + "  },\n"
            + "  \"toVariantId\": {\n"
            + "    \"referenceId\": \"variant_456\",\n"
            + "    \"appId\": \"zendesk\",\n"
            + "    \"type\": \"AGENT_VARIANT\"\n"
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
            + "  \"fromVariantId\": {\n"
            + "    \"referenceId\": \"variant_123\",\n"
            + "    \"appId\": \"zendesk\",\n"
            + "    \"organizationId\": \"acme\",\n"
            + "    \"agentId\": \"support\",\n"
            + "    \"type\": \"AGENT_VARIANT\"\n"
            + "  },\n"
            + "  \"toVariantId\": {\n"
            + "    \"referenceId\": \"variant_456\",\n"
            + "    \"appId\": \"zendesk\",\n"
            + "    \"organizationId\": \"acme\",\n"
            + "    \"agentId\": \"support\",\n"
            + "    \"type\": \"AGENT_VARIANT\"\n"
            + "  },\n"
            + "  \"differences\": {\n"
            + "    \"intelligentFields\": [\n"
            + "      {\n"
            + "        \"type\": \"modified\",\n"
            + "        \"before\": {\n"
            + "          \"fieldId\": {\n"
            + "            \"referenceId\": \"ticket-priority\",\n"
            + "            \"appId\": \"zendesk\",\n"
            + "            \"organizationId\": \"acme\",\n"
            + "            \"agentId\": \"support\",\n"
            + "            \"type\": \"INTELLIGENT_FIELD\"\n"
            + "          },\n"
            + "          \"variantId\": {\n"
            + "            \"referenceId\": \"variant_123\",\n"
            + "            \"appId\": \"zendesk\",\n"
            + "            \"type\": \"AGENT_VARIANT\"\n"
            + "          },\n"
            + "          \"name\": \"Ticket Priority\",\n"
            + "          \"status\": \"ACTIVE\",\n"
            + "          \"entityType\": \"CONVERSATION\",\n"
            + "          \"validationType\": \"STRING\",\n"
            + "          \"definition\": \"The priority of the conversation, one of HIGH, MEDIUM, or LOW.\",\n"
            + "          \"createdAt\": \"2024-01-15T10:30:00Z\",\n"
            + "          \"updatedAt\": \"2024-01-15T10:30:00Z\"\n"
            + "        },\n"
            + "        \"after\": {\n"
            + "          \"fieldId\": {\n"
            + "            \"referenceId\": \"ticket-priority\",\n"
            + "            \"appId\": \"zendesk\",\n"
            + "            \"organizationId\": \"acme\",\n"
            + "            \"agentId\": \"support\",\n"
            + "            \"type\": \"INTELLIGENT_FIELD\"\n"
            + "          },\n"
            + "          \"variantId\": {\n"
            + "            \"referenceId\": \"variant_456\",\n"
            + "            \"appId\": \"zendesk\",\n"
            + "            \"type\": \"AGENT_VARIANT\"\n"
            + "          },\n"
            + "          \"name\": \"Ticket Priority\",\n"
            + "          \"status\": \"ACTIVE\",\n"
            + "          \"entityType\": \"CONVERSATION\",\n"
            + "          \"validationType\": \"STRING\",\n"
            + "          \"definition\": \"The priority of the conversation based on its urgency, one of HIGH, MEDIUM, or LOW.\",\n"
            + "          \"createdAt\": \"2024-01-15T10:30:00Z\",\n"
            + "          \"updatedAt\": \"2024-02-01T09:00:00Z\"\n"
            + "        }\n"
            + "      }\n"
            + "    ],\n"
            + "    \"charters\": []\n"
            + "  }\n"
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
