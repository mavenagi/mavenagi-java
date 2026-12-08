package com.mavenagi;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.mavenagi.MavenAGI;
import com.mavenagi.core.ObjectMappers;
import com.mavenagi.resources.commons.types.EntityIdWithoutAgent;
import com.mavenagi.resources.commons.types.EntityType;
import com.mavenagi.resources.functions.requests.FunctionDeleteRequest;
import com.mavenagi.resources.functions.requests.FunctionGetRequest;
import com.mavenagi.resources.functions.requests.FunctionPatchRequest;
import com.mavenagi.resources.functions.requests.FunctionVersionGetRequest;
import com.mavenagi.resources.functions.requests.FunctionVersionRequest;
import com.mavenagi.resources.functions.types.ExecuteFunctionRequest;
import com.mavenagi.resources.functions.types.ExecuteFunctionResponse;
import com.mavenagi.resources.functions.types.FunctionParameterType;
import com.mavenagi.resources.functions.types.FunctionRequest;
import com.mavenagi.resources.functions.types.FunctionResponse;
import com.mavenagi.resources.functions.types.FunctionStatus;
import com.mavenagi.resources.functions.types.FunctionType;
import com.mavenagi.resources.functions.types.FunctionVersionResponse;
import com.mavenagi.resources.functions.types.FunctionVersionsSearchRequest;
import com.mavenagi.resources.functions.types.FunctionVersionsSearchResponse;
import com.mavenagi.resources.functions.types.FunctionsSearchRequest;
import com.mavenagi.resources.functions.types.FunctionsSearchResponse;
import com.mavenagi.resources.functions.types.PublishFunctionRequest;
import java.util.HashMap;
import okhttp3.mockwebserver.MockResponse;
import okhttp3.mockwebserver.MockWebServer;
import okhttp3.mockwebserver.RecordedRequest;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

public class FunctionsWireTest {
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
            .setBody("{\"functionId\":{\"referenceId\":\"get-balance\",\"type\":\"FUNCTION\",\"appId\":\"my-billing-system\"},\"functionType\":\"ACTION\",\"status\":\"ACTIVE\",\"publishedVersionId\":{\"referenceId\":\"functionversion_k3x9q2m7p1v8w4z6\",\"type\":\"FUNCTION_VERSION\",\"appId\":\"my-billing-system\"},\"latestVersionId\":{\"referenceId\":\"functionversion_r5t2y8u1i4o7p3a9\",\"type\":\"FUNCTION_VERSION\",\"appId\":\"my-billing-system\"},\"createdAt\":\"2026-09-01T12:00:00Z\",\"updatedAt\":\"2026-09-15T12:00:00Z\"}"));
        FunctionResponse response = client.functions().createOrUpdate(
            FunctionRequest
                .builder()
                .functionId(
                    EntityIdWithoutAgent
                        .builder()
                        .referenceId("get-balance")
                        .type(EntityType.FUNCTION)
                        .appId("my-billing-system")
                        .build()
                )
                .functionType(FunctionType.ACTION)
                .build()
        );
        RecordedRequest request = server.takeRequest();
        Assertions.assertNotNull(request);
        Assertions.assertEquals("PUT", request.getMethod());
        // Validate request body
        String actualRequestBody = request.getBody().readUtf8();
        String expectedRequestBody = ""
            + "{\n"
            + "  \"functionId\": {\n"
            + "    \"referenceId\": \"get-balance\",\n"
            + "    \"type\": \"FUNCTION\",\n"
            + "    \"appId\": \"my-billing-system\"\n"
            + "  },\n"
            + "  \"functionType\": \"ACTION\"\n"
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
            + "  \"functionId\": {\n"
            + "    \"referenceId\": \"get-balance\",\n"
            + "    \"type\": \"FUNCTION\",\n"
            + "    \"appId\": \"my-billing-system\"\n"
            + "  },\n"
            + "  \"functionType\": \"ACTION\",\n"
            + "  \"status\": \"ACTIVE\",\n"
            + "  \"publishedVersionId\": {\n"
            + "    \"referenceId\": \"functionversion_k3x9q2m7p1v8w4z6\",\n"
            + "    \"type\": \"FUNCTION_VERSION\",\n"
            + "    \"appId\": \"my-billing-system\"\n"
            + "  },\n"
            + "  \"latestVersionId\": {\n"
            + "    \"referenceId\": \"functionversion_r5t2y8u1i4o7p3a9\",\n"
            + "    \"type\": \"FUNCTION_VERSION\",\n"
            + "    \"appId\": \"my-billing-system\"\n"
            + "  },\n"
            + "  \"createdAt\": \"2026-09-01T12:00:00Z\",\n"
            + "  \"updatedAt\": \"2026-09-15T12:00:00Z\"\n"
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
            .setBody("{\"functionId\":{\"referenceId\":\"get-balance\",\"type\":\"FUNCTION\",\"appId\":\"my-billing-system\"},\"functionType\":\"ACTION\",\"status\":\"ACTIVE\",\"publishedVersionId\":{\"referenceId\":\"functionversion_k3x9q2m7p1v8w4z6\",\"type\":\"FUNCTION_VERSION\",\"appId\":\"my-billing-system\"},\"latestVersionId\":{\"referenceId\":\"functionversion_r5t2y8u1i4o7p3a9\",\"type\":\"FUNCTION_VERSION\",\"appId\":\"my-billing-system\"},\"createdAt\":\"2026-09-01T12:00:00Z\",\"updatedAt\":\"2026-09-15T12:00:00Z\"}"));
        FunctionResponse response = client.functions().get(
            "get-balance",
            FunctionGetRequest
                .builder()
                .appId("my-billing-system")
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
            + "  \"functionId\": {\n"
            + "    \"referenceId\": \"get-balance\",\n"
            + "    \"type\": \"FUNCTION\",\n"
            + "    \"appId\": \"my-billing-system\"\n"
            + "  },\n"
            + "  \"functionType\": \"ACTION\",\n"
            + "  \"status\": \"ACTIVE\",\n"
            + "  \"publishedVersionId\": {\n"
            + "    \"referenceId\": \"functionversion_k3x9q2m7p1v8w4z6\",\n"
            + "    \"type\": \"FUNCTION_VERSION\",\n"
            + "    \"appId\": \"my-billing-system\"\n"
            + "  },\n"
            + "  \"latestVersionId\": {\n"
            + "    \"referenceId\": \"functionversion_r5t2y8u1i4o7p3a9\",\n"
            + "    \"type\": \"FUNCTION_VERSION\",\n"
            + "    \"appId\": \"my-billing-system\"\n"
            + "  },\n"
            + "  \"createdAt\": \"2026-09-01T12:00:00Z\",\n"
            + "  \"updatedAt\": \"2026-09-15T12:00:00Z\"\n"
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
            .setBody("{\"functionId\":{\"referenceId\":\"get-balance\",\"type\":\"FUNCTION\",\"appId\":\"my-billing-system\"},\"functionType\":\"ACTION\",\"status\":\"ACTIVE\",\"publishedVersionId\":{\"referenceId\":\"functionversion_k3x9q2m7p1v8w4z6\",\"type\":\"FUNCTION_VERSION\",\"appId\":\"my-billing-system\"},\"latestVersionId\":{\"referenceId\":\"functionversion_r5t2y8u1i4o7p3a9\",\"type\":\"FUNCTION_VERSION\",\"appId\":\"my-billing-system\"},\"createdAt\":\"2026-09-01T12:00:00Z\",\"updatedAt\":\"2026-09-15T12:00:00Z\"}"));
        FunctionResponse response = client.functions().patch(
            "get-balance",
            FunctionPatchRequest
                .builder()
                .appId("my-billing-system")
                .status(FunctionStatus.ACTIVE)
                .build()
        );
        RecordedRequest request = server.takeRequest();
        Assertions.assertNotNull(request);
        Assertions.assertEquals("PATCH", request.getMethod());
        // Validate request body
        String actualRequestBody = request.getBody().readUtf8();
        String expectedRequestBody = ""
            + "{\n"
            + "  \"status\": \"ACTIVE\"\n"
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
            + "  \"functionId\": {\n"
            + "    \"referenceId\": \"get-balance\",\n"
            + "    \"type\": \"FUNCTION\",\n"
            + "    \"appId\": \"my-billing-system\"\n"
            + "  },\n"
            + "  \"functionType\": \"ACTION\",\n"
            + "  \"status\": \"ACTIVE\",\n"
            + "  \"publishedVersionId\": {\n"
            + "    \"referenceId\": \"functionversion_k3x9q2m7p1v8w4z6\",\n"
            + "    \"type\": \"FUNCTION_VERSION\",\n"
            + "    \"appId\": \"my-billing-system\"\n"
            + "  },\n"
            + "  \"latestVersionId\": {\n"
            + "    \"referenceId\": \"functionversion_r5t2y8u1i4o7p3a9\",\n"
            + "    \"type\": \"FUNCTION_VERSION\",\n"
            + "    \"appId\": \"my-billing-system\"\n"
            + "  },\n"
            + "  \"createdAt\": \"2026-09-01T12:00:00Z\",\n"
            + "  \"updatedAt\": \"2026-09-15T12:00:00Z\"\n"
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
            .setBody("{\"functionId\":{\"referenceId\":\"get-balance\",\"type\":\"FUNCTION\",\"appId\":\"my-billing-system\"},\"functionType\":\"ACTION\",\"status\":\"ACTIVE\",\"publishedVersionId\":{\"referenceId\":\"functionversion_k3x9q2m7p1v8w4z6\",\"type\":\"FUNCTION_VERSION\",\"appId\":\"my-billing-system\"},\"latestVersionId\":{\"referenceId\":\"functionversion_r5t2y8u1i4o7p3a9\",\"type\":\"FUNCTION_VERSION\",\"appId\":\"my-billing-system\"},\"createdAt\":\"2026-09-01T12:00:00Z\",\"updatedAt\":\"2026-09-15T12:00:00Z\"}"));
        FunctionResponse response = client.functions().delete(
            "get-balance",
            FunctionDeleteRequest
                .builder()
                .appId("my-billing-system")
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
            + "  \"functionId\": {\n"
            + "    \"referenceId\": \"get-balance\",\n"
            + "    \"type\": \"FUNCTION\",\n"
            + "    \"appId\": \"my-billing-system\"\n"
            + "  },\n"
            + "  \"functionType\": \"ACTION\",\n"
            + "  \"status\": \"ACTIVE\",\n"
            + "  \"publishedVersionId\": {\n"
            + "    \"referenceId\": \"functionversion_k3x9q2m7p1v8w4z6\",\n"
            + "    \"type\": \"FUNCTION_VERSION\",\n"
            + "    \"appId\": \"my-billing-system\"\n"
            + "  },\n"
            + "  \"latestVersionId\": {\n"
            + "    \"referenceId\": \"functionversion_r5t2y8u1i4o7p3a9\",\n"
            + "    \"type\": \"FUNCTION_VERSION\",\n"
            + "    \"appId\": \"my-billing-system\"\n"
            + "  },\n"
            + "  \"createdAt\": \"2026-09-01T12:00:00Z\",\n"
            + "  \"updatedAt\": \"2026-09-15T12:00:00Z\"\n"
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
            .setBody("{\"functions\":[{\"functionId\":{\"referenceId\":\"get-balance\",\"type\":\"FUNCTION\",\"appId\":\"my-billing-system\"},\"functionType\":\"ACTION\",\"status\":\"ACTIVE\",\"publishedVersionId\":{\"referenceId\":\"functionversion_k3x9q2m7p1v8w4z6\",\"type\":\"FUNCTION_VERSION\",\"appId\":\"my-billing-system\"},\"latestVersionId\":{\"referenceId\":\"functionversion_r5t2y8u1i4o7p3a9\",\"type\":\"FUNCTION_VERSION\",\"appId\":\"my-billing-system\"},\"createdAt\":\"2026-09-01T12:00:00Z\",\"updatedAt\":\"2026-09-15T12:00:00Z\"}],\"number\":0,\"size\":20,\"totalElements\":1,\"totalPages\":1}"));
        FunctionsSearchResponse response = client.functions().search(
            FunctionsSearchRequest
                .builder()
                .appId("my-billing-system")
                .build()
        );
        RecordedRequest request = server.takeRequest();
        Assertions.assertNotNull(request);
        Assertions.assertEquals("POST", request.getMethod());
        // Validate request body
        String actualRequestBody = request.getBody().readUtf8();
        String expectedRequestBody = ""
            + "{\n"
            + "  \"appId\": \"my-billing-system\"\n"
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
            + "  \"functions\": [\n"
            + "    {\n"
            + "      \"functionId\": {\n"
            + "        \"referenceId\": \"get-balance\",\n"
            + "        \"type\": \"FUNCTION\",\n"
            + "        \"appId\": \"my-billing-system\"\n"
            + "      },\n"
            + "      \"functionType\": \"ACTION\",\n"
            + "      \"status\": \"ACTIVE\",\n"
            + "      \"publishedVersionId\": {\n"
            + "        \"referenceId\": \"functionversion_k3x9q2m7p1v8w4z6\",\n"
            + "        \"type\": \"FUNCTION_VERSION\",\n"
            + "        \"appId\": \"my-billing-system\"\n"
            + "      },\n"
            + "      \"latestVersionId\": {\n"
            + "        \"referenceId\": \"functionversion_r5t2y8u1i4o7p3a9\",\n"
            + "        \"type\": \"FUNCTION_VERSION\",\n"
            + "        \"appId\": \"my-billing-system\"\n"
            + "      },\n"
            + "      \"createdAt\": \"2026-09-01T12:00:00Z\",\n"
            + "      \"updatedAt\": \"2026-09-15T12:00:00Z\"\n"
            + "    }\n"
            + "  ],\n"
            + "  \"number\": 0,\n"
            + "  \"size\": 20,\n"
            + "  \"totalElements\": 1,\n"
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
    public void testCreateVersion() throws Exception {
        server.enqueue(new MockResponse()
            .setResponseCode(200)
            .setBody("{\"versionId\":{\"referenceId\":\"functionversion_k3x9q2m7p1v8w4z6\",\"type\":\"FUNCTION_VERSION\",\"appId\":\"my-billing-system\"},\"functionId\":{\"referenceId\":\"get-balance\",\"type\":\"FUNCTION\",\"appId\":\"my-billing-system\"},\"code\":\"export default async ({params}) => ({balance: 42, accountId: params.accountId})\",\"parameters\":{\"accountId\":\"STRING\"},\"createdAt\":\"2026-09-15T12:00:00Z\",\"releasedAt\":\"2026-09-15T12:00:00Z\",\"published\":true}"));
        FunctionVersionResponse response = client.functions().createVersion(
            "get-balance",
            FunctionVersionRequest
                .builder()
                .code("export default async ({params}) => ({balance: 42, accountId: params.accountId})")
                .parameters(
                    new HashMap<String, FunctionParameterType>() {{
                        put("accountId", FunctionParameterType.STRING);
                    }}
                )
                .appId("my-billing-system")
                .build()
        );
        RecordedRequest request = server.takeRequest();
        Assertions.assertNotNull(request);
        Assertions.assertEquals("POST", request.getMethod());
        // Validate request body
        String actualRequestBody = request.getBody().readUtf8();
        String expectedRequestBody = ""
            + "{\n"
            + "  \"appId\": \"my-billing-system\",\n"
            + "  \"code\": \"export default async ({params}) => ({balance: 42, accountId: params.accountId})\",\n"
            + "  \"parameters\": {\n"
            + "    \"accountId\": \"STRING\"\n"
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
            + "  \"versionId\": {\n"
            + "    \"referenceId\": \"functionversion_k3x9q2m7p1v8w4z6\",\n"
            + "    \"type\": \"FUNCTION_VERSION\",\n"
            + "    \"appId\": \"my-billing-system\"\n"
            + "  },\n"
            + "  \"functionId\": {\n"
            + "    \"referenceId\": \"get-balance\",\n"
            + "    \"type\": \"FUNCTION\",\n"
            + "    \"appId\": \"my-billing-system\"\n"
            + "  },\n"
            + "  \"code\": \"export default async ({params}) => ({balance: 42, accountId: params.accountId})\",\n"
            + "  \"parameters\": {\n"
            + "    \"accountId\": \"STRING\"\n"
            + "  },\n"
            + "  \"createdAt\": \"2026-09-15T12:00:00Z\",\n"
            + "  \"releasedAt\": \"2026-09-15T12:00:00Z\",\n"
            + "  \"published\": true\n"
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
    public void testGetVersion() throws Exception {
        server.enqueue(new MockResponse()
            .setResponseCode(200)
            .setBody("{\"versionId\":{\"referenceId\":\"functionversion_k3x9q2m7p1v8w4z6\",\"type\":\"FUNCTION_VERSION\",\"appId\":\"my-billing-system\"},\"functionId\":{\"referenceId\":\"get-balance\",\"type\":\"FUNCTION\",\"appId\":\"my-billing-system\"},\"code\":\"export default async ({params}) => ({balance: 42, accountId: params.accountId})\",\"parameters\":{\"accountId\":\"STRING\"},\"createdAt\":\"2026-09-15T12:00:00Z\",\"releasedAt\":\"2026-09-15T12:00:00Z\",\"published\":true}"));
        FunctionVersionResponse response = client.functions().getVersion(
            "get-balance",
            "functionversion_k3x9q2m7p1v8w4z6",
            FunctionVersionGetRequest
                .builder()
                .appId("my-billing-system")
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
            + "  \"versionId\": {\n"
            + "    \"referenceId\": \"functionversion_k3x9q2m7p1v8w4z6\",\n"
            + "    \"type\": \"FUNCTION_VERSION\",\n"
            + "    \"appId\": \"my-billing-system\"\n"
            + "  },\n"
            + "  \"functionId\": {\n"
            + "    \"referenceId\": \"get-balance\",\n"
            + "    \"type\": \"FUNCTION\",\n"
            + "    \"appId\": \"my-billing-system\"\n"
            + "  },\n"
            + "  \"code\": \"export default async ({params}) => ({balance: 42, accountId: params.accountId})\",\n"
            + "  \"parameters\": {\n"
            + "    \"accountId\": \"STRING\"\n"
            + "  },\n"
            + "  \"createdAt\": \"2026-09-15T12:00:00Z\",\n"
            + "  \"releasedAt\": \"2026-09-15T12:00:00Z\",\n"
            + "  \"published\": true\n"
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
    public void testSearchVersions() throws Exception {
        server.enqueue(new MockResponse()
            .setResponseCode(200)
            .setBody("{\"versions\":[{\"versionId\":{\"referenceId\":\"functionversion_k3x9q2m7p1v8w4z6\",\"type\":\"FUNCTION_VERSION\",\"appId\":\"my-billing-system\"},\"functionId\":{\"referenceId\":\"get-balance\",\"type\":\"FUNCTION\",\"appId\":\"my-billing-system\"},\"parameters\":{\"accountId\":\"STRING\"},\"createdAt\":\"2026-09-15T12:00:00Z\",\"releasedAt\":\"2026-09-15T12:00:00Z\",\"published\":true}],\"number\":0,\"size\":20,\"totalElements\":1,\"totalPages\":1}"));
        FunctionVersionsSearchResponse response = client.functions().searchVersions(
            "get-balance",
            FunctionVersionsSearchRequest
                .builder()
                .appId("my-billing-system")
                .build()
        );
        RecordedRequest request = server.takeRequest();
        Assertions.assertNotNull(request);
        Assertions.assertEquals("POST", request.getMethod());
        // Validate request body
        String actualRequestBody = request.getBody().readUtf8();
        String expectedRequestBody = ""
            + "{\n"
            + "  \"appId\": \"my-billing-system\"\n"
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
            + "  \"versions\": [\n"
            + "    {\n"
            + "      \"versionId\": {\n"
            + "        \"referenceId\": \"functionversion_k3x9q2m7p1v8w4z6\",\n"
            + "        \"type\": \"FUNCTION_VERSION\",\n"
            + "        \"appId\": \"my-billing-system\"\n"
            + "      },\n"
            + "      \"functionId\": {\n"
            + "        \"referenceId\": \"get-balance\",\n"
            + "        \"type\": \"FUNCTION\",\n"
            + "        \"appId\": \"my-billing-system\"\n"
            + "      },\n"
            + "      \"parameters\": {\n"
            + "        \"accountId\": \"STRING\"\n"
            + "      },\n"
            + "      \"createdAt\": \"2026-09-15T12:00:00Z\",\n"
            + "      \"releasedAt\": \"2026-09-15T12:00:00Z\",\n"
            + "      \"published\": true\n"
            + "    }\n"
            + "  ],\n"
            + "  \"number\": 0,\n"
            + "  \"size\": 20,\n"
            + "  \"totalElements\": 1,\n"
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
    public void testPublish() throws Exception {
        server.enqueue(new MockResponse()
            .setResponseCode(200)
            .setBody("{\"functionId\":{\"referenceId\":\"get-balance\",\"type\":\"FUNCTION\",\"appId\":\"my-billing-system\"},\"functionType\":\"ACTION\",\"status\":\"ACTIVE\",\"publishedVersionId\":{\"referenceId\":\"functionversion_k3x9q2m7p1v8w4z6\",\"type\":\"FUNCTION_VERSION\",\"appId\":\"my-billing-system\"},\"latestVersionId\":{\"referenceId\":\"functionversion_r5t2y8u1i4o7p3a9\",\"type\":\"FUNCTION_VERSION\",\"appId\":\"my-billing-system\"},\"createdAt\":\"2026-09-01T12:00:00Z\",\"updatedAt\":\"2026-09-15T12:00:00Z\"}"));
        FunctionResponse response = client.functions().publish(
            "get-balance",
            PublishFunctionRequest
                .builder()
                .versionId(
                    EntityIdWithoutAgent
                        .builder()
                        .referenceId("functionversion_k3x9q2m7p1v8w4z6")
                        .type(EntityType.FUNCTION_VERSION)
                        .appId("my-billing-system")
                        .build()
                )
                .appId("my-billing-system")
                .build()
        );
        RecordedRequest request = server.takeRequest();
        Assertions.assertNotNull(request);
        Assertions.assertEquals("POST", request.getMethod());
        // Validate request body
        String actualRequestBody = request.getBody().readUtf8();
        String expectedRequestBody = ""
            + "{\n"
            + "  \"appId\": \"my-billing-system\",\n"
            + "  \"versionId\": {\n"
            + "    \"referenceId\": \"functionversion_k3x9q2m7p1v8w4z6\",\n"
            + "    \"type\": \"FUNCTION_VERSION\",\n"
            + "    \"appId\": \"my-billing-system\"\n"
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
            + "  \"functionId\": {\n"
            + "    \"referenceId\": \"get-balance\",\n"
            + "    \"type\": \"FUNCTION\",\n"
            + "    \"appId\": \"my-billing-system\"\n"
            + "  },\n"
            + "  \"functionType\": \"ACTION\",\n"
            + "  \"status\": \"ACTIVE\",\n"
            + "  \"publishedVersionId\": {\n"
            + "    \"referenceId\": \"functionversion_k3x9q2m7p1v8w4z6\",\n"
            + "    \"type\": \"FUNCTION_VERSION\",\n"
            + "    \"appId\": \"my-billing-system\"\n"
            + "  },\n"
            + "  \"latestVersionId\": {\n"
            + "    \"referenceId\": \"functionversion_r5t2y8u1i4o7p3a9\",\n"
            + "    \"type\": \"FUNCTION_VERSION\",\n"
            + "    \"appId\": \"my-billing-system\"\n"
            + "  },\n"
            + "  \"createdAt\": \"2026-09-01T12:00:00Z\",\n"
            + "  \"updatedAt\": \"2026-09-15T12:00:00Z\"\n"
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
    public void testExecute() throws Exception {
        server.enqueue(new MockResponse()
            .setResponseCode(200)
            .setBody("{\"status\":\"SUCCESS\",\"data\":{\"balance\":42,\"accountId\":\"acct_123\"}}"));
        ExecuteFunctionResponse response = client.functions().execute(
            "get-balance",
            ExecuteFunctionRequest
                .builder()
                .appId("my-billing-system")
                .parameters(
                    new HashMap<String, Object>() {{
                        put("accountId", "acct_123");
                    }}
                )
                .context(
                    new HashMap<String, Object>() {{
                        put("conversationId", "conversation_123");
                    }}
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
            + "  \"appId\": \"my-billing-system\",\n"
            + "  \"parameters\": {\n"
            + "    \"accountId\": \"acct_123\"\n"
            + "  },\n"
            + "  \"context\": {\n"
            + "    \"conversationId\": \"conversation_123\"\n"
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
            + "  \"status\": \"SUCCESS\",\n"
            + "  \"data\": {\n"
            + "    \"balance\": 42,\n"
            + "    \"accountId\": \"acct_123\"\n"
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
