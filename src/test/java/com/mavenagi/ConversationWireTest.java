package com.mavenagi;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.mavenagi.MavenAGI;
import com.mavenagi.core.ObjectMappers;
import com.mavenagi.resources.commons.types.AttachmentRequest;
import com.mavenagi.resources.commons.types.BotMessage;
import com.mavenagi.resources.commons.types.ConversationResponse;
import com.mavenagi.resources.commons.types.EntityIdBase;
import com.mavenagi.resources.commons.types.EntityIdWithoutAgent;
import com.mavenagi.resources.commons.types.EntityType;
import com.mavenagi.resources.commons.types.Feedback;
import com.mavenagi.resources.commons.types.FeedbackType;
import com.mavenagi.resources.commons.types.InitializeConversationResponse;
import com.mavenagi.resources.commons.types.UserConversationMessageType;
import com.mavenagi.resources.commons.types.VoiceProtocol;
import com.mavenagi.resources.conversation.requests.ConversationDeleteRequest;
import com.mavenagi.resources.conversation.requests.ConversationGetRequest;
import com.mavenagi.resources.conversation.types.ActionFormRequestParamValue;
import com.mavenagi.resources.conversation.types.AskRequest;
import com.mavenagi.resources.conversation.types.CategorizationResponse;
import com.mavenagi.resources.conversation.types.ConnectVoiceRequest;
import com.mavenagi.resources.conversation.types.ConnectVoiceResponse;
import com.mavenagi.resources.conversation.types.ConversationMessageRequest;
import com.mavenagi.resources.conversation.types.ConversationMetadata;
import com.mavenagi.resources.conversation.types.ConversationPatchRequest;
import com.mavenagi.resources.conversation.types.ConversationRequest;
import com.mavenagi.resources.conversation.types.ConversationsCursorSearchRequest;
import com.mavenagi.resources.conversation.types.ConversationsCursorSearchResponse;
import com.mavenagi.resources.conversation.types.ConversationsResponse;
import com.mavenagi.resources.conversation.types.ConversationsSearchRequest;
import com.mavenagi.resources.conversation.types.DeliverContent;
import com.mavenagi.resources.conversation.types.DeliverConversationMessageRequest;
import com.mavenagi.resources.conversation.types.DeliverMessageRequest;
import com.mavenagi.resources.conversation.types.DeliverMessageResponse;
import com.mavenagi.resources.conversation.types.FeedbackRequest;
import com.mavenagi.resources.conversation.types.SubmitActionFormRequest;
import com.mavenagi.resources.conversation.types.UpdateMetadataRequest;
import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import okhttp3.mockwebserver.MockResponse;
import okhttp3.mockwebserver.MockWebServer;
import okhttp3.mockwebserver.RecordedRequest;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

public class ConversationWireTest {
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
    public void testInitialize() throws Exception {
        server.enqueue(new MockResponse()
            .setResponseCode(200)
            .setBody("{\"conversationId\":{\"referenceId\":\"conversation-0\",\"appId\":\"myapp\",\"organizationId\":\"acme\",\"agentId\":\"support\",\"type\":\"CONVERSATION\"},\"audience\":{\"type\":\"allUsers\"},\"deleted\":false,\"open\":true,\"llmEnabled\":true,\"conversationMode\":\"TEXT\",\"analysis\":{},\"summary\":{\"actionIds\":[],\"incompleteActionIds\":[],\"matchedCharterIds\":[],\"matchedCharterNames\":[],\"matchedSegmentedCharterNames\":[],\"insertCount\":0,\"thumbsUpCount\":0,\"thumbsDownCount\":0,\"handoffCount\":0,\"userMessageCount\":0,\"botMessageCount\":0,\"humanAgents\":[],\"humanAgentsWithInserts\":[],\"users\":[],\"userIdentifiers\":[],\"involvedAppIds\":[\"myapp\"]},\"metadata\":{},\"allMetadata\":{},\"attachments\":[],\"messages\":[],\"executionMode\":\"LIVE\",\"conversationKickoffResults\":[]}"));
        InitializeConversationResponse response = client.conversation().initialize(
            ConversationRequest
                .builder()
                .conversationId(
                    EntityIdBase
                        .builder()
                        .referenceId("conversation-0")
                        .build()
                )
                .messages(
                    new ArrayList<ConversationMessageRequest>()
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
            + "  \"conversationId\": {\n"
            + "    \"referenceId\": \"conversation-0\"\n"
            + "  },\n"
            + "  \"messages\": []\n"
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
            + "  \"conversationId\": {\n"
            + "    \"referenceId\": \"conversation-0\",\n"
            + "    \"appId\": \"myapp\",\n"
            + "    \"organizationId\": \"acme\",\n"
            + "    \"agentId\": \"support\",\n"
            + "    \"type\": \"CONVERSATION\"\n"
            + "  },\n"
            + "  \"audience\": {\n"
            + "    \"type\": \"allUsers\"\n"
            + "  },\n"
            + "  \"deleted\": false,\n"
            + "  \"open\": true,\n"
            + "  \"llmEnabled\": true,\n"
            + "  \"conversationMode\": \"TEXT\",\n"
            + "  \"analysis\": {},\n"
            + "  \"summary\": {\n"
            + "    \"actionIds\": [],\n"
            + "    \"incompleteActionIds\": [],\n"
            + "    \"matchedCharterIds\": [],\n"
            + "    \"matchedCharterNames\": [],\n"
            + "    \"matchedSegmentedCharterNames\": [],\n"
            + "    \"insertCount\": 0,\n"
            + "    \"thumbsUpCount\": 0,\n"
            + "    \"thumbsDownCount\": 0,\n"
            + "    \"handoffCount\": 0,\n"
            + "    \"userMessageCount\": 0,\n"
            + "    \"botMessageCount\": 0,\n"
            + "    \"humanAgents\": [],\n"
            + "    \"humanAgentsWithInserts\": [],\n"
            + "    \"users\": [],\n"
            + "    \"userIdentifiers\": [],\n"
            + "    \"involvedAppIds\": [\n"
            + "      \"myapp\"\n"
            + "    ]\n"
            + "  },\n"
            + "  \"metadata\": {},\n"
            + "  \"allMetadata\": {},\n"
            + "  \"attachments\": [],\n"
            + "  \"messages\": [],\n"
            + "  \"executionMode\": \"LIVE\",\n"
            + "  \"conversationKickoffResults\": []\n"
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
            .setBody("{\"conversationId\":{\"referenceId\":\"conversation-0\",\"appId\":\"myapp\",\"organizationId\":\"acme\",\"agentId\":\"support\",\"type\":\"CONVERSATION\"},\"audience\":{\"type\":\"allUsers\"},\"deleted\":false,\"open\":false,\"llmEnabled\":true,\"executionMode\":\"LIVE\",\"conversationMode\":\"TEXT\",\"analysis\":{\"resolutionStatus\":\"RESOLVED\",\"sentiment\":\"POSITIVE\",\"resolvedByMaven\":true},\"summary\":{\"actionIds\":[],\"incompleteActionIds\":[],\"matchedCharterIds\":[],\"matchedCharterNames\":[],\"matchedSegmentedCharterNames\":[],\"insertCount\":0,\"thumbsUpCount\":0,\"thumbsDownCount\":0,\"handoffCount\":0,\"userMessageCount\":1,\"botMessageCount\":1,\"humanAgents\":[],\"humanAgentsWithInserts\":[],\"users\":[],\"userIdentifiers\":[],\"involvedAppIds\":[\"myapp\"]},\"metadata\":{},\"allMetadata\":{},\"attachments\":[],\"messages\":[{\"type\":\"user\",\"userMessageType\":\"USER\",\"conversationMessageId\":{\"referenceId\":\"message-0\",\"appId\":\"myapp\",\"organizationId\":\"acme\",\"agentId\":\"support\",\"type\":\"CONVERSATION_MESSAGE\"},\"status\":\"UNKNOWN\",\"userId\":{\"referenceId\":\"user-0\"},\"text\":\"How do I reset my password?\",\"attachments\":[{\"url\":\"https://example.com/attachment-0\",\"type\":\"image/png\",\"status\":\"ACCEPTED\",\"sizeBytes\":1234}]},{\"type\":\"bot\",\"botMessageType\":\"BOT_RESPONSE\",\"conversationMessageId\":{\"referenceId\":\"message-1\",\"appId\":\"myapp\",\"organizationId\":\"acme\",\"agentId\":\"support\",\"type\":\"CONVERSATION_MESSAGE\"},\"status\":\"SENT\",\"responses\":[{\"type\":\"text\",\"text\":\"Hi! Go to acme.com/reset-password\"}],\"metadata\":{\"followupQuestions\":[\"What if I did not get the reset email?\"],\"sources\":[]}}]}"));
        ConversationResponse response = client.conversation().patch(
            "conversation-0",
            ConversationPatchRequest
                .builder()
                .llmEnabled(true)
                .build()
        );
        RecordedRequest request = server.takeRequest();
        Assertions.assertNotNull(request);
        Assertions.assertEquals("PATCH", request.getMethod());
        // Validate request body
        String actualRequestBody = request.getBody().readUtf8();
        String expectedRequestBody = ""
            + "{\n"
            + "  \"llmEnabled\": true\n"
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
            + "  \"conversationId\": {\n"
            + "    \"referenceId\": \"conversation-0\",\n"
            + "    \"appId\": \"myapp\",\n"
            + "    \"organizationId\": \"acme\",\n"
            + "    \"agentId\": \"support\",\n"
            + "    \"type\": \"CONVERSATION\"\n"
            + "  },\n"
            + "  \"audience\": {\n"
            + "    \"type\": \"allUsers\"\n"
            + "  },\n"
            + "  \"deleted\": false,\n"
            + "  \"open\": false,\n"
            + "  \"llmEnabled\": true,\n"
            + "  \"executionMode\": \"LIVE\",\n"
            + "  \"conversationMode\": \"TEXT\",\n"
            + "  \"analysis\": {\n"
            + "    \"resolutionStatus\": \"RESOLVED\",\n"
            + "    \"sentiment\": \"POSITIVE\",\n"
            + "    \"resolvedByMaven\": true\n"
            + "  },\n"
            + "  \"summary\": {\n"
            + "    \"actionIds\": [],\n"
            + "    \"incompleteActionIds\": [],\n"
            + "    \"matchedCharterIds\": [],\n"
            + "    \"matchedCharterNames\": [],\n"
            + "    \"matchedSegmentedCharterNames\": [],\n"
            + "    \"insertCount\": 0,\n"
            + "    \"thumbsUpCount\": 0,\n"
            + "    \"thumbsDownCount\": 0,\n"
            + "    \"handoffCount\": 0,\n"
            + "    \"userMessageCount\": 1,\n"
            + "    \"botMessageCount\": 1,\n"
            + "    \"humanAgents\": [],\n"
            + "    \"humanAgentsWithInserts\": [],\n"
            + "    \"users\": [],\n"
            + "    \"userIdentifiers\": [],\n"
            + "    \"involvedAppIds\": [\n"
            + "      \"myapp\"\n"
            + "    ]\n"
            + "  },\n"
            + "  \"metadata\": {},\n"
            + "  \"allMetadata\": {},\n"
            + "  \"attachments\": [],\n"
            + "  \"messages\": [\n"
            + "    {\n"
            + "      \"type\": \"user\",\n"
            + "      \"userMessageType\": \"USER\",\n"
            + "      \"conversationMessageId\": {\n"
            + "        \"referenceId\": \"message-0\",\n"
            + "        \"appId\": \"myapp\",\n"
            + "        \"organizationId\": \"acme\",\n"
            + "        \"agentId\": \"support\",\n"
            + "        \"type\": \"CONVERSATION_MESSAGE\"\n"
            + "      },\n"
            + "      \"status\": \"UNKNOWN\",\n"
            + "      \"userId\": {\n"
            + "        \"referenceId\": \"user-0\"\n"
            + "      },\n"
            + "      \"text\": \"How do I reset my password?\",\n"
            + "      \"attachments\": [\n"
            + "        {\n"
            + "          \"url\": \"https://example.com/attachment-0\",\n"
            + "          \"type\": \"image/png\",\n"
            + "          \"status\": \"ACCEPTED\",\n"
            + "          \"sizeBytes\": 1234\n"
            + "        }\n"
            + "      ]\n"
            + "    },\n"
            + "    {\n"
            + "      \"type\": \"bot\",\n"
            + "      \"botMessageType\": \"BOT_RESPONSE\",\n"
            + "      \"conversationMessageId\": {\n"
            + "        \"referenceId\": \"message-1\",\n"
            + "        \"appId\": \"myapp\",\n"
            + "        \"organizationId\": \"acme\",\n"
            + "        \"agentId\": \"support\",\n"
            + "        \"type\": \"CONVERSATION_MESSAGE\"\n"
            + "      },\n"
            + "      \"status\": \"SENT\",\n"
            + "      \"responses\": [\n"
            + "        {\n"
            + "          \"type\": \"text\",\n"
            + "          \"text\": \"Hi! Go to acme.com/reset-password\"\n"
            + "        }\n"
            + "      ],\n"
            + "      \"metadata\": {\n"
            + "        \"followupQuestions\": [\n"
            + "          \"What if I did not get the reset email?\"\n"
            + "        ],\n"
            + "        \"sources\": []\n"
            + "      }\n"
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
            .setBody("{\"messages\":[{\"type\":\"user\",\"conversationMessageId\":{\"organizationId\":\"organizationId\",\"agentId\":\"agentId\",\"type\":\"AGENT\",\"appId\":\"appId\",\"referenceId\":\"x\"},\"language\":\"language\",\"attachments\":[{\"url\":\"url\",\"sizeBytes\":1000000,\"status\":\"PENDING\",\"type\":\"type\",\"name\":\"name\"},{\"url\":\"url\",\"sizeBytes\":1000000,\"status\":\"PENDING\",\"type\":\"type\",\"name\":\"name\"}],\"agentUserId\":\"agentUserId\",\"userDisplayName\":\"userDisplayName\",\"status\":\"SENDING\",\"createdBy\":{\"mavenUserId\":{\"level\":\"AGENT\",\"organizationId\":\"organizationId\",\"agentId\":\"agentId\",\"type\":\"AGENT\",\"appId\":\"appId\",\"referenceId\":\"x\"},\"name\":\"name\",\"actingAppId\":\"actingAppId\"},\"updatedBy\":{\"mavenUserId\":{\"level\":\"AGENT\",\"organizationId\":\"organizationId\",\"agentId\":\"agentId\",\"type\":\"AGENT\",\"appId\":\"appId\",\"referenceId\":\"x\"},\"name\":\"name\",\"actingAppId\":\"actingAppId\"},\"responseState\":\"NOT_ASKED\",\"timezone\":\"timezone\",\"logic\":{\"piiRedactions\":[{\"category\":\"Name\",\"startIndex\":1,\"endIndex\":1},{\"category\":\"Name\",\"startIndex\":1,\"endIndex\":1}]},\"userId\":{\"referenceId\":\"x\"},\"text\":\"text\",\"userMessageType\":\"USER\",\"createdAt\":\"2024-01-15T09:30:00Z\",\"updatedAt\":\"2024-01-15T09:30:00Z\",\"appMetadata\":{\"appMetadata\":\"appMetadata\"}},{\"type\":\"user\",\"conversationMessageId\":{\"organizationId\":\"organizationId\",\"agentId\":\"agentId\",\"type\":\"AGENT\",\"appId\":\"appId\",\"referenceId\":\"x\"},\"language\":\"language\",\"attachments\":[{\"url\":\"url\",\"sizeBytes\":1000000,\"status\":\"PENDING\",\"type\":\"type\",\"name\":\"name\"},{\"url\":\"url\",\"sizeBytes\":1000000,\"status\":\"PENDING\",\"type\":\"type\",\"name\":\"name\"}],\"agentUserId\":\"agentUserId\",\"userDisplayName\":\"userDisplayName\",\"status\":\"SENDING\",\"createdBy\":{\"mavenUserId\":{\"level\":\"AGENT\",\"organizationId\":\"organizationId\",\"agentId\":\"agentId\",\"type\":\"AGENT\",\"appId\":\"appId\",\"referenceId\":\"x\"},\"name\":\"name\",\"actingAppId\":\"actingAppId\"},\"updatedBy\":{\"mavenUserId\":{\"level\":\"AGENT\",\"organizationId\":\"organizationId\",\"agentId\":\"agentId\",\"type\":\"AGENT\",\"appId\":\"appId\",\"referenceId\":\"x\"},\"name\":\"name\",\"actingAppId\":\"actingAppId\"},\"responseState\":\"NOT_ASKED\",\"timezone\":\"timezone\",\"logic\":{\"piiRedactions\":[{\"category\":\"Name\",\"startIndex\":1,\"endIndex\":1},{\"category\":\"Name\",\"startIndex\":1,\"endIndex\":1}]},\"userId\":{\"referenceId\":\"x\"},\"text\":\"text\",\"userMessageType\":\"USER\",\"createdAt\":\"2024-01-15T09:30:00Z\",\"updatedAt\":\"2024-01-15T09:30:00Z\",\"appMetadata\":{\"appMetadata\":\"appMetadata\"}}],\"attachments\":[{\"url\":\"url\",\"sizeBytes\":1000000,\"status\":\"PENDING\",\"type\":\"type\",\"name\":\"name\"},{\"url\":\"url\",\"sizeBytes\":1000000,\"status\":\"PENDING\",\"type\":\"type\",\"name\":\"name\"}],\"audience\":{\"type\":\"allUsers\"},\"responseConfig\":{\"capabilities\":[\"MARKDOWN\",\"MARKDOWN\"],\"isCopilot\":true,\"responseLength\":\"SHORT\",\"preferredLanguage\":\"preferredLanguage\",\"contextFilter\":{\"scopeType\":\"byEntities\",\"entities\":[{\"entityId\":{\"organizationId\":\"organizationId\",\"agentId\":\"agentId\",\"type\":\"AGENT\",\"appId\":\"appId\",\"referenceId\":\"x\"},\"scopeEntityId\":{\"organizationId\":\"organizationId\",\"agentId\":\"agentId\",\"type\":\"AGENT\",\"appId\":\"appId\",\"referenceId\":\"x\"}}]}},\"subject\":\"subject\",\"url\":\"url\",\"createdAt\":\"2024-01-15T09:30:00Z\",\"updatedAt\":\"2024-01-15T09:30:00Z\",\"createdBy\":{\"mavenUserId\":{\"level\":\"AGENT\",\"organizationId\":\"organizationId\",\"agentId\":\"agentId\",\"type\":\"AGENT\",\"appId\":\"appId\",\"referenceId\":\"x\"},\"name\":\"name\",\"actingAppId\":\"actingAppId\"},\"updatedBy\":{\"mavenUserId\":{\"level\":\"AGENT\",\"organizationId\":\"organizationId\",\"agentId\":\"agentId\",\"type\":\"AGENT\",\"appId\":\"appId\",\"referenceId\":\"x\"},\"name\":\"name\",\"actingAppId\":\"actingAppId\"},\"tags\":[\"tags\"],\"metadata\":{\"metadata\":\"metadata\"},\"allMetadata\":{\"allMetadata\":{\"allMetadata\":\"allMetadata\"}},\"conversationId\":{\"organizationId\":\"organizationId\",\"agentId\":\"agentId\",\"type\":\"AGENT\",\"appId\":\"appId\",\"referenceId\":\"x\"},\"analysis\":{\"userRequest\":\"userRequest\",\"agentResponse\":\"agentResponse\",\"resolutionStatus\":\"UNKNOWN\",\"category\":\"category\",\"sentiment\":\"POSITIVE\",\"quality\":\"GOOD\",\"qualityReason\":\"MISSING_KNOWLEDGE\",\"resolvedByMaven\":true,\"primaryLanguage\":\"primaryLanguage\",\"predictedNps\":1.1,\"csat\":1.1,\"intelligentFieldValues\":[{\"fieldId\":{\"organizationId\":\"organizationId\",\"agentId\":\"agentId\",\"type\":\"AGENT\",\"appId\":\"appId\",\"referenceId\":\"x\"},\"name\":\"name\",\"entityId\":{\"organizationId\":\"organizationId\",\"agentId\":\"agentId\",\"type\":\"AGENT\",\"appId\":\"appId\",\"referenceId\":\"x\"},\"value\":{\"key\":\"value\"},\"confidence\":1.1,\"rationale\":\"rationale\",\"createdAt\":\"2024-01-15T09:30:00Z\",\"createdBy\":{\"mavenUserId\":{\"level\":\"AGENT\",\"organizationId\":\"organizationId\",\"agentId\":\"agentId\",\"type\":\"AGENT\",\"appId\":\"appId\",\"referenceId\":\"x\"},\"name\":\"name\",\"actingAppId\":\"actingAppId\"}},{\"fieldId\":{\"organizationId\":\"organizationId\",\"agentId\":\"agentId\",\"type\":\"AGENT\",\"appId\":\"appId\",\"referenceId\":\"x\"},\"name\":\"name\",\"entityId\":{\"organizationId\":\"organizationId\",\"agentId\":\"agentId\",\"type\":\"AGENT\",\"appId\":\"appId\",\"referenceId\":\"x\"},\"value\":{\"key\":\"value\"},\"confidence\":1.1,\"rationale\":\"rationale\",\"createdAt\":\"2024-01-15T09:30:00Z\",\"createdBy\":{\"mavenUserId\":{\"level\":\"AGENT\",\"organizationId\":\"organizationId\",\"agentId\":\"agentId\",\"type\":\"AGENT\",\"appId\":\"appId\",\"referenceId\":\"x\"},\"name\":\"name\",\"actingAppId\":\"actingAppId\"}}]},\"summary\":{\"actionIds\":[{\"type\":\"AGENT\",\"appId\":\"appId\",\"referenceId\":\"x\"},{\"type\":\"AGENT\",\"appId\":\"appId\",\"referenceId\":\"x\"}],\"incompleteActionIds\":[{\"type\":\"AGENT\",\"appId\":\"appId\",\"referenceId\":\"x\"},{\"type\":\"AGENT\",\"appId\":\"appId\",\"referenceId\":\"x\"}],\"matchedCharterIds\":[{\"type\":\"AGENT\",\"appId\":\"appId\",\"referenceId\":\"x\"},{\"type\":\"AGENT\",\"appId\":\"appId\",\"referenceId\":\"x\"}],\"matchedCharterNames\":[\"matchedCharterNames\",\"matchedCharterNames\"],\"matchedSegmentedCharterNames\":[\"matchedSegmentedCharterNames\",\"matchedSegmentedCharterNames\"],\"insertCount\":1,\"thumbsUpCount\":1,\"thumbsDownCount\":1,\"handoffCount\":1,\"userMessageCount\":1,\"botMessageCount\":1,\"csat\":1.1,\"handleTime\":1000000,\"humanAgentResponseDelay\":1000000,\"humanAgents\":[\"humanAgents\",\"humanAgents\"],\"humanAgentsWithInserts\":[\"humanAgentsWithInserts\",\"humanAgentsWithInserts\"],\"users\":[\"users\",\"users\"],\"userIdentifiers\":[\"userIdentifiers\",\"userIdentifiers\"],\"lastUserMessage\":\"lastUserMessage\",\"lastBotMessage\":\"lastBotMessage\",\"involvedAppIds\":[\"involvedAppIds\"]},\"deleted\":true,\"open\":true,\"llmEnabled\":true,\"simulationContext\":{\"additionalPromptText\":\"additionalPromptText\",\"persona\":\"CASUAL_BUDDY\",\"availableKnowledgeBases\":[{\"organizationId\":\"organizationId\",\"agentId\":\"agentId\",\"type\":\"AGENT\",\"appId\":\"appId\",\"referenceId\":\"x\"}],\"variantId\":{\"type\":\"AGENT\",\"appId\":\"appId\",\"referenceId\":\"x\"},\"evaluateWithCharters\":true,\"actionMocks\":[{\"actionId\":{\"type\":\"AGENT\",\"appId\":\"appId\",\"referenceId\":\"x\"},\"behavior\":{\"type\":\"fixedResponse\",\"effects\":{\"conversationMetadata\":{},\"userData\":{}},\"response\":\"response\",\"data\":{\"data\":{\"key\":\"value\"}},\"status\":\"SUCCESS\",\"errorMessage\":\"errorMessage\"}},{\"actionId\":{\"type\":\"AGENT\",\"appId\":\"appId\",\"referenceId\":\"x\"},\"behavior\":{\"type\":\"fixedResponse\",\"effects\":{\"conversationMetadata\":{},\"userData\":{}},\"response\":\"response\",\"data\":{\"data\":{\"key\":\"value\"}},\"status\":\"SUCCESS\",\"errorMessage\":\"errorMessage\"}}],\"defaultActionBehavior\":{\"type\":\"fixedResponse\",\"effects\":{\"conversationMetadata\":{\"conversationMetadata\":\"conversationMetadata\"},\"userData\":{\"data\":{}}},\"response\":\"response\",\"data\":{\"data\":{\"key\":\"value\"}},\"status\":\"SUCCESS\",\"errorMessage\":\"errorMessage\"}},\"executionMode\":\"LIVE\",\"relatedEntities\":{\"SPAWN_FROM\":[{\"organizationId\":\"organizationId\",\"agentId\":\"agentId\",\"type\":\"AGENT\",\"appId\":\"appId\",\"referenceId\":\"x\"},{\"organizationId\":\"organizationId\",\"agentId\":\"agentId\",\"type\":\"AGENT\",\"appId\":\"appId\",\"referenceId\":\"x\"}]},\"conversationMode\":\"VOICE\",\"variantId\":{\"organizationId\":\"organizationId\",\"agentId\":\"agentId\",\"type\":\"AGENT\",\"appId\":\"appId\",\"referenceId\":\"x\"}}"));
        ConversationResponse response = client.conversation().get(
            "conversationId",
            ConversationGetRequest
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
            + "  \"messages\": [\n"
            + "    {\n"
            + "      \"type\": \"user\",\n"
            + "      \"conversationMessageId\": {\n"
            + "        \"organizationId\": \"organizationId\",\n"
            + "        \"agentId\": \"agentId\",\n"
            + "        \"type\": \"AGENT\",\n"
            + "        \"appId\": \"appId\",\n"
            + "        \"referenceId\": \"x\"\n"
            + "      },\n"
            + "      \"language\": \"language\",\n"
            + "      \"attachments\": [\n"
            + "        {\n"
            + "          \"url\": \"url\",\n"
            + "          \"sizeBytes\": 1000000,\n"
            + "          \"status\": \"PENDING\",\n"
            + "          \"type\": \"type\",\n"
            + "          \"name\": \"name\"\n"
            + "        },\n"
            + "        {\n"
            + "          \"url\": \"url\",\n"
            + "          \"sizeBytes\": 1000000,\n"
            + "          \"status\": \"PENDING\",\n"
            + "          \"type\": \"type\",\n"
            + "          \"name\": \"name\"\n"
            + "        }\n"
            + "      ],\n"
            + "      \"agentUserId\": \"agentUserId\",\n"
            + "      \"userDisplayName\": \"userDisplayName\",\n"
            + "      \"status\": \"SENDING\",\n"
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
            + "      },\n"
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
            + "      },\n"
            + "      \"responseState\": \"NOT_ASKED\",\n"
            + "      \"timezone\": \"timezone\",\n"
            + "      \"logic\": {\n"
            + "        \"piiRedactions\": [\n"
            + "          {\n"
            + "            \"category\": \"Name\",\n"
            + "            \"startIndex\": 1,\n"
            + "            \"endIndex\": 1\n"
            + "          },\n"
            + "          {\n"
            + "            \"category\": \"Name\",\n"
            + "            \"startIndex\": 1,\n"
            + "            \"endIndex\": 1\n"
            + "          }\n"
            + "        ]\n"
            + "      },\n"
            + "      \"userId\": {\n"
            + "        \"referenceId\": \"x\"\n"
            + "      },\n"
            + "      \"text\": \"text\",\n"
            + "      \"userMessageType\": \"USER\",\n"
            + "      \"createdAt\": \"2024-01-15T09:30:00Z\",\n"
            + "      \"updatedAt\": \"2024-01-15T09:30:00Z\",\n"
            + "      \"appMetadata\": {\n"
            + "        \"appMetadata\": \"appMetadata\"\n"
            + "      }\n"
            + "    },\n"
            + "    {\n"
            + "      \"type\": \"user\",\n"
            + "      \"conversationMessageId\": {\n"
            + "        \"organizationId\": \"organizationId\",\n"
            + "        \"agentId\": \"agentId\",\n"
            + "        \"type\": \"AGENT\",\n"
            + "        \"appId\": \"appId\",\n"
            + "        \"referenceId\": \"x\"\n"
            + "      },\n"
            + "      \"language\": \"language\",\n"
            + "      \"attachments\": [\n"
            + "        {\n"
            + "          \"url\": \"url\",\n"
            + "          \"sizeBytes\": 1000000,\n"
            + "          \"status\": \"PENDING\",\n"
            + "          \"type\": \"type\",\n"
            + "          \"name\": \"name\"\n"
            + "        },\n"
            + "        {\n"
            + "          \"url\": \"url\",\n"
            + "          \"sizeBytes\": 1000000,\n"
            + "          \"status\": \"PENDING\",\n"
            + "          \"type\": \"type\",\n"
            + "          \"name\": \"name\"\n"
            + "        }\n"
            + "      ],\n"
            + "      \"agentUserId\": \"agentUserId\",\n"
            + "      \"userDisplayName\": \"userDisplayName\",\n"
            + "      \"status\": \"SENDING\",\n"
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
            + "      },\n"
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
            + "      },\n"
            + "      \"responseState\": \"NOT_ASKED\",\n"
            + "      \"timezone\": \"timezone\",\n"
            + "      \"logic\": {\n"
            + "        \"piiRedactions\": [\n"
            + "          {\n"
            + "            \"category\": \"Name\",\n"
            + "            \"startIndex\": 1,\n"
            + "            \"endIndex\": 1\n"
            + "          },\n"
            + "          {\n"
            + "            \"category\": \"Name\",\n"
            + "            \"startIndex\": 1,\n"
            + "            \"endIndex\": 1\n"
            + "          }\n"
            + "        ]\n"
            + "      },\n"
            + "      \"userId\": {\n"
            + "        \"referenceId\": \"x\"\n"
            + "      },\n"
            + "      \"text\": \"text\",\n"
            + "      \"userMessageType\": \"USER\",\n"
            + "      \"createdAt\": \"2024-01-15T09:30:00Z\",\n"
            + "      \"updatedAt\": \"2024-01-15T09:30:00Z\",\n"
            + "      \"appMetadata\": {\n"
            + "        \"appMetadata\": \"appMetadata\"\n"
            + "      }\n"
            + "    }\n"
            + "  ],\n"
            + "  \"attachments\": [\n"
            + "    {\n"
            + "      \"url\": \"url\",\n"
            + "      \"sizeBytes\": 1000000,\n"
            + "      \"status\": \"PENDING\",\n"
            + "      \"type\": \"type\",\n"
            + "      \"name\": \"name\"\n"
            + "    },\n"
            + "    {\n"
            + "      \"url\": \"url\",\n"
            + "      \"sizeBytes\": 1000000,\n"
            + "      \"status\": \"PENDING\",\n"
            + "      \"type\": \"type\",\n"
            + "      \"name\": \"name\"\n"
            + "    }\n"
            + "  ],\n"
            + "  \"audience\": {\n"
            + "    \"type\": \"allUsers\"\n"
            + "  },\n"
            + "  \"responseConfig\": {\n"
            + "    \"capabilities\": [\n"
            + "      \"MARKDOWN\",\n"
            + "      \"MARKDOWN\"\n"
            + "    ],\n"
            + "    \"isCopilot\": true,\n"
            + "    \"responseLength\": \"SHORT\",\n"
            + "    \"preferredLanguage\": \"preferredLanguage\",\n"
            + "    \"contextFilter\": {\n"
            + "      \"scopeType\": \"byEntities\",\n"
            + "      \"entities\": [\n"
            + "        {\n"
            + "          \"entityId\": {\n"
            + "            \"organizationId\": \"organizationId\",\n"
            + "            \"agentId\": \"agentId\",\n"
            + "            \"type\": \"AGENT\",\n"
            + "            \"appId\": \"appId\",\n"
            + "            \"referenceId\": \"x\"\n"
            + "          },\n"
            + "          \"scopeEntityId\": {\n"
            + "            \"organizationId\": \"organizationId\",\n"
            + "            \"agentId\": \"agentId\",\n"
            + "            \"type\": \"AGENT\",\n"
            + "            \"appId\": \"appId\",\n"
            + "            \"referenceId\": \"x\"\n"
            + "          }\n"
            + "        }\n"
            + "      ]\n"
            + "    }\n"
            + "  },\n"
            + "  \"subject\": \"subject\",\n"
            + "  \"url\": \"url\",\n"
            + "  \"createdAt\": \"2024-01-15T09:30:00Z\",\n"
            + "  \"updatedAt\": \"2024-01-15T09:30:00Z\",\n"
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
            + "  },\n"
            + "  \"tags\": [\n"
            + "    \"tags\"\n"
            + "  ],\n"
            + "  \"metadata\": {\n"
            + "    \"metadata\": \"metadata\"\n"
            + "  },\n"
            + "  \"allMetadata\": {\n"
            + "    \"allMetadata\": {\n"
            + "      \"allMetadata\": \"allMetadata\"\n"
            + "    }\n"
            + "  },\n"
            + "  \"conversationId\": {\n"
            + "    \"organizationId\": \"organizationId\",\n"
            + "    \"agentId\": \"agentId\",\n"
            + "    \"type\": \"AGENT\",\n"
            + "    \"appId\": \"appId\",\n"
            + "    \"referenceId\": \"x\"\n"
            + "  },\n"
            + "  \"analysis\": {\n"
            + "    \"userRequest\": \"userRequest\",\n"
            + "    \"agentResponse\": \"agentResponse\",\n"
            + "    \"resolutionStatus\": \"UNKNOWN\",\n"
            + "    \"category\": \"category\",\n"
            + "    \"sentiment\": \"POSITIVE\",\n"
            + "    \"quality\": \"GOOD\",\n"
            + "    \"qualityReason\": \"MISSING_KNOWLEDGE\",\n"
            + "    \"resolvedByMaven\": true,\n"
            + "    \"primaryLanguage\": \"primaryLanguage\",\n"
            + "    \"predictedNps\": 1.1,\n"
            + "    \"csat\": 1.1,\n"
            + "    \"intelligentFieldValues\": [\n"
            + "      {\n"
            + "        \"fieldId\": {\n"
            + "          \"organizationId\": \"organizationId\",\n"
            + "          \"agentId\": \"agentId\",\n"
            + "          \"type\": \"AGENT\",\n"
            + "          \"appId\": \"appId\",\n"
            + "          \"referenceId\": \"x\"\n"
            + "        },\n"
            + "        \"name\": \"name\",\n"
            + "        \"entityId\": {\n"
            + "          \"organizationId\": \"organizationId\",\n"
            + "          \"agentId\": \"agentId\",\n"
            + "          \"type\": \"AGENT\",\n"
            + "          \"appId\": \"appId\",\n"
            + "          \"referenceId\": \"x\"\n"
            + "        },\n"
            + "        \"value\": {\n"
            + "          \"key\": \"value\"\n"
            + "        },\n"
            + "        \"confidence\": 1.1,\n"
            + "        \"rationale\": \"rationale\",\n"
            + "        \"createdAt\": \"2024-01-15T09:30:00Z\",\n"
            + "        \"createdBy\": {\n"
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
            + "      },\n"
            + "      {\n"
            + "        \"fieldId\": {\n"
            + "          \"organizationId\": \"organizationId\",\n"
            + "          \"agentId\": \"agentId\",\n"
            + "          \"type\": \"AGENT\",\n"
            + "          \"appId\": \"appId\",\n"
            + "          \"referenceId\": \"x\"\n"
            + "        },\n"
            + "        \"name\": \"name\",\n"
            + "        \"entityId\": {\n"
            + "          \"organizationId\": \"organizationId\",\n"
            + "          \"agentId\": \"agentId\",\n"
            + "          \"type\": \"AGENT\",\n"
            + "          \"appId\": \"appId\",\n"
            + "          \"referenceId\": \"x\"\n"
            + "        },\n"
            + "        \"value\": {\n"
            + "          \"key\": \"value\"\n"
            + "        },\n"
            + "        \"confidence\": 1.1,\n"
            + "        \"rationale\": \"rationale\",\n"
            + "        \"createdAt\": \"2024-01-15T09:30:00Z\",\n"
            + "        \"createdBy\": {\n"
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
            + "    ]\n"
            + "  },\n"
            + "  \"summary\": {\n"
            + "    \"actionIds\": [\n"
            + "      {\n"
            + "        \"type\": \"AGENT\",\n"
            + "        \"appId\": \"appId\",\n"
            + "        \"referenceId\": \"x\"\n"
            + "      },\n"
            + "      {\n"
            + "        \"type\": \"AGENT\",\n"
            + "        \"appId\": \"appId\",\n"
            + "        \"referenceId\": \"x\"\n"
            + "      }\n"
            + "    ],\n"
            + "    \"incompleteActionIds\": [\n"
            + "      {\n"
            + "        \"type\": \"AGENT\",\n"
            + "        \"appId\": \"appId\",\n"
            + "        \"referenceId\": \"x\"\n"
            + "      },\n"
            + "      {\n"
            + "        \"type\": \"AGENT\",\n"
            + "        \"appId\": \"appId\",\n"
            + "        \"referenceId\": \"x\"\n"
            + "      }\n"
            + "    ],\n"
            + "    \"matchedCharterIds\": [\n"
            + "      {\n"
            + "        \"type\": \"AGENT\",\n"
            + "        \"appId\": \"appId\",\n"
            + "        \"referenceId\": \"x\"\n"
            + "      },\n"
            + "      {\n"
            + "        \"type\": \"AGENT\",\n"
            + "        \"appId\": \"appId\",\n"
            + "        \"referenceId\": \"x\"\n"
            + "      }\n"
            + "    ],\n"
            + "    \"matchedCharterNames\": [\n"
            + "      \"matchedCharterNames\",\n"
            + "      \"matchedCharterNames\"\n"
            + "    ],\n"
            + "    \"matchedSegmentedCharterNames\": [\n"
            + "      \"matchedSegmentedCharterNames\",\n"
            + "      \"matchedSegmentedCharterNames\"\n"
            + "    ],\n"
            + "    \"insertCount\": 1,\n"
            + "    \"thumbsUpCount\": 1,\n"
            + "    \"thumbsDownCount\": 1,\n"
            + "    \"handoffCount\": 1,\n"
            + "    \"userMessageCount\": 1,\n"
            + "    \"botMessageCount\": 1,\n"
            + "    \"csat\": 1.1,\n"
            + "    \"handleTime\": 1000000,\n"
            + "    \"humanAgentResponseDelay\": 1000000,\n"
            + "    \"humanAgents\": [\n"
            + "      \"humanAgents\",\n"
            + "      \"humanAgents\"\n"
            + "    ],\n"
            + "    \"humanAgentsWithInserts\": [\n"
            + "      \"humanAgentsWithInserts\",\n"
            + "      \"humanAgentsWithInserts\"\n"
            + "    ],\n"
            + "    \"users\": [\n"
            + "      \"users\",\n"
            + "      \"users\"\n"
            + "    ],\n"
            + "    \"userIdentifiers\": [\n"
            + "      \"userIdentifiers\",\n"
            + "      \"userIdentifiers\"\n"
            + "    ],\n"
            + "    \"lastUserMessage\": \"lastUserMessage\",\n"
            + "    \"lastBotMessage\": \"lastBotMessage\",\n"
            + "    \"involvedAppIds\": [\n"
            + "      \"involvedAppIds\"\n"
            + "    ]\n"
            + "  },\n"
            + "  \"deleted\": true,\n"
            + "  \"open\": true,\n"
            + "  \"llmEnabled\": true,\n"
            + "  \"simulationContext\": {\n"
            + "    \"additionalPromptText\": \"additionalPromptText\",\n"
            + "    \"persona\": \"CASUAL_BUDDY\",\n"
            + "    \"availableKnowledgeBases\": [\n"
            + "      {\n"
            + "        \"organizationId\": \"organizationId\",\n"
            + "        \"agentId\": \"agentId\",\n"
            + "        \"type\": \"AGENT\",\n"
            + "        \"appId\": \"appId\",\n"
            + "        \"referenceId\": \"x\"\n"
            + "      }\n"
            + "    ],\n"
            + "    \"variantId\": {\n"
            + "      \"type\": \"AGENT\",\n"
            + "      \"appId\": \"appId\",\n"
            + "      \"referenceId\": \"x\"\n"
            + "    },\n"
            + "    \"evaluateWithCharters\": true,\n"
            + "    \"actionMocks\": [\n"
            + "      {\n"
            + "        \"actionId\": {\n"
            + "          \"type\": \"AGENT\",\n"
            + "          \"appId\": \"appId\",\n"
            + "          \"referenceId\": \"x\"\n"
            + "        },\n"
            + "        \"behavior\": {\n"
            + "          \"type\": \"fixedResponse\",\n"
            + "          \"effects\": {\n"
            + "            \"conversationMetadata\": {},\n"
            + "            \"userData\": {}\n"
            + "          },\n"
            + "          \"response\": \"response\",\n"
            + "          \"data\": {\n"
            + "            \"data\": {\n"
            + "              \"key\": \"value\"\n"
            + "            }\n"
            + "          },\n"
            + "          \"status\": \"SUCCESS\",\n"
            + "          \"errorMessage\": \"errorMessage\"\n"
            + "        }\n"
            + "      },\n"
            + "      {\n"
            + "        \"actionId\": {\n"
            + "          \"type\": \"AGENT\",\n"
            + "          \"appId\": \"appId\",\n"
            + "          \"referenceId\": \"x\"\n"
            + "        },\n"
            + "        \"behavior\": {\n"
            + "          \"type\": \"fixedResponse\",\n"
            + "          \"effects\": {\n"
            + "            \"conversationMetadata\": {},\n"
            + "            \"userData\": {}\n"
            + "          },\n"
            + "          \"response\": \"response\",\n"
            + "          \"data\": {\n"
            + "            \"data\": {\n"
            + "              \"key\": \"value\"\n"
            + "            }\n"
            + "          },\n"
            + "          \"status\": \"SUCCESS\",\n"
            + "          \"errorMessage\": \"errorMessage\"\n"
            + "        }\n"
            + "      }\n"
            + "    ],\n"
            + "    \"defaultActionBehavior\": {\n"
            + "      \"type\": \"fixedResponse\",\n"
            + "      \"effects\": {\n"
            + "        \"conversationMetadata\": {\n"
            + "          \"conversationMetadata\": \"conversationMetadata\"\n"
            + "        },\n"
            + "        \"userData\": {\n"
            + "          \"data\": {}\n"
            + "        }\n"
            + "      },\n"
            + "      \"response\": \"response\",\n"
            + "      \"data\": {\n"
            + "        \"data\": {\n"
            + "          \"key\": \"value\"\n"
            + "        }\n"
            + "      },\n"
            + "      \"status\": \"SUCCESS\",\n"
            + "      \"errorMessage\": \"errorMessage\"\n"
            + "    }\n"
            + "  },\n"
            + "  \"executionMode\": \"LIVE\",\n"
            + "  \"relatedEntities\": {\n"
            + "    \"SPAWN_FROM\": [\n"
            + "      {\n"
            + "        \"organizationId\": \"organizationId\",\n"
            + "        \"agentId\": \"agentId\",\n"
            + "        \"type\": \"AGENT\",\n"
            + "        \"appId\": \"appId\",\n"
            + "        \"referenceId\": \"x\"\n"
            + "      },\n"
            + "      {\n"
            + "        \"organizationId\": \"organizationId\",\n"
            + "        \"agentId\": \"agentId\",\n"
            + "        \"type\": \"AGENT\",\n"
            + "        \"appId\": \"appId\",\n"
            + "        \"referenceId\": \"x\"\n"
            + "      }\n"
            + "    ]\n"
            + "  },\n"
            + "  \"conversationMode\": \"VOICE\",\n"
            + "  \"variantId\": {\n"
            + "    \"organizationId\": \"organizationId\",\n"
            + "    \"agentId\": \"agentId\",\n"
            + "    \"type\": \"AGENT\",\n"
            + "    \"appId\": \"appId\",\n"
            + "    \"referenceId\": \"x\"\n"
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
    public void testDelete() throws Exception {
        server.enqueue(new MockResponse()
            .setResponseCode(200)
            .setBody("{}"));
        client.conversation().delete(
            "conversation-0",
            ConversationDeleteRequest
                .builder()
                .reason("GDPR deletion request 1234.")
                .build()
        );
        RecordedRequest request = server.takeRequest();
        Assertions.assertNotNull(request);
        Assertions.assertEquals("DELETE", request.getMethod());
    }
    @Test
    public void testAppendNewMessages() throws Exception {
        server.enqueue(new MockResponse()
            .setResponseCode(200)
            .setBody("{\"messages\":[{\"type\":\"user\",\"conversationMessageId\":{\"organizationId\":\"organizationId\",\"agentId\":\"agentId\",\"type\":\"AGENT\",\"appId\":\"appId\",\"referenceId\":\"x\"},\"language\":\"language\",\"attachments\":[{\"url\":\"url\",\"sizeBytes\":1000000,\"status\":\"PENDING\",\"type\":\"type\",\"name\":\"name\"},{\"url\":\"url\",\"sizeBytes\":1000000,\"status\":\"PENDING\",\"type\":\"type\",\"name\":\"name\"}],\"agentUserId\":\"agentUserId\",\"userDisplayName\":\"userDisplayName\",\"status\":\"SENDING\",\"createdBy\":{\"mavenUserId\":{\"level\":\"AGENT\",\"organizationId\":\"organizationId\",\"agentId\":\"agentId\",\"type\":\"AGENT\",\"appId\":\"appId\",\"referenceId\":\"x\"},\"name\":\"name\",\"actingAppId\":\"actingAppId\"},\"updatedBy\":{\"mavenUserId\":{\"level\":\"AGENT\",\"organizationId\":\"organizationId\",\"agentId\":\"agentId\",\"type\":\"AGENT\",\"appId\":\"appId\",\"referenceId\":\"x\"},\"name\":\"name\",\"actingAppId\":\"actingAppId\"},\"responseState\":\"NOT_ASKED\",\"timezone\":\"timezone\",\"logic\":{\"piiRedactions\":[{\"category\":\"Name\",\"startIndex\":1,\"endIndex\":1},{\"category\":\"Name\",\"startIndex\":1,\"endIndex\":1}]},\"userId\":{\"referenceId\":\"x\"},\"text\":\"text\",\"userMessageType\":\"USER\",\"createdAt\":\"2024-01-15T09:30:00Z\",\"updatedAt\":\"2024-01-15T09:30:00Z\",\"appMetadata\":{\"appMetadata\":\"appMetadata\"}},{\"type\":\"user\",\"conversationMessageId\":{\"organizationId\":\"organizationId\",\"agentId\":\"agentId\",\"type\":\"AGENT\",\"appId\":\"appId\",\"referenceId\":\"x\"},\"language\":\"language\",\"attachments\":[{\"url\":\"url\",\"sizeBytes\":1000000,\"status\":\"PENDING\",\"type\":\"type\",\"name\":\"name\"},{\"url\":\"url\",\"sizeBytes\":1000000,\"status\":\"PENDING\",\"type\":\"type\",\"name\":\"name\"}],\"agentUserId\":\"agentUserId\",\"userDisplayName\":\"userDisplayName\",\"status\":\"SENDING\",\"createdBy\":{\"mavenUserId\":{\"level\":\"AGENT\",\"organizationId\":\"organizationId\",\"agentId\":\"agentId\",\"type\":\"AGENT\",\"appId\":\"appId\",\"referenceId\":\"x\"},\"name\":\"name\",\"actingAppId\":\"actingAppId\"},\"updatedBy\":{\"mavenUserId\":{\"level\":\"AGENT\",\"organizationId\":\"organizationId\",\"agentId\":\"agentId\",\"type\":\"AGENT\",\"appId\":\"appId\",\"referenceId\":\"x\"},\"name\":\"name\",\"actingAppId\":\"actingAppId\"},\"responseState\":\"NOT_ASKED\",\"timezone\":\"timezone\",\"logic\":{\"piiRedactions\":[{\"category\":\"Name\",\"startIndex\":1,\"endIndex\":1},{\"category\":\"Name\",\"startIndex\":1,\"endIndex\":1}]},\"userId\":{\"referenceId\":\"x\"},\"text\":\"text\",\"userMessageType\":\"USER\",\"createdAt\":\"2024-01-15T09:30:00Z\",\"updatedAt\":\"2024-01-15T09:30:00Z\",\"appMetadata\":{\"appMetadata\":\"appMetadata\"}}],\"attachments\":[{\"url\":\"url\",\"sizeBytes\":1000000,\"status\":\"PENDING\",\"type\":\"type\",\"name\":\"name\"},{\"url\":\"url\",\"sizeBytes\":1000000,\"status\":\"PENDING\",\"type\":\"type\",\"name\":\"name\"}],\"audience\":{\"type\":\"allUsers\"},\"responseConfig\":{\"capabilities\":[\"MARKDOWN\",\"MARKDOWN\"],\"isCopilot\":true,\"responseLength\":\"SHORT\",\"preferredLanguage\":\"preferredLanguage\",\"contextFilter\":{\"scopeType\":\"byEntities\",\"entities\":[{\"entityId\":{\"organizationId\":\"organizationId\",\"agentId\":\"agentId\",\"type\":\"AGENT\",\"appId\":\"appId\",\"referenceId\":\"x\"},\"scopeEntityId\":{\"organizationId\":\"organizationId\",\"agentId\":\"agentId\",\"type\":\"AGENT\",\"appId\":\"appId\",\"referenceId\":\"x\"}}]}},\"subject\":\"subject\",\"url\":\"url\",\"createdAt\":\"2024-01-15T09:30:00Z\",\"updatedAt\":\"2024-01-15T09:30:00Z\",\"createdBy\":{\"mavenUserId\":{\"level\":\"AGENT\",\"organizationId\":\"organizationId\",\"agentId\":\"agentId\",\"type\":\"AGENT\",\"appId\":\"appId\",\"referenceId\":\"x\"},\"name\":\"name\",\"actingAppId\":\"actingAppId\"},\"updatedBy\":{\"mavenUserId\":{\"level\":\"AGENT\",\"organizationId\":\"organizationId\",\"agentId\":\"agentId\",\"type\":\"AGENT\",\"appId\":\"appId\",\"referenceId\":\"x\"},\"name\":\"name\",\"actingAppId\":\"actingAppId\"},\"tags\":[\"tags\"],\"metadata\":{\"metadata\":\"metadata\"},\"allMetadata\":{\"allMetadata\":{\"allMetadata\":\"allMetadata\"}},\"conversationId\":{\"organizationId\":\"organizationId\",\"agentId\":\"agentId\",\"type\":\"AGENT\",\"appId\":\"appId\",\"referenceId\":\"x\"},\"analysis\":{\"userRequest\":\"userRequest\",\"agentResponse\":\"agentResponse\",\"resolutionStatus\":\"UNKNOWN\",\"category\":\"category\",\"sentiment\":\"POSITIVE\",\"quality\":\"GOOD\",\"qualityReason\":\"MISSING_KNOWLEDGE\",\"resolvedByMaven\":true,\"primaryLanguage\":\"primaryLanguage\",\"predictedNps\":1.1,\"csat\":1.1,\"intelligentFieldValues\":[{\"fieldId\":{\"organizationId\":\"organizationId\",\"agentId\":\"agentId\",\"type\":\"AGENT\",\"appId\":\"appId\",\"referenceId\":\"x\"},\"name\":\"name\",\"entityId\":{\"organizationId\":\"organizationId\",\"agentId\":\"agentId\",\"type\":\"AGENT\",\"appId\":\"appId\",\"referenceId\":\"x\"},\"value\":{\"key\":\"value\"},\"confidence\":1.1,\"rationale\":\"rationale\",\"createdAt\":\"2024-01-15T09:30:00Z\",\"createdBy\":{\"mavenUserId\":{\"level\":\"AGENT\",\"organizationId\":\"organizationId\",\"agentId\":\"agentId\",\"type\":\"AGENT\",\"appId\":\"appId\",\"referenceId\":\"x\"},\"name\":\"name\",\"actingAppId\":\"actingAppId\"}},{\"fieldId\":{\"organizationId\":\"organizationId\",\"agentId\":\"agentId\",\"type\":\"AGENT\",\"appId\":\"appId\",\"referenceId\":\"x\"},\"name\":\"name\",\"entityId\":{\"organizationId\":\"organizationId\",\"agentId\":\"agentId\",\"type\":\"AGENT\",\"appId\":\"appId\",\"referenceId\":\"x\"},\"value\":{\"key\":\"value\"},\"confidence\":1.1,\"rationale\":\"rationale\",\"createdAt\":\"2024-01-15T09:30:00Z\",\"createdBy\":{\"mavenUserId\":{\"level\":\"AGENT\",\"organizationId\":\"organizationId\",\"agentId\":\"agentId\",\"type\":\"AGENT\",\"appId\":\"appId\",\"referenceId\":\"x\"},\"name\":\"name\",\"actingAppId\":\"actingAppId\"}}]},\"summary\":{\"actionIds\":[{\"type\":\"AGENT\",\"appId\":\"appId\",\"referenceId\":\"x\"},{\"type\":\"AGENT\",\"appId\":\"appId\",\"referenceId\":\"x\"}],\"incompleteActionIds\":[{\"type\":\"AGENT\",\"appId\":\"appId\",\"referenceId\":\"x\"},{\"type\":\"AGENT\",\"appId\":\"appId\",\"referenceId\":\"x\"}],\"matchedCharterIds\":[{\"type\":\"AGENT\",\"appId\":\"appId\",\"referenceId\":\"x\"},{\"type\":\"AGENT\",\"appId\":\"appId\",\"referenceId\":\"x\"}],\"matchedCharterNames\":[\"matchedCharterNames\",\"matchedCharterNames\"],\"matchedSegmentedCharterNames\":[\"matchedSegmentedCharterNames\",\"matchedSegmentedCharterNames\"],\"insertCount\":1,\"thumbsUpCount\":1,\"thumbsDownCount\":1,\"handoffCount\":1,\"userMessageCount\":1,\"botMessageCount\":1,\"csat\":1.1,\"handleTime\":1000000,\"humanAgentResponseDelay\":1000000,\"humanAgents\":[\"humanAgents\",\"humanAgents\"],\"humanAgentsWithInserts\":[\"humanAgentsWithInserts\",\"humanAgentsWithInserts\"],\"users\":[\"users\",\"users\"],\"userIdentifiers\":[\"userIdentifiers\",\"userIdentifiers\"],\"lastUserMessage\":\"lastUserMessage\",\"lastBotMessage\":\"lastBotMessage\",\"involvedAppIds\":[\"involvedAppIds\"]},\"deleted\":true,\"open\":true,\"llmEnabled\":true,\"simulationContext\":{\"additionalPromptText\":\"additionalPromptText\",\"persona\":\"CASUAL_BUDDY\",\"availableKnowledgeBases\":[{\"organizationId\":\"organizationId\",\"agentId\":\"agentId\",\"type\":\"AGENT\",\"appId\":\"appId\",\"referenceId\":\"x\"}],\"variantId\":{\"type\":\"AGENT\",\"appId\":\"appId\",\"referenceId\":\"x\"},\"evaluateWithCharters\":true,\"actionMocks\":[{\"actionId\":{\"type\":\"AGENT\",\"appId\":\"appId\",\"referenceId\":\"x\"},\"behavior\":{\"type\":\"fixedResponse\",\"effects\":{\"conversationMetadata\":{},\"userData\":{}},\"response\":\"response\",\"data\":{\"data\":{\"key\":\"value\"}},\"status\":\"SUCCESS\",\"errorMessage\":\"errorMessage\"}},{\"actionId\":{\"type\":\"AGENT\",\"appId\":\"appId\",\"referenceId\":\"x\"},\"behavior\":{\"type\":\"fixedResponse\",\"effects\":{\"conversationMetadata\":{},\"userData\":{}},\"response\":\"response\",\"data\":{\"data\":{\"key\":\"value\"}},\"status\":\"SUCCESS\",\"errorMessage\":\"errorMessage\"}}],\"defaultActionBehavior\":{\"type\":\"fixedResponse\",\"effects\":{\"conversationMetadata\":{\"conversationMetadata\":\"conversationMetadata\"},\"userData\":{\"data\":{}}},\"response\":\"response\",\"data\":{\"data\":{\"key\":\"value\"}},\"status\":\"SUCCESS\",\"errorMessage\":\"errorMessage\"}},\"executionMode\":\"LIVE\",\"relatedEntities\":{\"SPAWN_FROM\":[{\"organizationId\":\"organizationId\",\"agentId\":\"agentId\",\"type\":\"AGENT\",\"appId\":\"appId\",\"referenceId\":\"x\"},{\"organizationId\":\"organizationId\",\"agentId\":\"agentId\",\"type\":\"AGENT\",\"appId\":\"appId\",\"referenceId\":\"x\"}]},\"conversationMode\":\"VOICE\",\"variantId\":{\"organizationId\":\"organizationId\",\"agentId\":\"agentId\",\"type\":\"AGENT\",\"appId\":\"appId\",\"referenceId\":\"x\"}}"));
        ConversationResponse response = client.conversation().appendNewMessages(
            "conversationId",
            Arrays.asList(
                ConversationMessageRequest
                    .builder()
                    .conversationMessageId(
                        EntityIdBase
                            .builder()
                            .referenceId("x")
                            .build()
                    )
                    .userId(
                        EntityIdBase
                            .builder()
                            .referenceId("x")
                            .build()
                    )
                    .text("text")
                    .userMessageType(UserConversationMessageType.USER)
                    .build(),
                ConversationMessageRequest
                    .builder()
                    .conversationMessageId(
                        EntityIdBase
                            .builder()
                            .referenceId("x")
                            .build()
                    )
                    .userId(
                        EntityIdBase
                            .builder()
                            .referenceId("x")
                            .build()
                    )
                    .text("text")
                    .userMessageType(UserConversationMessageType.USER)
                    .build()
            )
        );
        RecordedRequest request = server.takeRequest();
        Assertions.assertNotNull(request);
        Assertions.assertEquals("POST", request.getMethod());
        // Validate request body
        String actualRequestBody = request.getBody().readUtf8();
        String expectedRequestBody = ""
            + "[\n"
            + "  {\n"
            + "    \"conversationMessageId\": {\n"
            + "      \"referenceId\": \"x\"\n"
            + "    },\n"
            + "    \"userId\": {\n"
            + "      \"referenceId\": \"x\"\n"
            + "    },\n"
            + "    \"text\": \"text\",\n"
            + "    \"userMessageType\": \"USER\"\n"
            + "  },\n"
            + "  {\n"
            + "    \"conversationMessageId\": {\n"
            + "      \"referenceId\": \"x\"\n"
            + "    },\n"
            + "    \"userId\": {\n"
            + "      \"referenceId\": \"x\"\n"
            + "    },\n"
            + "    \"text\": \"text\",\n"
            + "    \"userMessageType\": \"USER\"\n"
            + "  }\n"
            + "]";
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
            + "  \"messages\": [\n"
            + "    {\n"
            + "      \"type\": \"user\",\n"
            + "      \"conversationMessageId\": {\n"
            + "        \"organizationId\": \"organizationId\",\n"
            + "        \"agentId\": \"agentId\",\n"
            + "        \"type\": \"AGENT\",\n"
            + "        \"appId\": \"appId\",\n"
            + "        \"referenceId\": \"x\"\n"
            + "      },\n"
            + "      \"language\": \"language\",\n"
            + "      \"attachments\": [\n"
            + "        {\n"
            + "          \"url\": \"url\",\n"
            + "          \"sizeBytes\": 1000000,\n"
            + "          \"status\": \"PENDING\",\n"
            + "          \"type\": \"type\",\n"
            + "          \"name\": \"name\"\n"
            + "        },\n"
            + "        {\n"
            + "          \"url\": \"url\",\n"
            + "          \"sizeBytes\": 1000000,\n"
            + "          \"status\": \"PENDING\",\n"
            + "          \"type\": \"type\",\n"
            + "          \"name\": \"name\"\n"
            + "        }\n"
            + "      ],\n"
            + "      \"agentUserId\": \"agentUserId\",\n"
            + "      \"userDisplayName\": \"userDisplayName\",\n"
            + "      \"status\": \"SENDING\",\n"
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
            + "      },\n"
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
            + "      },\n"
            + "      \"responseState\": \"NOT_ASKED\",\n"
            + "      \"timezone\": \"timezone\",\n"
            + "      \"logic\": {\n"
            + "        \"piiRedactions\": [\n"
            + "          {\n"
            + "            \"category\": \"Name\",\n"
            + "            \"startIndex\": 1,\n"
            + "            \"endIndex\": 1\n"
            + "          },\n"
            + "          {\n"
            + "            \"category\": \"Name\",\n"
            + "            \"startIndex\": 1,\n"
            + "            \"endIndex\": 1\n"
            + "          }\n"
            + "        ]\n"
            + "      },\n"
            + "      \"userId\": {\n"
            + "        \"referenceId\": \"x\"\n"
            + "      },\n"
            + "      \"text\": \"text\",\n"
            + "      \"userMessageType\": \"USER\",\n"
            + "      \"createdAt\": \"2024-01-15T09:30:00Z\",\n"
            + "      \"updatedAt\": \"2024-01-15T09:30:00Z\",\n"
            + "      \"appMetadata\": {\n"
            + "        \"appMetadata\": \"appMetadata\"\n"
            + "      }\n"
            + "    },\n"
            + "    {\n"
            + "      \"type\": \"user\",\n"
            + "      \"conversationMessageId\": {\n"
            + "        \"organizationId\": \"organizationId\",\n"
            + "        \"agentId\": \"agentId\",\n"
            + "        \"type\": \"AGENT\",\n"
            + "        \"appId\": \"appId\",\n"
            + "        \"referenceId\": \"x\"\n"
            + "      },\n"
            + "      \"language\": \"language\",\n"
            + "      \"attachments\": [\n"
            + "        {\n"
            + "          \"url\": \"url\",\n"
            + "          \"sizeBytes\": 1000000,\n"
            + "          \"status\": \"PENDING\",\n"
            + "          \"type\": \"type\",\n"
            + "          \"name\": \"name\"\n"
            + "        },\n"
            + "        {\n"
            + "          \"url\": \"url\",\n"
            + "          \"sizeBytes\": 1000000,\n"
            + "          \"status\": \"PENDING\",\n"
            + "          \"type\": \"type\",\n"
            + "          \"name\": \"name\"\n"
            + "        }\n"
            + "      ],\n"
            + "      \"agentUserId\": \"agentUserId\",\n"
            + "      \"userDisplayName\": \"userDisplayName\",\n"
            + "      \"status\": \"SENDING\",\n"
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
            + "      },\n"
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
            + "      },\n"
            + "      \"responseState\": \"NOT_ASKED\",\n"
            + "      \"timezone\": \"timezone\",\n"
            + "      \"logic\": {\n"
            + "        \"piiRedactions\": [\n"
            + "          {\n"
            + "            \"category\": \"Name\",\n"
            + "            \"startIndex\": 1,\n"
            + "            \"endIndex\": 1\n"
            + "          },\n"
            + "          {\n"
            + "            \"category\": \"Name\",\n"
            + "            \"startIndex\": 1,\n"
            + "            \"endIndex\": 1\n"
            + "          }\n"
            + "        ]\n"
            + "      },\n"
            + "      \"userId\": {\n"
            + "        \"referenceId\": \"x\"\n"
            + "      },\n"
            + "      \"text\": \"text\",\n"
            + "      \"userMessageType\": \"USER\",\n"
            + "      \"createdAt\": \"2024-01-15T09:30:00Z\",\n"
            + "      \"updatedAt\": \"2024-01-15T09:30:00Z\",\n"
            + "      \"appMetadata\": {\n"
            + "        \"appMetadata\": \"appMetadata\"\n"
            + "      }\n"
            + "    }\n"
            + "  ],\n"
            + "  \"attachments\": [\n"
            + "    {\n"
            + "      \"url\": \"url\",\n"
            + "      \"sizeBytes\": 1000000,\n"
            + "      \"status\": \"PENDING\",\n"
            + "      \"type\": \"type\",\n"
            + "      \"name\": \"name\"\n"
            + "    },\n"
            + "    {\n"
            + "      \"url\": \"url\",\n"
            + "      \"sizeBytes\": 1000000,\n"
            + "      \"status\": \"PENDING\",\n"
            + "      \"type\": \"type\",\n"
            + "      \"name\": \"name\"\n"
            + "    }\n"
            + "  ],\n"
            + "  \"audience\": {\n"
            + "    \"type\": \"allUsers\"\n"
            + "  },\n"
            + "  \"responseConfig\": {\n"
            + "    \"capabilities\": [\n"
            + "      \"MARKDOWN\",\n"
            + "      \"MARKDOWN\"\n"
            + "    ],\n"
            + "    \"isCopilot\": true,\n"
            + "    \"responseLength\": \"SHORT\",\n"
            + "    \"preferredLanguage\": \"preferredLanguage\",\n"
            + "    \"contextFilter\": {\n"
            + "      \"scopeType\": \"byEntities\",\n"
            + "      \"entities\": [\n"
            + "        {\n"
            + "          \"entityId\": {\n"
            + "            \"organizationId\": \"organizationId\",\n"
            + "            \"agentId\": \"agentId\",\n"
            + "            \"type\": \"AGENT\",\n"
            + "            \"appId\": \"appId\",\n"
            + "            \"referenceId\": \"x\"\n"
            + "          },\n"
            + "          \"scopeEntityId\": {\n"
            + "            \"organizationId\": \"organizationId\",\n"
            + "            \"agentId\": \"agentId\",\n"
            + "            \"type\": \"AGENT\",\n"
            + "            \"appId\": \"appId\",\n"
            + "            \"referenceId\": \"x\"\n"
            + "          }\n"
            + "        }\n"
            + "      ]\n"
            + "    }\n"
            + "  },\n"
            + "  \"subject\": \"subject\",\n"
            + "  \"url\": \"url\",\n"
            + "  \"createdAt\": \"2024-01-15T09:30:00Z\",\n"
            + "  \"updatedAt\": \"2024-01-15T09:30:00Z\",\n"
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
            + "  },\n"
            + "  \"tags\": [\n"
            + "    \"tags\"\n"
            + "  ],\n"
            + "  \"metadata\": {\n"
            + "    \"metadata\": \"metadata\"\n"
            + "  },\n"
            + "  \"allMetadata\": {\n"
            + "    \"allMetadata\": {\n"
            + "      \"allMetadata\": \"allMetadata\"\n"
            + "    }\n"
            + "  },\n"
            + "  \"conversationId\": {\n"
            + "    \"organizationId\": \"organizationId\",\n"
            + "    \"agentId\": \"agentId\",\n"
            + "    \"type\": \"AGENT\",\n"
            + "    \"appId\": \"appId\",\n"
            + "    \"referenceId\": \"x\"\n"
            + "  },\n"
            + "  \"analysis\": {\n"
            + "    \"userRequest\": \"userRequest\",\n"
            + "    \"agentResponse\": \"agentResponse\",\n"
            + "    \"resolutionStatus\": \"UNKNOWN\",\n"
            + "    \"category\": \"category\",\n"
            + "    \"sentiment\": \"POSITIVE\",\n"
            + "    \"quality\": \"GOOD\",\n"
            + "    \"qualityReason\": \"MISSING_KNOWLEDGE\",\n"
            + "    \"resolvedByMaven\": true,\n"
            + "    \"primaryLanguage\": \"primaryLanguage\",\n"
            + "    \"predictedNps\": 1.1,\n"
            + "    \"csat\": 1.1,\n"
            + "    \"intelligentFieldValues\": [\n"
            + "      {\n"
            + "        \"fieldId\": {\n"
            + "          \"organizationId\": \"organizationId\",\n"
            + "          \"agentId\": \"agentId\",\n"
            + "          \"type\": \"AGENT\",\n"
            + "          \"appId\": \"appId\",\n"
            + "          \"referenceId\": \"x\"\n"
            + "        },\n"
            + "        \"name\": \"name\",\n"
            + "        \"entityId\": {\n"
            + "          \"organizationId\": \"organizationId\",\n"
            + "          \"agentId\": \"agentId\",\n"
            + "          \"type\": \"AGENT\",\n"
            + "          \"appId\": \"appId\",\n"
            + "          \"referenceId\": \"x\"\n"
            + "        },\n"
            + "        \"value\": {\n"
            + "          \"key\": \"value\"\n"
            + "        },\n"
            + "        \"confidence\": 1.1,\n"
            + "        \"rationale\": \"rationale\",\n"
            + "        \"createdAt\": \"2024-01-15T09:30:00Z\",\n"
            + "        \"createdBy\": {\n"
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
            + "      },\n"
            + "      {\n"
            + "        \"fieldId\": {\n"
            + "          \"organizationId\": \"organizationId\",\n"
            + "          \"agentId\": \"agentId\",\n"
            + "          \"type\": \"AGENT\",\n"
            + "          \"appId\": \"appId\",\n"
            + "          \"referenceId\": \"x\"\n"
            + "        },\n"
            + "        \"name\": \"name\",\n"
            + "        \"entityId\": {\n"
            + "          \"organizationId\": \"organizationId\",\n"
            + "          \"agentId\": \"agentId\",\n"
            + "          \"type\": \"AGENT\",\n"
            + "          \"appId\": \"appId\",\n"
            + "          \"referenceId\": \"x\"\n"
            + "        },\n"
            + "        \"value\": {\n"
            + "          \"key\": \"value\"\n"
            + "        },\n"
            + "        \"confidence\": 1.1,\n"
            + "        \"rationale\": \"rationale\",\n"
            + "        \"createdAt\": \"2024-01-15T09:30:00Z\",\n"
            + "        \"createdBy\": {\n"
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
            + "    ]\n"
            + "  },\n"
            + "  \"summary\": {\n"
            + "    \"actionIds\": [\n"
            + "      {\n"
            + "        \"type\": \"AGENT\",\n"
            + "        \"appId\": \"appId\",\n"
            + "        \"referenceId\": \"x\"\n"
            + "      },\n"
            + "      {\n"
            + "        \"type\": \"AGENT\",\n"
            + "        \"appId\": \"appId\",\n"
            + "        \"referenceId\": \"x\"\n"
            + "      }\n"
            + "    ],\n"
            + "    \"incompleteActionIds\": [\n"
            + "      {\n"
            + "        \"type\": \"AGENT\",\n"
            + "        \"appId\": \"appId\",\n"
            + "        \"referenceId\": \"x\"\n"
            + "      },\n"
            + "      {\n"
            + "        \"type\": \"AGENT\",\n"
            + "        \"appId\": \"appId\",\n"
            + "        \"referenceId\": \"x\"\n"
            + "      }\n"
            + "    ],\n"
            + "    \"matchedCharterIds\": [\n"
            + "      {\n"
            + "        \"type\": \"AGENT\",\n"
            + "        \"appId\": \"appId\",\n"
            + "        \"referenceId\": \"x\"\n"
            + "      },\n"
            + "      {\n"
            + "        \"type\": \"AGENT\",\n"
            + "        \"appId\": \"appId\",\n"
            + "        \"referenceId\": \"x\"\n"
            + "      }\n"
            + "    ],\n"
            + "    \"matchedCharterNames\": [\n"
            + "      \"matchedCharterNames\",\n"
            + "      \"matchedCharterNames\"\n"
            + "    ],\n"
            + "    \"matchedSegmentedCharterNames\": [\n"
            + "      \"matchedSegmentedCharterNames\",\n"
            + "      \"matchedSegmentedCharterNames\"\n"
            + "    ],\n"
            + "    \"insertCount\": 1,\n"
            + "    \"thumbsUpCount\": 1,\n"
            + "    \"thumbsDownCount\": 1,\n"
            + "    \"handoffCount\": 1,\n"
            + "    \"userMessageCount\": 1,\n"
            + "    \"botMessageCount\": 1,\n"
            + "    \"csat\": 1.1,\n"
            + "    \"handleTime\": 1000000,\n"
            + "    \"humanAgentResponseDelay\": 1000000,\n"
            + "    \"humanAgents\": [\n"
            + "      \"humanAgents\",\n"
            + "      \"humanAgents\"\n"
            + "    ],\n"
            + "    \"humanAgentsWithInserts\": [\n"
            + "      \"humanAgentsWithInserts\",\n"
            + "      \"humanAgentsWithInserts\"\n"
            + "    ],\n"
            + "    \"users\": [\n"
            + "      \"users\",\n"
            + "      \"users\"\n"
            + "    ],\n"
            + "    \"userIdentifiers\": [\n"
            + "      \"userIdentifiers\",\n"
            + "      \"userIdentifiers\"\n"
            + "    ],\n"
            + "    \"lastUserMessage\": \"lastUserMessage\",\n"
            + "    \"lastBotMessage\": \"lastBotMessage\",\n"
            + "    \"involvedAppIds\": [\n"
            + "      \"involvedAppIds\"\n"
            + "    ]\n"
            + "  },\n"
            + "  \"deleted\": true,\n"
            + "  \"open\": true,\n"
            + "  \"llmEnabled\": true,\n"
            + "  \"simulationContext\": {\n"
            + "    \"additionalPromptText\": \"additionalPromptText\",\n"
            + "    \"persona\": \"CASUAL_BUDDY\",\n"
            + "    \"availableKnowledgeBases\": [\n"
            + "      {\n"
            + "        \"organizationId\": \"organizationId\",\n"
            + "        \"agentId\": \"agentId\",\n"
            + "        \"type\": \"AGENT\",\n"
            + "        \"appId\": \"appId\",\n"
            + "        \"referenceId\": \"x\"\n"
            + "      }\n"
            + "    ],\n"
            + "    \"variantId\": {\n"
            + "      \"type\": \"AGENT\",\n"
            + "      \"appId\": \"appId\",\n"
            + "      \"referenceId\": \"x\"\n"
            + "    },\n"
            + "    \"evaluateWithCharters\": true,\n"
            + "    \"actionMocks\": [\n"
            + "      {\n"
            + "        \"actionId\": {\n"
            + "          \"type\": \"AGENT\",\n"
            + "          \"appId\": \"appId\",\n"
            + "          \"referenceId\": \"x\"\n"
            + "        },\n"
            + "        \"behavior\": {\n"
            + "          \"type\": \"fixedResponse\",\n"
            + "          \"effects\": {\n"
            + "            \"conversationMetadata\": {},\n"
            + "            \"userData\": {}\n"
            + "          },\n"
            + "          \"response\": \"response\",\n"
            + "          \"data\": {\n"
            + "            \"data\": {\n"
            + "              \"key\": \"value\"\n"
            + "            }\n"
            + "          },\n"
            + "          \"status\": \"SUCCESS\",\n"
            + "          \"errorMessage\": \"errorMessage\"\n"
            + "        }\n"
            + "      },\n"
            + "      {\n"
            + "        \"actionId\": {\n"
            + "          \"type\": \"AGENT\",\n"
            + "          \"appId\": \"appId\",\n"
            + "          \"referenceId\": \"x\"\n"
            + "        },\n"
            + "        \"behavior\": {\n"
            + "          \"type\": \"fixedResponse\",\n"
            + "          \"effects\": {\n"
            + "            \"conversationMetadata\": {},\n"
            + "            \"userData\": {}\n"
            + "          },\n"
            + "          \"response\": \"response\",\n"
            + "          \"data\": {\n"
            + "            \"data\": {\n"
            + "              \"key\": \"value\"\n"
            + "            }\n"
            + "          },\n"
            + "          \"status\": \"SUCCESS\",\n"
            + "          \"errorMessage\": \"errorMessage\"\n"
            + "        }\n"
            + "      }\n"
            + "    ],\n"
            + "    \"defaultActionBehavior\": {\n"
            + "      \"type\": \"fixedResponse\",\n"
            + "      \"effects\": {\n"
            + "        \"conversationMetadata\": {\n"
            + "          \"conversationMetadata\": \"conversationMetadata\"\n"
            + "        },\n"
            + "        \"userData\": {\n"
            + "          \"data\": {}\n"
            + "        }\n"
            + "      },\n"
            + "      \"response\": \"response\",\n"
            + "      \"data\": {\n"
            + "        \"data\": {\n"
            + "          \"key\": \"value\"\n"
            + "        }\n"
            + "      },\n"
            + "      \"status\": \"SUCCESS\",\n"
            + "      \"errorMessage\": \"errorMessage\"\n"
            + "    }\n"
            + "  },\n"
            + "  \"executionMode\": \"LIVE\",\n"
            + "  \"relatedEntities\": {\n"
            + "    \"SPAWN_FROM\": [\n"
            + "      {\n"
            + "        \"organizationId\": \"organizationId\",\n"
            + "        \"agentId\": \"agentId\",\n"
            + "        \"type\": \"AGENT\",\n"
            + "        \"appId\": \"appId\",\n"
            + "        \"referenceId\": \"x\"\n"
            + "      },\n"
            + "      {\n"
            + "        \"organizationId\": \"organizationId\",\n"
            + "        \"agentId\": \"agentId\",\n"
            + "        \"type\": \"AGENT\",\n"
            + "        \"appId\": \"appId\",\n"
            + "        \"referenceId\": \"x\"\n"
            + "      }\n"
            + "    ]\n"
            + "  },\n"
            + "  \"conversationMode\": \"VOICE\",\n"
            + "  \"variantId\": {\n"
            + "    \"organizationId\": \"organizationId\",\n"
            + "    \"agentId\": \"agentId\",\n"
            + "    \"type\": \"AGENT\",\n"
            + "    \"appId\": \"appId\",\n"
            + "    \"referenceId\": \"x\"\n"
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
    public void testAsk() throws Exception {
        server.enqueue(new MockResponse()
            .setResponseCode(200)
            .setBody("{\"conversationId\":{\"referenceId\":\"conversation-0\",\"appId\":\"myapp\",\"organizationId\":\"acme\",\"agentId\":\"support\",\"type\":\"CONVERSATION\"},\"audience\":{\"type\":\"allUsers\"},\"deleted\":false,\"open\":false,\"llmEnabled\":true,\"executionMode\":\"LIVE\",\"conversationMode\":\"TEXT\",\"analysis\":{\"resolutionStatus\":\"RESOLVED\",\"sentiment\":\"POSITIVE\",\"resolvedByMaven\":true},\"summary\":{\"actionIds\":[],\"incompleteActionIds\":[],\"matchedCharterIds\":[],\"matchedCharterNames\":[],\"matchedSegmentedCharterNames\":[],\"insertCount\":0,\"thumbsUpCount\":0,\"thumbsDownCount\":0,\"handoffCount\":0,\"userMessageCount\":1,\"botMessageCount\":1,\"humanAgents\":[],\"humanAgentsWithInserts\":[],\"users\":[],\"userIdentifiers\":[],\"involvedAppIds\":[\"myapp\"]},\"metadata\":{},\"allMetadata\":{},\"attachments\":[],\"messages\":[{\"type\":\"user\",\"userMessageType\":\"USER\",\"conversationMessageId\":{\"referenceId\":\"message-0\",\"appId\":\"myapp\",\"organizationId\":\"acme\",\"agentId\":\"support\",\"type\":\"CONVERSATION_MESSAGE\"},\"status\":\"UNKNOWN\",\"userId\":{\"referenceId\":\"user-0\"},\"text\":\"How do I reset my password?\",\"attachments\":[{\"url\":\"https://example.com/attachment-0\",\"type\":\"image/png\",\"status\":\"ACCEPTED\",\"sizeBytes\":1234}]},{\"type\":\"bot\",\"botMessageType\":\"BOT_RESPONSE\",\"conversationMessageId\":{\"referenceId\":\"message-1\",\"appId\":\"myapp\",\"organizationId\":\"acme\",\"agentId\":\"support\",\"type\":\"CONVERSATION_MESSAGE\"},\"status\":\"SENT\",\"responses\":[{\"type\":\"text\",\"text\":\"Hi! Go to acme.com/reset-password\"}],\"metadata\":{\"followupQuestions\":[\"What if I did not get the reset email?\"],\"sources\":[]}}]}"));
        ConversationResponse response = client.conversation().ask(
            "conversation-0",
            AskRequest
                .builder()
                .conversationMessageId(
                    EntityIdBase
                        .builder()
                        .referenceId("message-0")
                        .build()
                )
                .userId(
                    EntityIdBase
                        .builder()
                        .referenceId("user-0")
                        .build()
                )
                .text("How do I reset my password?")
                .attachments(
                    Optional.of(
                        Arrays.asList(
                            AttachmentRequest
                                .builder()
                                .type("image/png")
                                .content("iVBORw0KGgo...".getBytes())
                                .build()
                        )
                    )
                )
                .transientData(
                    new HashMap<String, String>() {{
                        put("userToken", "abcdef123");
                        put("queryApiKey", "foobar456");
                    }}
                )
                .timezone("America/New_York")
                .build()
        );
        RecordedRequest request = server.takeRequest();
        Assertions.assertNotNull(request);
        Assertions.assertEquals("POST", request.getMethod());
        // Validate request body
        String actualRequestBody = request.getBody().readUtf8();
        String expectedRequestBody = ""
            + "{\n"
            + "  \"conversationMessageId\": {\n"
            + "    \"referenceId\": \"message-0\"\n"
            + "  },\n"
            + "  \"userId\": {\n"
            + "    \"referenceId\": \"user-0\"\n"
            + "  },\n"
            + "  \"text\": \"How do I reset my password?\",\n"
            + "  \"attachments\": [\n"
            + "    {\n"
            + "      \"type\": \"image/png\",\n"
            + "      \"content\": \"iVBORw0KGgo...\"\n"
            + "    }\n"
            + "  ],\n"
            + "  \"transientData\": {\n"
            + "    \"userToken\": \"abcdef123\",\n"
            + "    \"queryApiKey\": \"foobar456\"\n"
            + "  },\n"
            + "  \"timezone\": \"America/New_York\"\n"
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
            + "  \"conversationId\": {\n"
            + "    \"referenceId\": \"conversation-0\",\n"
            + "    \"appId\": \"myapp\",\n"
            + "    \"organizationId\": \"acme\",\n"
            + "    \"agentId\": \"support\",\n"
            + "    \"type\": \"CONVERSATION\"\n"
            + "  },\n"
            + "  \"audience\": {\n"
            + "    \"type\": \"allUsers\"\n"
            + "  },\n"
            + "  \"deleted\": false,\n"
            + "  \"open\": false,\n"
            + "  \"llmEnabled\": true,\n"
            + "  \"executionMode\": \"LIVE\",\n"
            + "  \"conversationMode\": \"TEXT\",\n"
            + "  \"analysis\": {\n"
            + "    \"resolutionStatus\": \"RESOLVED\",\n"
            + "    \"sentiment\": \"POSITIVE\",\n"
            + "    \"resolvedByMaven\": true\n"
            + "  },\n"
            + "  \"summary\": {\n"
            + "    \"actionIds\": [],\n"
            + "    \"incompleteActionIds\": [],\n"
            + "    \"matchedCharterIds\": [],\n"
            + "    \"matchedCharterNames\": [],\n"
            + "    \"matchedSegmentedCharterNames\": [],\n"
            + "    \"insertCount\": 0,\n"
            + "    \"thumbsUpCount\": 0,\n"
            + "    \"thumbsDownCount\": 0,\n"
            + "    \"handoffCount\": 0,\n"
            + "    \"userMessageCount\": 1,\n"
            + "    \"botMessageCount\": 1,\n"
            + "    \"humanAgents\": [],\n"
            + "    \"humanAgentsWithInserts\": [],\n"
            + "    \"users\": [],\n"
            + "    \"userIdentifiers\": [],\n"
            + "    \"involvedAppIds\": [\n"
            + "      \"myapp\"\n"
            + "    ]\n"
            + "  },\n"
            + "  \"metadata\": {},\n"
            + "  \"allMetadata\": {},\n"
            + "  \"attachments\": [],\n"
            + "  \"messages\": [\n"
            + "    {\n"
            + "      \"type\": \"user\",\n"
            + "      \"userMessageType\": \"USER\",\n"
            + "      \"conversationMessageId\": {\n"
            + "        \"referenceId\": \"message-0\",\n"
            + "        \"appId\": \"myapp\",\n"
            + "        \"organizationId\": \"acme\",\n"
            + "        \"agentId\": \"support\",\n"
            + "        \"type\": \"CONVERSATION_MESSAGE\"\n"
            + "      },\n"
            + "      \"status\": \"UNKNOWN\",\n"
            + "      \"userId\": {\n"
            + "        \"referenceId\": \"user-0\"\n"
            + "      },\n"
            + "      \"text\": \"How do I reset my password?\",\n"
            + "      \"attachments\": [\n"
            + "        {\n"
            + "          \"url\": \"https://example.com/attachment-0\",\n"
            + "          \"type\": \"image/png\",\n"
            + "          \"status\": \"ACCEPTED\",\n"
            + "          \"sizeBytes\": 1234\n"
            + "        }\n"
            + "      ]\n"
            + "    },\n"
            + "    {\n"
            + "      \"type\": \"bot\",\n"
            + "      \"botMessageType\": \"BOT_RESPONSE\",\n"
            + "      \"conversationMessageId\": {\n"
            + "        \"referenceId\": \"message-1\",\n"
            + "        \"appId\": \"myapp\",\n"
            + "        \"organizationId\": \"acme\",\n"
            + "        \"agentId\": \"support\",\n"
            + "        \"type\": \"CONVERSATION_MESSAGE\"\n"
            + "      },\n"
            + "      \"status\": \"SENT\",\n"
            + "      \"responses\": [\n"
            + "        {\n"
            + "          \"type\": \"text\",\n"
            + "          \"text\": \"Hi! Go to acme.com/reset-password\"\n"
            + "        }\n"
            + "      ],\n"
            + "      \"metadata\": {\n"
            + "        \"followupQuestions\": [\n"
            + "          \"What if I did not get the reset email?\"\n"
            + "        ],\n"
            + "        \"sources\": []\n"
            + "      }\n"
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
    public void testAskSync() throws Exception {
        server.enqueue(new MockResponse()
            .setResponseCode(200)
            .setBody("{\"botMessageType\":\"BOT_RESPONSE\",\"conversationMessageId\":{\"referenceId\":\"message-1\",\"appId\":\"myapp\",\"organizationId\":\"acme\",\"agentId\":\"support\",\"type\":\"CONVERSATION_MESSAGE\"},\"status\":\"SENT\",\"responses\":[{\"type\":\"text\",\"text\":\"Hi! Go to acme.com/reset-password\"}],\"metadata\":{\"followupQuestions\":[\"What if I did not get the reset email?\"],\"sources\":[]}}"));
        BotMessage response = client.conversation().askSync(
            "conversation-0",
            AskRequest
                .builder()
                .conversationMessageId(
                    EntityIdBase
                        .builder()
                        .referenceId("message-0")
                        .build()
                )
                .userId(
                    EntityIdBase
                        .builder()
                        .referenceId("user-0")
                        .build()
                )
                .text("How do I reset my password?")
                .attachments(
                    Optional.of(
                        Arrays.asList(
                            AttachmentRequest
                                .builder()
                                .type("image/png")
                                .content("iVBORw0KGgo...".getBytes())
                                .build()
                        )
                    )
                )
                .transientData(
                    new HashMap<String, String>() {{
                        put("userToken", "abcdef123");
                        put("queryApiKey", "foobar456");
                    }}
                )
                .timezone("America/New_York")
                .build()
        );
        RecordedRequest request = server.takeRequest();
        Assertions.assertNotNull(request);
        Assertions.assertEquals("POST", request.getMethod());
        // Validate request body
        String actualRequestBody = request.getBody().readUtf8();
        String expectedRequestBody = ""
            + "{\n"
            + "  \"conversationMessageId\": {\n"
            + "    \"referenceId\": \"message-0\"\n"
            + "  },\n"
            + "  \"userId\": {\n"
            + "    \"referenceId\": \"user-0\"\n"
            + "  },\n"
            + "  \"text\": \"How do I reset my password?\",\n"
            + "  \"attachments\": [\n"
            + "    {\n"
            + "      \"type\": \"image/png\",\n"
            + "      \"content\": \"iVBORw0KGgo...\"\n"
            + "    }\n"
            + "  ],\n"
            + "  \"transientData\": {\n"
            + "    \"userToken\": \"abcdef123\",\n"
            + "    \"queryApiKey\": \"foobar456\"\n"
            + "  },\n"
            + "  \"timezone\": \"America/New_York\"\n"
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
            + "  \"botMessageType\": \"BOT_RESPONSE\",\n"
            + "  \"conversationMessageId\": {\n"
            + "    \"referenceId\": \"message-1\",\n"
            + "    \"appId\": \"myapp\",\n"
            + "    \"organizationId\": \"acme\",\n"
            + "    \"agentId\": \"support\",\n"
            + "    \"type\": \"CONVERSATION_MESSAGE\"\n"
            + "  },\n"
            + "  \"status\": \"SENT\",\n"
            + "  \"responses\": [\n"
            + "    {\n"
            + "      \"type\": \"text\",\n"
            + "      \"text\": \"Hi! Go to acme.com/reset-password\"\n"
            + "    }\n"
            + "  ],\n"
            + "  \"metadata\": {\n"
            + "    \"followupQuestions\": [\n"
            + "      \"What if I did not get the reset email?\"\n"
            + "    ],\n"
            + "    \"sources\": []\n"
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
    public void testConnectVoice() throws Exception {
        server.enqueue(new MockResponse()
            .setResponseCode(200)
            .setBody("{\"token\":\"token\",\"connectUrl\":\"connectUrl\",\"expiresAt\":\"2024-01-15T09:30:00Z\"}"));
        ConnectVoiceResponse response = client.conversation().connectVoice(
            "conversationId",
            ConnectVoiceRequest
                .builder()
                .protocol(VoiceProtocol.WEBRTC)
                .userId(
                    EntityIdBase
                        .builder()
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
            + "  \"protocol\": \"WEBRTC\",\n"
            + "  \"userId\": {\n"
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
            + "  \"token\": \"token\",\n"
            + "  \"connectUrl\": \"connectUrl\",\n"
            + "  \"expiresAt\": \"2024-01-15T09:30:00Z\"\n"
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
    public void testCategorize() throws Exception {
        server.enqueue(new MockResponse()
            .setResponseCode(200)
            .setBody("{\"category\":\"category\"}"));
        CategorizationResponse response = client.conversation().categorize("conversationId");
        RecordedRequest request = server.takeRequest();
        Assertions.assertNotNull(request);
        Assertions.assertEquals("POST", request.getMethod());
        
        // Validate response body
        Assertions.assertNotNull(response, "Response should not be null");
        String actualResponseJson = objectMapper.writeValueAsString(response);
        String expectedResponseBody = ""
            + "{\n"
            + "  \"category\": \"category\"\n"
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
    public void testCreateFeedback() throws Exception {
        server.enqueue(new MockResponse()
            .setResponseCode(200)
            .setBody("{\"feedbackId\":{\"referenceId\":\"feedback-0\",\"appId\":\"myapp\",\"organizationId\":\"acme\",\"agentId\":\"support\",\"type\":\"FEEDBACK\"},\"conversationId\":{\"referenceId\":\"conversation-0\",\"appId\":\"myapp\",\"organizationId\":\"acme\",\"agentId\":\"support\",\"type\":\"CONVERSATION\"},\"conversationMessageId\":{\"referenceId\":\"message-1\",\"appId\":\"myapp\",\"organizationId\":\"acme\",\"agentId\":\"support\",\"type\":\"CONVERSATION_MESSAGE\"},\"userId\":{\"referenceId\":\"user-0\",\"appId\":\"myapp\",\"organizationId\":\"acme\",\"agentId\":\"support\",\"type\":\"USER\"},\"type\":\"THUMBS_UP\",\"text\":\"Great answer!\"}"));
        Feedback response = client.conversation().createFeedback(
            FeedbackRequest
                .builder()
                .feedbackId(
                    EntityIdBase
                        .builder()
                        .referenceId("feedback-0")
                        .build()
                )
                .conversationId(
                    EntityIdBase
                        .builder()
                        .referenceId("conversation-0")
                        .build()
                )
                .conversationMessageId(
                    EntityIdBase
                        .builder()
                        .referenceId("message-1")
                        .build()
                )
                .type(FeedbackType.THUMBS_UP)
                .userId(
                    EntityIdBase
                        .builder()
                        .referenceId("user-0")
                        .build()
                )
                .text("Great answer!")
                .build()
        );
        RecordedRequest request = server.takeRequest();
        Assertions.assertNotNull(request);
        Assertions.assertEquals("POST", request.getMethod());
        // Validate request body
        String actualRequestBody = request.getBody().readUtf8();
        String expectedRequestBody = ""
            + "{\n"
            + "  \"feedbackId\": {\n"
            + "    \"referenceId\": \"feedback-0\"\n"
            + "  },\n"
            + "  \"userId\": {\n"
            + "    \"referenceId\": \"user-0\"\n"
            + "  },\n"
            + "  \"conversationId\": {\n"
            + "    \"referenceId\": \"conversation-0\"\n"
            + "  },\n"
            + "  \"conversationMessageId\": {\n"
            + "    \"referenceId\": \"message-1\"\n"
            + "  },\n"
            + "  \"type\": \"THUMBS_UP\",\n"
            + "  \"text\": \"Great answer!\"\n"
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
            + "  \"feedbackId\": {\n"
            + "    \"referenceId\": \"feedback-0\",\n"
            + "    \"appId\": \"myapp\",\n"
            + "    \"organizationId\": \"acme\",\n"
            + "    \"agentId\": \"support\",\n"
            + "    \"type\": \"FEEDBACK\"\n"
            + "  },\n"
            + "  \"conversationId\": {\n"
            + "    \"referenceId\": \"conversation-0\",\n"
            + "    \"appId\": \"myapp\",\n"
            + "    \"organizationId\": \"acme\",\n"
            + "    \"agentId\": \"support\",\n"
            + "    \"type\": \"CONVERSATION\"\n"
            + "  },\n"
            + "  \"conversationMessageId\": {\n"
            + "    \"referenceId\": \"message-1\",\n"
            + "    \"appId\": \"myapp\",\n"
            + "    \"organizationId\": \"acme\",\n"
            + "    \"agentId\": \"support\",\n"
            + "    \"type\": \"CONVERSATION_MESSAGE\"\n"
            + "  },\n"
            + "  \"userId\": {\n"
            + "    \"referenceId\": \"user-0\",\n"
            + "    \"appId\": \"myapp\",\n"
            + "    \"organizationId\": \"acme\",\n"
            + "    \"agentId\": \"support\",\n"
            + "    \"type\": \"USER\"\n"
            + "  },\n"
            + "  \"type\": \"THUMBS_UP\",\n"
            + "  \"text\": \"Great answer!\"\n"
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
    public void testSubmitActionForm() throws Exception {
        server.enqueue(new MockResponse()
            .setResponseCode(200)
            .setBody("{\"messages\":[{\"type\":\"user\",\"conversationMessageId\":{\"organizationId\":\"organizationId\",\"agentId\":\"agentId\",\"type\":\"AGENT\",\"appId\":\"appId\",\"referenceId\":\"x\"},\"language\":\"language\",\"attachments\":[{\"url\":\"url\",\"sizeBytes\":1000000,\"status\":\"PENDING\",\"type\":\"type\",\"name\":\"name\"},{\"url\":\"url\",\"sizeBytes\":1000000,\"status\":\"PENDING\",\"type\":\"type\",\"name\":\"name\"}],\"agentUserId\":\"agentUserId\",\"userDisplayName\":\"userDisplayName\",\"status\":\"SENDING\",\"createdBy\":{\"mavenUserId\":{\"level\":\"AGENT\",\"organizationId\":\"organizationId\",\"agentId\":\"agentId\",\"type\":\"AGENT\",\"appId\":\"appId\",\"referenceId\":\"x\"},\"name\":\"name\",\"actingAppId\":\"actingAppId\"},\"updatedBy\":{\"mavenUserId\":{\"level\":\"AGENT\",\"organizationId\":\"organizationId\",\"agentId\":\"agentId\",\"type\":\"AGENT\",\"appId\":\"appId\",\"referenceId\":\"x\"},\"name\":\"name\",\"actingAppId\":\"actingAppId\"},\"responseState\":\"NOT_ASKED\",\"timezone\":\"timezone\",\"logic\":{\"piiRedactions\":[{\"category\":\"Name\",\"startIndex\":1,\"endIndex\":1},{\"category\":\"Name\",\"startIndex\":1,\"endIndex\":1}]},\"userId\":{\"referenceId\":\"x\"},\"text\":\"text\",\"userMessageType\":\"USER\",\"createdAt\":\"2024-01-15T09:30:00Z\",\"updatedAt\":\"2024-01-15T09:30:00Z\",\"appMetadata\":{\"appMetadata\":\"appMetadata\"}},{\"type\":\"user\",\"conversationMessageId\":{\"organizationId\":\"organizationId\",\"agentId\":\"agentId\",\"type\":\"AGENT\",\"appId\":\"appId\",\"referenceId\":\"x\"},\"language\":\"language\",\"attachments\":[{\"url\":\"url\",\"sizeBytes\":1000000,\"status\":\"PENDING\",\"type\":\"type\",\"name\":\"name\"},{\"url\":\"url\",\"sizeBytes\":1000000,\"status\":\"PENDING\",\"type\":\"type\",\"name\":\"name\"}],\"agentUserId\":\"agentUserId\",\"userDisplayName\":\"userDisplayName\",\"status\":\"SENDING\",\"createdBy\":{\"mavenUserId\":{\"level\":\"AGENT\",\"organizationId\":\"organizationId\",\"agentId\":\"agentId\",\"type\":\"AGENT\",\"appId\":\"appId\",\"referenceId\":\"x\"},\"name\":\"name\",\"actingAppId\":\"actingAppId\"},\"updatedBy\":{\"mavenUserId\":{\"level\":\"AGENT\",\"organizationId\":\"organizationId\",\"agentId\":\"agentId\",\"type\":\"AGENT\",\"appId\":\"appId\",\"referenceId\":\"x\"},\"name\":\"name\",\"actingAppId\":\"actingAppId\"},\"responseState\":\"NOT_ASKED\",\"timezone\":\"timezone\",\"logic\":{\"piiRedactions\":[{\"category\":\"Name\",\"startIndex\":1,\"endIndex\":1},{\"category\":\"Name\",\"startIndex\":1,\"endIndex\":1}]},\"userId\":{\"referenceId\":\"x\"},\"text\":\"text\",\"userMessageType\":\"USER\",\"createdAt\":\"2024-01-15T09:30:00Z\",\"updatedAt\":\"2024-01-15T09:30:00Z\",\"appMetadata\":{\"appMetadata\":\"appMetadata\"}}],\"attachments\":[{\"url\":\"url\",\"sizeBytes\":1000000,\"status\":\"PENDING\",\"type\":\"type\",\"name\":\"name\"},{\"url\":\"url\",\"sizeBytes\":1000000,\"status\":\"PENDING\",\"type\":\"type\",\"name\":\"name\"}],\"audience\":{\"type\":\"allUsers\"},\"responseConfig\":{\"capabilities\":[\"MARKDOWN\",\"MARKDOWN\"],\"isCopilot\":true,\"responseLength\":\"SHORT\",\"preferredLanguage\":\"preferredLanguage\",\"contextFilter\":{\"scopeType\":\"byEntities\",\"entities\":[{\"entityId\":{\"organizationId\":\"organizationId\",\"agentId\":\"agentId\",\"type\":\"AGENT\",\"appId\":\"appId\",\"referenceId\":\"x\"},\"scopeEntityId\":{\"organizationId\":\"organizationId\",\"agentId\":\"agentId\",\"type\":\"AGENT\",\"appId\":\"appId\",\"referenceId\":\"x\"}}]}},\"subject\":\"subject\",\"url\":\"url\",\"createdAt\":\"2024-01-15T09:30:00Z\",\"updatedAt\":\"2024-01-15T09:30:00Z\",\"createdBy\":{\"mavenUserId\":{\"level\":\"AGENT\",\"organizationId\":\"organizationId\",\"agentId\":\"agentId\",\"type\":\"AGENT\",\"appId\":\"appId\",\"referenceId\":\"x\"},\"name\":\"name\",\"actingAppId\":\"actingAppId\"},\"updatedBy\":{\"mavenUserId\":{\"level\":\"AGENT\",\"organizationId\":\"organizationId\",\"agentId\":\"agentId\",\"type\":\"AGENT\",\"appId\":\"appId\",\"referenceId\":\"x\"},\"name\":\"name\",\"actingAppId\":\"actingAppId\"},\"tags\":[\"tags\"],\"metadata\":{\"metadata\":\"metadata\"},\"allMetadata\":{\"allMetadata\":{\"allMetadata\":\"allMetadata\"}},\"conversationId\":{\"organizationId\":\"organizationId\",\"agentId\":\"agentId\",\"type\":\"AGENT\",\"appId\":\"appId\",\"referenceId\":\"x\"},\"analysis\":{\"userRequest\":\"userRequest\",\"agentResponse\":\"agentResponse\",\"resolutionStatus\":\"UNKNOWN\",\"category\":\"category\",\"sentiment\":\"POSITIVE\",\"quality\":\"GOOD\",\"qualityReason\":\"MISSING_KNOWLEDGE\",\"resolvedByMaven\":true,\"primaryLanguage\":\"primaryLanguage\",\"predictedNps\":1.1,\"csat\":1.1,\"intelligentFieldValues\":[{\"fieldId\":{\"organizationId\":\"organizationId\",\"agentId\":\"agentId\",\"type\":\"AGENT\",\"appId\":\"appId\",\"referenceId\":\"x\"},\"name\":\"name\",\"entityId\":{\"organizationId\":\"organizationId\",\"agentId\":\"agentId\",\"type\":\"AGENT\",\"appId\":\"appId\",\"referenceId\":\"x\"},\"value\":{\"key\":\"value\"},\"confidence\":1.1,\"rationale\":\"rationale\",\"createdAt\":\"2024-01-15T09:30:00Z\",\"createdBy\":{\"mavenUserId\":{\"level\":\"AGENT\",\"organizationId\":\"organizationId\",\"agentId\":\"agentId\",\"type\":\"AGENT\",\"appId\":\"appId\",\"referenceId\":\"x\"},\"name\":\"name\",\"actingAppId\":\"actingAppId\"}},{\"fieldId\":{\"organizationId\":\"organizationId\",\"agentId\":\"agentId\",\"type\":\"AGENT\",\"appId\":\"appId\",\"referenceId\":\"x\"},\"name\":\"name\",\"entityId\":{\"organizationId\":\"organizationId\",\"agentId\":\"agentId\",\"type\":\"AGENT\",\"appId\":\"appId\",\"referenceId\":\"x\"},\"value\":{\"key\":\"value\"},\"confidence\":1.1,\"rationale\":\"rationale\",\"createdAt\":\"2024-01-15T09:30:00Z\",\"createdBy\":{\"mavenUserId\":{\"level\":\"AGENT\",\"organizationId\":\"organizationId\",\"agentId\":\"agentId\",\"type\":\"AGENT\",\"appId\":\"appId\",\"referenceId\":\"x\"},\"name\":\"name\",\"actingAppId\":\"actingAppId\"}}]},\"summary\":{\"actionIds\":[{\"type\":\"AGENT\",\"appId\":\"appId\",\"referenceId\":\"x\"},{\"type\":\"AGENT\",\"appId\":\"appId\",\"referenceId\":\"x\"}],\"incompleteActionIds\":[{\"type\":\"AGENT\",\"appId\":\"appId\",\"referenceId\":\"x\"},{\"type\":\"AGENT\",\"appId\":\"appId\",\"referenceId\":\"x\"}],\"matchedCharterIds\":[{\"type\":\"AGENT\",\"appId\":\"appId\",\"referenceId\":\"x\"},{\"type\":\"AGENT\",\"appId\":\"appId\",\"referenceId\":\"x\"}],\"matchedCharterNames\":[\"matchedCharterNames\",\"matchedCharterNames\"],\"matchedSegmentedCharterNames\":[\"matchedSegmentedCharterNames\",\"matchedSegmentedCharterNames\"],\"insertCount\":1,\"thumbsUpCount\":1,\"thumbsDownCount\":1,\"handoffCount\":1,\"userMessageCount\":1,\"botMessageCount\":1,\"csat\":1.1,\"handleTime\":1000000,\"humanAgentResponseDelay\":1000000,\"humanAgents\":[\"humanAgents\",\"humanAgents\"],\"humanAgentsWithInserts\":[\"humanAgentsWithInserts\",\"humanAgentsWithInserts\"],\"users\":[\"users\",\"users\"],\"userIdentifiers\":[\"userIdentifiers\",\"userIdentifiers\"],\"lastUserMessage\":\"lastUserMessage\",\"lastBotMessage\":\"lastBotMessage\",\"involvedAppIds\":[\"involvedAppIds\"]},\"deleted\":true,\"open\":true,\"llmEnabled\":true,\"simulationContext\":{\"additionalPromptText\":\"additionalPromptText\",\"persona\":\"CASUAL_BUDDY\",\"availableKnowledgeBases\":[{\"organizationId\":\"organizationId\",\"agentId\":\"agentId\",\"type\":\"AGENT\",\"appId\":\"appId\",\"referenceId\":\"x\"}],\"variantId\":{\"type\":\"AGENT\",\"appId\":\"appId\",\"referenceId\":\"x\"},\"evaluateWithCharters\":true,\"actionMocks\":[{\"actionId\":{\"type\":\"AGENT\",\"appId\":\"appId\",\"referenceId\":\"x\"},\"behavior\":{\"type\":\"fixedResponse\",\"effects\":{\"conversationMetadata\":{},\"userData\":{}},\"response\":\"response\",\"data\":{\"data\":{\"key\":\"value\"}},\"status\":\"SUCCESS\",\"errorMessage\":\"errorMessage\"}},{\"actionId\":{\"type\":\"AGENT\",\"appId\":\"appId\",\"referenceId\":\"x\"},\"behavior\":{\"type\":\"fixedResponse\",\"effects\":{\"conversationMetadata\":{},\"userData\":{}},\"response\":\"response\",\"data\":{\"data\":{\"key\":\"value\"}},\"status\":\"SUCCESS\",\"errorMessage\":\"errorMessage\"}}],\"defaultActionBehavior\":{\"type\":\"fixedResponse\",\"effects\":{\"conversationMetadata\":{\"conversationMetadata\":\"conversationMetadata\"},\"userData\":{\"data\":{}}},\"response\":\"response\",\"data\":{\"data\":{\"key\":\"value\"}},\"status\":\"SUCCESS\",\"errorMessage\":\"errorMessage\"}},\"executionMode\":\"LIVE\",\"relatedEntities\":{\"SPAWN_FROM\":[{\"organizationId\":\"organizationId\",\"agentId\":\"agentId\",\"type\":\"AGENT\",\"appId\":\"appId\",\"referenceId\":\"x\"},{\"organizationId\":\"organizationId\",\"agentId\":\"agentId\",\"type\":\"AGENT\",\"appId\":\"appId\",\"referenceId\":\"x\"}]},\"conversationMode\":\"VOICE\",\"variantId\":{\"organizationId\":\"organizationId\",\"agentId\":\"agentId\",\"type\":\"AGENT\",\"appId\":\"appId\",\"referenceId\":\"x\"}}"));
        ConversationResponse response = client.conversation().submitActionForm(
            "conversationId",
            SubmitActionFormRequest
                .builder()
                .actionFormId("actionFormId")
                .parameters(
                    new HashMap<String, ActionFormRequestParamValue>() {{
                        put("parameters", ActionFormRequestParamValue.of(new 
                        HashMap<String, Object>() {{put("key", "value");
                        }}));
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
            + "  \"actionFormId\": \"actionFormId\",\n"
            + "  \"parameters\": {\n"
            + "    \"parameters\": {\n"
            + "      \"key\": \"value\"\n"
            + "    }\n"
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
            + "  \"messages\": [\n"
            + "    {\n"
            + "      \"type\": \"user\",\n"
            + "      \"conversationMessageId\": {\n"
            + "        \"organizationId\": \"organizationId\",\n"
            + "        \"agentId\": \"agentId\",\n"
            + "        \"type\": \"AGENT\",\n"
            + "        \"appId\": \"appId\",\n"
            + "        \"referenceId\": \"x\"\n"
            + "      },\n"
            + "      \"language\": \"language\",\n"
            + "      \"attachments\": [\n"
            + "        {\n"
            + "          \"url\": \"url\",\n"
            + "          \"sizeBytes\": 1000000,\n"
            + "          \"status\": \"PENDING\",\n"
            + "          \"type\": \"type\",\n"
            + "          \"name\": \"name\"\n"
            + "        },\n"
            + "        {\n"
            + "          \"url\": \"url\",\n"
            + "          \"sizeBytes\": 1000000,\n"
            + "          \"status\": \"PENDING\",\n"
            + "          \"type\": \"type\",\n"
            + "          \"name\": \"name\"\n"
            + "        }\n"
            + "      ],\n"
            + "      \"agentUserId\": \"agentUserId\",\n"
            + "      \"userDisplayName\": \"userDisplayName\",\n"
            + "      \"status\": \"SENDING\",\n"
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
            + "      },\n"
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
            + "      },\n"
            + "      \"responseState\": \"NOT_ASKED\",\n"
            + "      \"timezone\": \"timezone\",\n"
            + "      \"logic\": {\n"
            + "        \"piiRedactions\": [\n"
            + "          {\n"
            + "            \"category\": \"Name\",\n"
            + "            \"startIndex\": 1,\n"
            + "            \"endIndex\": 1\n"
            + "          },\n"
            + "          {\n"
            + "            \"category\": \"Name\",\n"
            + "            \"startIndex\": 1,\n"
            + "            \"endIndex\": 1\n"
            + "          }\n"
            + "        ]\n"
            + "      },\n"
            + "      \"userId\": {\n"
            + "        \"referenceId\": \"x\"\n"
            + "      },\n"
            + "      \"text\": \"text\",\n"
            + "      \"userMessageType\": \"USER\",\n"
            + "      \"createdAt\": \"2024-01-15T09:30:00Z\",\n"
            + "      \"updatedAt\": \"2024-01-15T09:30:00Z\",\n"
            + "      \"appMetadata\": {\n"
            + "        \"appMetadata\": \"appMetadata\"\n"
            + "      }\n"
            + "    },\n"
            + "    {\n"
            + "      \"type\": \"user\",\n"
            + "      \"conversationMessageId\": {\n"
            + "        \"organizationId\": \"organizationId\",\n"
            + "        \"agentId\": \"agentId\",\n"
            + "        \"type\": \"AGENT\",\n"
            + "        \"appId\": \"appId\",\n"
            + "        \"referenceId\": \"x\"\n"
            + "      },\n"
            + "      \"language\": \"language\",\n"
            + "      \"attachments\": [\n"
            + "        {\n"
            + "          \"url\": \"url\",\n"
            + "          \"sizeBytes\": 1000000,\n"
            + "          \"status\": \"PENDING\",\n"
            + "          \"type\": \"type\",\n"
            + "          \"name\": \"name\"\n"
            + "        },\n"
            + "        {\n"
            + "          \"url\": \"url\",\n"
            + "          \"sizeBytes\": 1000000,\n"
            + "          \"status\": \"PENDING\",\n"
            + "          \"type\": \"type\",\n"
            + "          \"name\": \"name\"\n"
            + "        }\n"
            + "      ],\n"
            + "      \"agentUserId\": \"agentUserId\",\n"
            + "      \"userDisplayName\": \"userDisplayName\",\n"
            + "      \"status\": \"SENDING\",\n"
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
            + "      },\n"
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
            + "      },\n"
            + "      \"responseState\": \"NOT_ASKED\",\n"
            + "      \"timezone\": \"timezone\",\n"
            + "      \"logic\": {\n"
            + "        \"piiRedactions\": [\n"
            + "          {\n"
            + "            \"category\": \"Name\",\n"
            + "            \"startIndex\": 1,\n"
            + "            \"endIndex\": 1\n"
            + "          },\n"
            + "          {\n"
            + "            \"category\": \"Name\",\n"
            + "            \"startIndex\": 1,\n"
            + "            \"endIndex\": 1\n"
            + "          }\n"
            + "        ]\n"
            + "      },\n"
            + "      \"userId\": {\n"
            + "        \"referenceId\": \"x\"\n"
            + "      },\n"
            + "      \"text\": \"text\",\n"
            + "      \"userMessageType\": \"USER\",\n"
            + "      \"createdAt\": \"2024-01-15T09:30:00Z\",\n"
            + "      \"updatedAt\": \"2024-01-15T09:30:00Z\",\n"
            + "      \"appMetadata\": {\n"
            + "        \"appMetadata\": \"appMetadata\"\n"
            + "      }\n"
            + "    }\n"
            + "  ],\n"
            + "  \"attachments\": [\n"
            + "    {\n"
            + "      \"url\": \"url\",\n"
            + "      \"sizeBytes\": 1000000,\n"
            + "      \"status\": \"PENDING\",\n"
            + "      \"type\": \"type\",\n"
            + "      \"name\": \"name\"\n"
            + "    },\n"
            + "    {\n"
            + "      \"url\": \"url\",\n"
            + "      \"sizeBytes\": 1000000,\n"
            + "      \"status\": \"PENDING\",\n"
            + "      \"type\": \"type\",\n"
            + "      \"name\": \"name\"\n"
            + "    }\n"
            + "  ],\n"
            + "  \"audience\": {\n"
            + "    \"type\": \"allUsers\"\n"
            + "  },\n"
            + "  \"responseConfig\": {\n"
            + "    \"capabilities\": [\n"
            + "      \"MARKDOWN\",\n"
            + "      \"MARKDOWN\"\n"
            + "    ],\n"
            + "    \"isCopilot\": true,\n"
            + "    \"responseLength\": \"SHORT\",\n"
            + "    \"preferredLanguage\": \"preferredLanguage\",\n"
            + "    \"contextFilter\": {\n"
            + "      \"scopeType\": \"byEntities\",\n"
            + "      \"entities\": [\n"
            + "        {\n"
            + "          \"entityId\": {\n"
            + "            \"organizationId\": \"organizationId\",\n"
            + "            \"agentId\": \"agentId\",\n"
            + "            \"type\": \"AGENT\",\n"
            + "            \"appId\": \"appId\",\n"
            + "            \"referenceId\": \"x\"\n"
            + "          },\n"
            + "          \"scopeEntityId\": {\n"
            + "            \"organizationId\": \"organizationId\",\n"
            + "            \"agentId\": \"agentId\",\n"
            + "            \"type\": \"AGENT\",\n"
            + "            \"appId\": \"appId\",\n"
            + "            \"referenceId\": \"x\"\n"
            + "          }\n"
            + "        }\n"
            + "      ]\n"
            + "    }\n"
            + "  },\n"
            + "  \"subject\": \"subject\",\n"
            + "  \"url\": \"url\",\n"
            + "  \"createdAt\": \"2024-01-15T09:30:00Z\",\n"
            + "  \"updatedAt\": \"2024-01-15T09:30:00Z\",\n"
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
            + "  },\n"
            + "  \"tags\": [\n"
            + "    \"tags\"\n"
            + "  ],\n"
            + "  \"metadata\": {\n"
            + "    \"metadata\": \"metadata\"\n"
            + "  },\n"
            + "  \"allMetadata\": {\n"
            + "    \"allMetadata\": {\n"
            + "      \"allMetadata\": \"allMetadata\"\n"
            + "    }\n"
            + "  },\n"
            + "  \"conversationId\": {\n"
            + "    \"organizationId\": \"organizationId\",\n"
            + "    \"agentId\": \"agentId\",\n"
            + "    \"type\": \"AGENT\",\n"
            + "    \"appId\": \"appId\",\n"
            + "    \"referenceId\": \"x\"\n"
            + "  },\n"
            + "  \"analysis\": {\n"
            + "    \"userRequest\": \"userRequest\",\n"
            + "    \"agentResponse\": \"agentResponse\",\n"
            + "    \"resolutionStatus\": \"UNKNOWN\",\n"
            + "    \"category\": \"category\",\n"
            + "    \"sentiment\": \"POSITIVE\",\n"
            + "    \"quality\": \"GOOD\",\n"
            + "    \"qualityReason\": \"MISSING_KNOWLEDGE\",\n"
            + "    \"resolvedByMaven\": true,\n"
            + "    \"primaryLanguage\": \"primaryLanguage\",\n"
            + "    \"predictedNps\": 1.1,\n"
            + "    \"csat\": 1.1,\n"
            + "    \"intelligentFieldValues\": [\n"
            + "      {\n"
            + "        \"fieldId\": {\n"
            + "          \"organizationId\": \"organizationId\",\n"
            + "          \"agentId\": \"agentId\",\n"
            + "          \"type\": \"AGENT\",\n"
            + "          \"appId\": \"appId\",\n"
            + "          \"referenceId\": \"x\"\n"
            + "        },\n"
            + "        \"name\": \"name\",\n"
            + "        \"entityId\": {\n"
            + "          \"organizationId\": \"organizationId\",\n"
            + "          \"agentId\": \"agentId\",\n"
            + "          \"type\": \"AGENT\",\n"
            + "          \"appId\": \"appId\",\n"
            + "          \"referenceId\": \"x\"\n"
            + "        },\n"
            + "        \"value\": {\n"
            + "          \"key\": \"value\"\n"
            + "        },\n"
            + "        \"confidence\": 1.1,\n"
            + "        \"rationale\": \"rationale\",\n"
            + "        \"createdAt\": \"2024-01-15T09:30:00Z\",\n"
            + "        \"createdBy\": {\n"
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
            + "      },\n"
            + "      {\n"
            + "        \"fieldId\": {\n"
            + "          \"organizationId\": \"organizationId\",\n"
            + "          \"agentId\": \"agentId\",\n"
            + "          \"type\": \"AGENT\",\n"
            + "          \"appId\": \"appId\",\n"
            + "          \"referenceId\": \"x\"\n"
            + "        },\n"
            + "        \"name\": \"name\",\n"
            + "        \"entityId\": {\n"
            + "          \"organizationId\": \"organizationId\",\n"
            + "          \"agentId\": \"agentId\",\n"
            + "          \"type\": \"AGENT\",\n"
            + "          \"appId\": \"appId\",\n"
            + "          \"referenceId\": \"x\"\n"
            + "        },\n"
            + "        \"value\": {\n"
            + "          \"key\": \"value\"\n"
            + "        },\n"
            + "        \"confidence\": 1.1,\n"
            + "        \"rationale\": \"rationale\",\n"
            + "        \"createdAt\": \"2024-01-15T09:30:00Z\",\n"
            + "        \"createdBy\": {\n"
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
            + "    ]\n"
            + "  },\n"
            + "  \"summary\": {\n"
            + "    \"actionIds\": [\n"
            + "      {\n"
            + "        \"type\": \"AGENT\",\n"
            + "        \"appId\": \"appId\",\n"
            + "        \"referenceId\": \"x\"\n"
            + "      },\n"
            + "      {\n"
            + "        \"type\": \"AGENT\",\n"
            + "        \"appId\": \"appId\",\n"
            + "        \"referenceId\": \"x\"\n"
            + "      }\n"
            + "    ],\n"
            + "    \"incompleteActionIds\": [\n"
            + "      {\n"
            + "        \"type\": \"AGENT\",\n"
            + "        \"appId\": \"appId\",\n"
            + "        \"referenceId\": \"x\"\n"
            + "      },\n"
            + "      {\n"
            + "        \"type\": \"AGENT\",\n"
            + "        \"appId\": \"appId\",\n"
            + "        \"referenceId\": \"x\"\n"
            + "      }\n"
            + "    ],\n"
            + "    \"matchedCharterIds\": [\n"
            + "      {\n"
            + "        \"type\": \"AGENT\",\n"
            + "        \"appId\": \"appId\",\n"
            + "        \"referenceId\": \"x\"\n"
            + "      },\n"
            + "      {\n"
            + "        \"type\": \"AGENT\",\n"
            + "        \"appId\": \"appId\",\n"
            + "        \"referenceId\": \"x\"\n"
            + "      }\n"
            + "    ],\n"
            + "    \"matchedCharterNames\": [\n"
            + "      \"matchedCharterNames\",\n"
            + "      \"matchedCharterNames\"\n"
            + "    ],\n"
            + "    \"matchedSegmentedCharterNames\": [\n"
            + "      \"matchedSegmentedCharterNames\",\n"
            + "      \"matchedSegmentedCharterNames\"\n"
            + "    ],\n"
            + "    \"insertCount\": 1,\n"
            + "    \"thumbsUpCount\": 1,\n"
            + "    \"thumbsDownCount\": 1,\n"
            + "    \"handoffCount\": 1,\n"
            + "    \"userMessageCount\": 1,\n"
            + "    \"botMessageCount\": 1,\n"
            + "    \"csat\": 1.1,\n"
            + "    \"handleTime\": 1000000,\n"
            + "    \"humanAgentResponseDelay\": 1000000,\n"
            + "    \"humanAgents\": [\n"
            + "      \"humanAgents\",\n"
            + "      \"humanAgents\"\n"
            + "    ],\n"
            + "    \"humanAgentsWithInserts\": [\n"
            + "      \"humanAgentsWithInserts\",\n"
            + "      \"humanAgentsWithInserts\"\n"
            + "    ],\n"
            + "    \"users\": [\n"
            + "      \"users\",\n"
            + "      \"users\"\n"
            + "    ],\n"
            + "    \"userIdentifiers\": [\n"
            + "      \"userIdentifiers\",\n"
            + "      \"userIdentifiers\"\n"
            + "    ],\n"
            + "    \"lastUserMessage\": \"lastUserMessage\",\n"
            + "    \"lastBotMessage\": \"lastBotMessage\",\n"
            + "    \"involvedAppIds\": [\n"
            + "      \"involvedAppIds\"\n"
            + "    ]\n"
            + "  },\n"
            + "  \"deleted\": true,\n"
            + "  \"open\": true,\n"
            + "  \"llmEnabled\": true,\n"
            + "  \"simulationContext\": {\n"
            + "    \"additionalPromptText\": \"additionalPromptText\",\n"
            + "    \"persona\": \"CASUAL_BUDDY\",\n"
            + "    \"availableKnowledgeBases\": [\n"
            + "      {\n"
            + "        \"organizationId\": \"organizationId\",\n"
            + "        \"agentId\": \"agentId\",\n"
            + "        \"type\": \"AGENT\",\n"
            + "        \"appId\": \"appId\",\n"
            + "        \"referenceId\": \"x\"\n"
            + "      }\n"
            + "    ],\n"
            + "    \"variantId\": {\n"
            + "      \"type\": \"AGENT\",\n"
            + "      \"appId\": \"appId\",\n"
            + "      \"referenceId\": \"x\"\n"
            + "    },\n"
            + "    \"evaluateWithCharters\": true,\n"
            + "    \"actionMocks\": [\n"
            + "      {\n"
            + "        \"actionId\": {\n"
            + "          \"type\": \"AGENT\",\n"
            + "          \"appId\": \"appId\",\n"
            + "          \"referenceId\": \"x\"\n"
            + "        },\n"
            + "        \"behavior\": {\n"
            + "          \"type\": \"fixedResponse\",\n"
            + "          \"effects\": {\n"
            + "            \"conversationMetadata\": {},\n"
            + "            \"userData\": {}\n"
            + "          },\n"
            + "          \"response\": \"response\",\n"
            + "          \"data\": {\n"
            + "            \"data\": {\n"
            + "              \"key\": \"value\"\n"
            + "            }\n"
            + "          },\n"
            + "          \"status\": \"SUCCESS\",\n"
            + "          \"errorMessage\": \"errorMessage\"\n"
            + "        }\n"
            + "      },\n"
            + "      {\n"
            + "        \"actionId\": {\n"
            + "          \"type\": \"AGENT\",\n"
            + "          \"appId\": \"appId\",\n"
            + "          \"referenceId\": \"x\"\n"
            + "        },\n"
            + "        \"behavior\": {\n"
            + "          \"type\": \"fixedResponse\",\n"
            + "          \"effects\": {\n"
            + "            \"conversationMetadata\": {},\n"
            + "            \"userData\": {}\n"
            + "          },\n"
            + "          \"response\": \"response\",\n"
            + "          \"data\": {\n"
            + "            \"data\": {\n"
            + "              \"key\": \"value\"\n"
            + "            }\n"
            + "          },\n"
            + "          \"status\": \"SUCCESS\",\n"
            + "          \"errorMessage\": \"errorMessage\"\n"
            + "        }\n"
            + "      }\n"
            + "    ],\n"
            + "    \"defaultActionBehavior\": {\n"
            + "      \"type\": \"fixedResponse\",\n"
            + "      \"effects\": {\n"
            + "        \"conversationMetadata\": {\n"
            + "          \"conversationMetadata\": \"conversationMetadata\"\n"
            + "        },\n"
            + "        \"userData\": {\n"
            + "          \"data\": {}\n"
            + "        }\n"
            + "      },\n"
            + "      \"response\": \"response\",\n"
            + "      \"data\": {\n"
            + "        \"data\": {\n"
            + "          \"key\": \"value\"\n"
            + "        }\n"
            + "      },\n"
            + "      \"status\": \"SUCCESS\",\n"
            + "      \"errorMessage\": \"errorMessage\"\n"
            + "    }\n"
            + "  },\n"
            + "  \"executionMode\": \"LIVE\",\n"
            + "  \"relatedEntities\": {\n"
            + "    \"SPAWN_FROM\": [\n"
            + "      {\n"
            + "        \"organizationId\": \"organizationId\",\n"
            + "        \"agentId\": \"agentId\",\n"
            + "        \"type\": \"AGENT\",\n"
            + "        \"appId\": \"appId\",\n"
            + "        \"referenceId\": \"x\"\n"
            + "      },\n"
            + "      {\n"
            + "        \"organizationId\": \"organizationId\",\n"
            + "        \"agentId\": \"agentId\",\n"
            + "        \"type\": \"AGENT\",\n"
            + "        \"appId\": \"appId\",\n"
            + "        \"referenceId\": \"x\"\n"
            + "      }\n"
            + "    ]\n"
            + "  },\n"
            + "  \"conversationMode\": \"VOICE\",\n"
            + "  \"variantId\": {\n"
            + "    \"organizationId\": \"organizationId\",\n"
            + "    \"agentId\": \"agentId\",\n"
            + "    \"type\": \"AGENT\",\n"
            + "    \"appId\": \"appId\",\n"
            + "    \"referenceId\": \"x\"\n"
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
    public void testAddConversationMetadata() throws Exception {
        server.enqueue(new MockResponse()
            .setResponseCode(200)
            .setBody("{\"string\":\"string\"}"));
        Map<String, String> response = client.conversation().addConversationMetadata(
            "conversationId",
            new HashMap<String, String>() {{
                put("string", "string");
            }}
        );
        RecordedRequest request = server.takeRequest();
        Assertions.assertNotNull(request);
        Assertions.assertEquals("POST", request.getMethod());
        // Validate request body
        String actualRequestBody = request.getBody().readUtf8();
        String expectedRequestBody = ""
            + "{\n"
            + "  \"string\": \"string\"\n"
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
            + "  \"string\": \"string\"\n"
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
    public void testUpdateConversationMetadata() throws Exception {
        server.enqueue(new MockResponse()
            .setResponseCode(200)
            .setBody("{\"metadata\":{\"myapp\":{\"key\":\"newValue\"},\"conversation-owning-app\":{\"existingKey\":\"existingValue\"}}}"));
        ConversationMetadata response = client.conversation().updateConversationMetadata(
            "conversation-0",
            UpdateMetadataRequest
                .builder()
                .values(
                    new HashMap<String, String>() {{
                        put("key", "newValue");
                    }}
                )
                .appId("conversation-owning-app")
                .build()
        );
        RecordedRequest request = server.takeRequest();
        Assertions.assertNotNull(request);
        Assertions.assertEquals("PUT", request.getMethod());
        // Validate request body
        String actualRequestBody = request.getBody().readUtf8();
        String expectedRequestBody = ""
            + "{\n"
            + "  \"appId\": \"conversation-owning-app\",\n"
            + "  \"values\": {\n"
            + "    \"key\": \"newValue\"\n"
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
            + "  \"metadata\": {\n"
            + "    \"myapp\": {\n"
            + "      \"key\": \"newValue\"\n"
            + "    },\n"
            + "    \"conversation-owning-app\": {\n"
            + "      \"existingKey\": \"existingValue\"\n"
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
    public void testSearch() throws Exception {
        server.enqueue(new MockResponse()
            .setResponseCode(200)
            .setBody("{\"conversations\":[{\"responseConfig\":{\"capabilities\":[\"MARKDOWN\",\"MARKDOWN\"],\"isCopilot\":true,\"responseLength\":\"SHORT\",\"preferredLanguage\":\"preferredLanguage\",\"contextFilter\":{\"scopeType\":\"byEntities\",\"entities\":[{\"entityId\":{\"organizationId\":\"organizationId\",\"agentId\":\"agentId\",\"type\":\"AGENT\",\"appId\":\"appId\",\"referenceId\":\"x\"}}]}},\"subject\":\"subject\",\"url\":\"url\",\"createdAt\":\"2024-01-15T09:30:00Z\",\"updatedAt\":\"2024-01-15T09:30:00Z\",\"createdBy\":{\"mavenUserId\":{\"level\":\"AGENT\",\"organizationId\":\"organizationId\",\"agentId\":\"agentId\",\"type\":\"AGENT\",\"appId\":\"appId\",\"referenceId\":\"x\"},\"name\":\"name\",\"actingAppId\":\"actingAppId\"},\"updatedBy\":{\"mavenUserId\":{\"level\":\"AGENT\",\"organizationId\":\"organizationId\",\"agentId\":\"agentId\",\"type\":\"AGENT\",\"appId\":\"appId\",\"referenceId\":\"x\"},\"name\":\"name\",\"actingAppId\":\"actingAppId\"},\"tags\":[\"tags\"],\"metadata\":{\"metadata\":\"metadata\"},\"allMetadata\":{\"allMetadata\":{\"allMetadata\":\"allMetadata\"}},\"conversationId\":{\"organizationId\":\"organizationId\",\"agentId\":\"agentId\",\"type\":\"AGENT\",\"appId\":\"appId\",\"referenceId\":\"x\"},\"analysis\":{\"userRequest\":\"userRequest\",\"agentResponse\":\"agentResponse\",\"resolutionStatus\":\"UNKNOWN\",\"category\":\"category\",\"sentiment\":\"POSITIVE\",\"quality\":\"GOOD\",\"qualityReason\":\"MISSING_KNOWLEDGE\",\"resolvedByMaven\":true,\"primaryLanguage\":\"primaryLanguage\",\"predictedNps\":1.1,\"csat\":1.1,\"intelligentFieldValues\":[{\"fieldId\":{\"organizationId\":\"organizationId\",\"agentId\":\"agentId\",\"type\":\"AGENT\",\"appId\":\"appId\",\"referenceId\":\"x\"},\"name\":\"name\",\"entityId\":{\"organizationId\":\"organizationId\",\"agentId\":\"agentId\",\"type\":\"AGENT\",\"appId\":\"appId\",\"referenceId\":\"x\"},\"value\":{\"key\":\"value\"},\"confidence\":1.1,\"rationale\":\"rationale\",\"createdAt\":\"2024-01-15T09:30:00Z\",\"createdBy\":{\"name\":\"name\",\"actingAppId\":\"actingAppId\"}},{\"fieldId\":{\"organizationId\":\"organizationId\",\"agentId\":\"agentId\",\"type\":\"AGENT\",\"appId\":\"appId\",\"referenceId\":\"x\"},\"name\":\"name\",\"entityId\":{\"organizationId\":\"organizationId\",\"agentId\":\"agentId\",\"type\":\"AGENT\",\"appId\":\"appId\",\"referenceId\":\"x\"},\"value\":{\"key\":\"value\"},\"confidence\":1.1,\"rationale\":\"rationale\",\"createdAt\":\"2024-01-15T09:30:00Z\",\"createdBy\":{\"name\":\"name\",\"actingAppId\":\"actingAppId\"}}]},\"summary\":{\"actionIds\":[{\"type\":\"AGENT\",\"appId\":\"appId\",\"referenceId\":\"x\"},{\"type\":\"AGENT\",\"appId\":\"appId\",\"referenceId\":\"x\"}],\"incompleteActionIds\":[{\"type\":\"AGENT\",\"appId\":\"appId\",\"referenceId\":\"x\"},{\"type\":\"AGENT\",\"appId\":\"appId\",\"referenceId\":\"x\"}],\"matchedCharterIds\":[{\"type\":\"AGENT\",\"appId\":\"appId\",\"referenceId\":\"x\"},{\"type\":\"AGENT\",\"appId\":\"appId\",\"referenceId\":\"x\"}],\"matchedCharterNames\":[\"matchedCharterNames\",\"matchedCharterNames\"],\"matchedSegmentedCharterNames\":[\"matchedSegmentedCharterNames\",\"matchedSegmentedCharterNames\"],\"insertCount\":1,\"thumbsUpCount\":1,\"thumbsDownCount\":1,\"handoffCount\":1,\"userMessageCount\":1,\"botMessageCount\":1,\"csat\":1.1,\"handleTime\":1000000,\"humanAgentResponseDelay\":1000000,\"humanAgents\":[\"humanAgents\",\"humanAgents\"],\"humanAgentsWithInserts\":[\"humanAgentsWithInserts\",\"humanAgentsWithInserts\"],\"users\":[\"users\",\"users\"],\"userIdentifiers\":[\"userIdentifiers\",\"userIdentifiers\"],\"lastUserMessage\":\"lastUserMessage\",\"lastBotMessage\":\"lastBotMessage\",\"involvedAppIds\":[\"involvedAppIds\"]},\"deleted\":true,\"open\":true,\"llmEnabled\":true,\"simulationContext\":{\"additionalPromptText\":\"additionalPromptText\",\"persona\":\"CASUAL_BUDDY\",\"availableKnowledgeBases\":[{\"organizationId\":\"organizationId\",\"agentId\":\"agentId\",\"type\":\"AGENT\",\"appId\":\"appId\",\"referenceId\":\"x\"}],\"variantId\":{\"type\":\"AGENT\",\"appId\":\"appId\",\"referenceId\":\"x\"},\"evaluateWithCharters\":true,\"actionMocks\":[{\"actionId\":{\"type\":\"AGENT\",\"appId\":\"appId\",\"referenceId\":\"x\"},\"behavior\":{\"type\":\"fixedResponse\",\"effects\":{},\"response\":\"response\",\"data\":{},\"status\":\"SUCCESS\",\"errorMessage\":\"errorMessage\"}},{\"actionId\":{\"type\":\"AGENT\",\"appId\":\"appId\",\"referenceId\":\"x\"},\"behavior\":{\"type\":\"fixedResponse\",\"effects\":{},\"response\":\"response\",\"data\":{},\"status\":\"SUCCESS\",\"errorMessage\":\"errorMessage\"}}],\"defaultActionBehavior\":{\"type\":\"fixedResponse\",\"effects\":{\"conversationMetadata\":{},\"userData\":{}},\"response\":\"response\",\"data\":{\"data\":{\"key\":\"value\"}},\"status\":\"SUCCESS\",\"errorMessage\":\"errorMessage\"}},\"executionMode\":\"LIVE\",\"relatedEntities\":{\"SPAWN_FROM\":[{\"organizationId\":\"organizationId\",\"agentId\":\"agentId\",\"type\":\"AGENT\",\"appId\":\"appId\",\"referenceId\":\"x\"},{\"organizationId\":\"organizationId\",\"agentId\":\"agentId\",\"type\":\"AGENT\",\"appId\":\"appId\",\"referenceId\":\"x\"}]},\"conversationMode\":\"VOICE\",\"variantId\":{\"organizationId\":\"organizationId\",\"agentId\":\"agentId\",\"type\":\"AGENT\",\"appId\":\"appId\",\"referenceId\":\"x\"}},{\"responseConfig\":{\"capabilities\":[\"MARKDOWN\",\"MARKDOWN\"],\"isCopilot\":true,\"responseLength\":\"SHORT\",\"preferredLanguage\":\"preferredLanguage\",\"contextFilter\":{\"scopeType\":\"byEntities\",\"entities\":[{\"entityId\":{\"organizationId\":\"organizationId\",\"agentId\":\"agentId\",\"type\":\"AGENT\",\"appId\":\"appId\",\"referenceId\":\"x\"}}]}},\"subject\":\"subject\",\"url\":\"url\",\"createdAt\":\"2024-01-15T09:30:00Z\",\"updatedAt\":\"2024-01-15T09:30:00Z\",\"createdBy\":{\"mavenUserId\":{\"level\":\"AGENT\",\"organizationId\":\"organizationId\",\"agentId\":\"agentId\",\"type\":\"AGENT\",\"appId\":\"appId\",\"referenceId\":\"x\"},\"name\":\"name\",\"actingAppId\":\"actingAppId\"},\"updatedBy\":{\"mavenUserId\":{\"level\":\"AGENT\",\"organizationId\":\"organizationId\",\"agentId\":\"agentId\",\"type\":\"AGENT\",\"appId\":\"appId\",\"referenceId\":\"x\"},\"name\":\"name\",\"actingAppId\":\"actingAppId\"},\"tags\":[\"tags\"],\"metadata\":{\"metadata\":\"metadata\"},\"allMetadata\":{\"allMetadata\":{\"allMetadata\":\"allMetadata\"}},\"conversationId\":{\"organizationId\":\"organizationId\",\"agentId\":\"agentId\",\"type\":\"AGENT\",\"appId\":\"appId\",\"referenceId\":\"x\"},\"analysis\":{\"userRequest\":\"userRequest\",\"agentResponse\":\"agentResponse\",\"resolutionStatus\":\"UNKNOWN\",\"category\":\"category\",\"sentiment\":\"POSITIVE\",\"quality\":\"GOOD\",\"qualityReason\":\"MISSING_KNOWLEDGE\",\"resolvedByMaven\":true,\"primaryLanguage\":\"primaryLanguage\",\"predictedNps\":1.1,\"csat\":1.1,\"intelligentFieldValues\":[{\"fieldId\":{\"organizationId\":\"organizationId\",\"agentId\":\"agentId\",\"type\":\"AGENT\",\"appId\":\"appId\",\"referenceId\":\"x\"},\"name\":\"name\",\"entityId\":{\"organizationId\":\"organizationId\",\"agentId\":\"agentId\",\"type\":\"AGENT\",\"appId\":\"appId\",\"referenceId\":\"x\"},\"value\":{\"key\":\"value\"},\"confidence\":1.1,\"rationale\":\"rationale\",\"createdAt\":\"2024-01-15T09:30:00Z\",\"createdBy\":{\"name\":\"name\",\"actingAppId\":\"actingAppId\"}},{\"fieldId\":{\"organizationId\":\"organizationId\",\"agentId\":\"agentId\",\"type\":\"AGENT\",\"appId\":\"appId\",\"referenceId\":\"x\"},\"name\":\"name\",\"entityId\":{\"organizationId\":\"organizationId\",\"agentId\":\"agentId\",\"type\":\"AGENT\",\"appId\":\"appId\",\"referenceId\":\"x\"},\"value\":{\"key\":\"value\"},\"confidence\":1.1,\"rationale\":\"rationale\",\"createdAt\":\"2024-01-15T09:30:00Z\",\"createdBy\":{\"name\":\"name\",\"actingAppId\":\"actingAppId\"}}]},\"summary\":{\"actionIds\":[{\"type\":\"AGENT\",\"appId\":\"appId\",\"referenceId\":\"x\"},{\"type\":\"AGENT\",\"appId\":\"appId\",\"referenceId\":\"x\"}],\"incompleteActionIds\":[{\"type\":\"AGENT\",\"appId\":\"appId\",\"referenceId\":\"x\"},{\"type\":\"AGENT\",\"appId\":\"appId\",\"referenceId\":\"x\"}],\"matchedCharterIds\":[{\"type\":\"AGENT\",\"appId\":\"appId\",\"referenceId\":\"x\"},{\"type\":\"AGENT\",\"appId\":\"appId\",\"referenceId\":\"x\"}],\"matchedCharterNames\":[\"matchedCharterNames\",\"matchedCharterNames\"],\"matchedSegmentedCharterNames\":[\"matchedSegmentedCharterNames\",\"matchedSegmentedCharterNames\"],\"insertCount\":1,\"thumbsUpCount\":1,\"thumbsDownCount\":1,\"handoffCount\":1,\"userMessageCount\":1,\"botMessageCount\":1,\"csat\":1.1,\"handleTime\":1000000,\"humanAgentResponseDelay\":1000000,\"humanAgents\":[\"humanAgents\",\"humanAgents\"],\"humanAgentsWithInserts\":[\"humanAgentsWithInserts\",\"humanAgentsWithInserts\"],\"users\":[\"users\",\"users\"],\"userIdentifiers\":[\"userIdentifiers\",\"userIdentifiers\"],\"lastUserMessage\":\"lastUserMessage\",\"lastBotMessage\":\"lastBotMessage\",\"involvedAppIds\":[\"involvedAppIds\"]},\"deleted\":true,\"open\":true,\"llmEnabled\":true,\"simulationContext\":{\"additionalPromptText\":\"additionalPromptText\",\"persona\":\"CASUAL_BUDDY\",\"availableKnowledgeBases\":[{\"organizationId\":\"organizationId\",\"agentId\":\"agentId\",\"type\":\"AGENT\",\"appId\":\"appId\",\"referenceId\":\"x\"}],\"variantId\":{\"type\":\"AGENT\",\"appId\":\"appId\",\"referenceId\":\"x\"},\"evaluateWithCharters\":true,\"actionMocks\":[{\"actionId\":{\"type\":\"AGENT\",\"appId\":\"appId\",\"referenceId\":\"x\"},\"behavior\":{\"type\":\"fixedResponse\",\"effects\":{},\"response\":\"response\",\"data\":{},\"status\":\"SUCCESS\",\"errorMessage\":\"errorMessage\"}},{\"actionId\":{\"type\":\"AGENT\",\"appId\":\"appId\",\"referenceId\":\"x\"},\"behavior\":{\"type\":\"fixedResponse\",\"effects\":{},\"response\":\"response\",\"data\":{},\"status\":\"SUCCESS\",\"errorMessage\":\"errorMessage\"}}],\"defaultActionBehavior\":{\"type\":\"fixedResponse\",\"effects\":{\"conversationMetadata\":{},\"userData\":{}},\"response\":\"response\",\"data\":{\"data\":{\"key\":\"value\"}},\"status\":\"SUCCESS\",\"errorMessage\":\"errorMessage\"}},\"executionMode\":\"LIVE\",\"relatedEntities\":{\"SPAWN_FROM\":[{\"organizationId\":\"organizationId\",\"agentId\":\"agentId\",\"type\":\"AGENT\",\"appId\":\"appId\",\"referenceId\":\"x\"},{\"organizationId\":\"organizationId\",\"agentId\":\"agentId\",\"type\":\"AGENT\",\"appId\":\"appId\",\"referenceId\":\"x\"}]},\"conversationMode\":\"VOICE\",\"variantId\":{\"organizationId\":\"organizationId\",\"agentId\":\"agentId\",\"type\":\"AGENT\",\"appId\":\"appId\",\"referenceId\":\"x\"}}],\"number\":1,\"size\":1,\"totalElements\":1000000,\"totalPages\":1}"));
        ConversationsResponse response = client.conversation().search(
            ConversationsSearchRequest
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
            + "  \"conversations\": [\n"
            + "    {\n"
            + "      \"responseConfig\": {\n"
            + "        \"capabilities\": [\n"
            + "          \"MARKDOWN\",\n"
            + "          \"MARKDOWN\"\n"
            + "        ],\n"
            + "        \"isCopilot\": true,\n"
            + "        \"responseLength\": \"SHORT\",\n"
            + "        \"preferredLanguage\": \"preferredLanguage\",\n"
            + "        \"contextFilter\": {\n"
            + "          \"scopeType\": \"byEntities\",\n"
            + "          \"entities\": [\n"
            + "            {\n"
            + "              \"entityId\": {\n"
            + "                \"organizationId\": \"organizationId\",\n"
            + "                \"agentId\": \"agentId\",\n"
            + "                \"type\": \"AGENT\",\n"
            + "                \"appId\": \"appId\",\n"
            + "                \"referenceId\": \"x\"\n"
            + "              }\n"
            + "            }\n"
            + "          ]\n"
            + "        }\n"
            + "      },\n"
            + "      \"subject\": \"subject\",\n"
            + "      \"url\": \"url\",\n"
            + "      \"createdAt\": \"2024-01-15T09:30:00Z\",\n"
            + "      \"updatedAt\": \"2024-01-15T09:30:00Z\",\n"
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
            + "      },\n"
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
            + "      },\n"
            + "      \"tags\": [\n"
            + "        \"tags\"\n"
            + "      ],\n"
            + "      \"metadata\": {\n"
            + "        \"metadata\": \"metadata\"\n"
            + "      },\n"
            + "      \"allMetadata\": {\n"
            + "        \"allMetadata\": {\n"
            + "          \"allMetadata\": \"allMetadata\"\n"
            + "        }\n"
            + "      },\n"
            + "      \"conversationId\": {\n"
            + "        \"organizationId\": \"organizationId\",\n"
            + "        \"agentId\": \"agentId\",\n"
            + "        \"type\": \"AGENT\",\n"
            + "        \"appId\": \"appId\",\n"
            + "        \"referenceId\": \"x\"\n"
            + "      },\n"
            + "      \"analysis\": {\n"
            + "        \"userRequest\": \"userRequest\",\n"
            + "        \"agentResponse\": \"agentResponse\",\n"
            + "        \"resolutionStatus\": \"UNKNOWN\",\n"
            + "        \"category\": \"category\",\n"
            + "        \"sentiment\": \"POSITIVE\",\n"
            + "        \"quality\": \"GOOD\",\n"
            + "        \"qualityReason\": \"MISSING_KNOWLEDGE\",\n"
            + "        \"resolvedByMaven\": true,\n"
            + "        \"primaryLanguage\": \"primaryLanguage\",\n"
            + "        \"predictedNps\": 1.1,\n"
            + "        \"csat\": 1.1,\n"
            + "        \"intelligentFieldValues\": [\n"
            + "          {\n"
            + "            \"fieldId\": {\n"
            + "              \"organizationId\": \"organizationId\",\n"
            + "              \"agentId\": \"agentId\",\n"
            + "              \"type\": \"AGENT\",\n"
            + "              \"appId\": \"appId\",\n"
            + "              \"referenceId\": \"x\"\n"
            + "            },\n"
            + "            \"name\": \"name\",\n"
            + "            \"entityId\": {\n"
            + "              \"organizationId\": \"organizationId\",\n"
            + "              \"agentId\": \"agentId\",\n"
            + "              \"type\": \"AGENT\",\n"
            + "              \"appId\": \"appId\",\n"
            + "              \"referenceId\": \"x\"\n"
            + "            },\n"
            + "            \"value\": {\n"
            + "              \"key\": \"value\"\n"
            + "            },\n"
            + "            \"confidence\": 1.1,\n"
            + "            \"rationale\": \"rationale\",\n"
            + "            \"createdAt\": \"2024-01-15T09:30:00Z\",\n"
            + "            \"createdBy\": {\n"
            + "              \"name\": \"name\",\n"
            + "              \"actingAppId\": \"actingAppId\"\n"
            + "            }\n"
            + "          },\n"
            + "          {\n"
            + "            \"fieldId\": {\n"
            + "              \"organizationId\": \"organizationId\",\n"
            + "              \"agentId\": \"agentId\",\n"
            + "              \"type\": \"AGENT\",\n"
            + "              \"appId\": \"appId\",\n"
            + "              \"referenceId\": \"x\"\n"
            + "            },\n"
            + "            \"name\": \"name\",\n"
            + "            \"entityId\": {\n"
            + "              \"organizationId\": \"organizationId\",\n"
            + "              \"agentId\": \"agentId\",\n"
            + "              \"type\": \"AGENT\",\n"
            + "              \"appId\": \"appId\",\n"
            + "              \"referenceId\": \"x\"\n"
            + "            },\n"
            + "            \"value\": {\n"
            + "              \"key\": \"value\"\n"
            + "            },\n"
            + "            \"confidence\": 1.1,\n"
            + "            \"rationale\": \"rationale\",\n"
            + "            \"createdAt\": \"2024-01-15T09:30:00Z\",\n"
            + "            \"createdBy\": {\n"
            + "              \"name\": \"name\",\n"
            + "              \"actingAppId\": \"actingAppId\"\n"
            + "            }\n"
            + "          }\n"
            + "        ]\n"
            + "      },\n"
            + "      \"summary\": {\n"
            + "        \"actionIds\": [\n"
            + "          {\n"
            + "            \"type\": \"AGENT\",\n"
            + "            \"appId\": \"appId\",\n"
            + "            \"referenceId\": \"x\"\n"
            + "          },\n"
            + "          {\n"
            + "            \"type\": \"AGENT\",\n"
            + "            \"appId\": \"appId\",\n"
            + "            \"referenceId\": \"x\"\n"
            + "          }\n"
            + "        ],\n"
            + "        \"incompleteActionIds\": [\n"
            + "          {\n"
            + "            \"type\": \"AGENT\",\n"
            + "            \"appId\": \"appId\",\n"
            + "            \"referenceId\": \"x\"\n"
            + "          },\n"
            + "          {\n"
            + "            \"type\": \"AGENT\",\n"
            + "            \"appId\": \"appId\",\n"
            + "            \"referenceId\": \"x\"\n"
            + "          }\n"
            + "        ],\n"
            + "        \"matchedCharterIds\": [\n"
            + "          {\n"
            + "            \"type\": \"AGENT\",\n"
            + "            \"appId\": \"appId\",\n"
            + "            \"referenceId\": \"x\"\n"
            + "          },\n"
            + "          {\n"
            + "            \"type\": \"AGENT\",\n"
            + "            \"appId\": \"appId\",\n"
            + "            \"referenceId\": \"x\"\n"
            + "          }\n"
            + "        ],\n"
            + "        \"matchedCharterNames\": [\n"
            + "          \"matchedCharterNames\",\n"
            + "          \"matchedCharterNames\"\n"
            + "        ],\n"
            + "        \"matchedSegmentedCharterNames\": [\n"
            + "          \"matchedSegmentedCharterNames\",\n"
            + "          \"matchedSegmentedCharterNames\"\n"
            + "        ],\n"
            + "        \"insertCount\": 1,\n"
            + "        \"thumbsUpCount\": 1,\n"
            + "        \"thumbsDownCount\": 1,\n"
            + "        \"handoffCount\": 1,\n"
            + "        \"userMessageCount\": 1,\n"
            + "        \"botMessageCount\": 1,\n"
            + "        \"csat\": 1.1,\n"
            + "        \"handleTime\": 1000000,\n"
            + "        \"humanAgentResponseDelay\": 1000000,\n"
            + "        \"humanAgents\": [\n"
            + "          \"humanAgents\",\n"
            + "          \"humanAgents\"\n"
            + "        ],\n"
            + "        \"humanAgentsWithInserts\": [\n"
            + "          \"humanAgentsWithInserts\",\n"
            + "          \"humanAgentsWithInserts\"\n"
            + "        ],\n"
            + "        \"users\": [\n"
            + "          \"users\",\n"
            + "          \"users\"\n"
            + "        ],\n"
            + "        \"userIdentifiers\": [\n"
            + "          \"userIdentifiers\",\n"
            + "          \"userIdentifiers\"\n"
            + "        ],\n"
            + "        \"lastUserMessage\": \"lastUserMessage\",\n"
            + "        \"lastBotMessage\": \"lastBotMessage\",\n"
            + "        \"involvedAppIds\": [\n"
            + "          \"involvedAppIds\"\n"
            + "        ]\n"
            + "      },\n"
            + "      \"deleted\": true,\n"
            + "      \"open\": true,\n"
            + "      \"llmEnabled\": true,\n"
            + "      \"simulationContext\": {\n"
            + "        \"additionalPromptText\": \"additionalPromptText\",\n"
            + "        \"persona\": \"CASUAL_BUDDY\",\n"
            + "        \"availableKnowledgeBases\": [\n"
            + "          {\n"
            + "            \"organizationId\": \"organizationId\",\n"
            + "            \"agentId\": \"agentId\",\n"
            + "            \"type\": \"AGENT\",\n"
            + "            \"appId\": \"appId\",\n"
            + "            \"referenceId\": \"x\"\n"
            + "          }\n"
            + "        ],\n"
            + "        \"variantId\": {\n"
            + "          \"type\": \"AGENT\",\n"
            + "          \"appId\": \"appId\",\n"
            + "          \"referenceId\": \"x\"\n"
            + "        },\n"
            + "        \"evaluateWithCharters\": true,\n"
            + "        \"actionMocks\": [\n"
            + "          {\n"
            + "            \"actionId\": {\n"
            + "              \"type\": \"AGENT\",\n"
            + "              \"appId\": \"appId\",\n"
            + "              \"referenceId\": \"x\"\n"
            + "            },\n"
            + "            \"behavior\": {\n"
            + "              \"type\": \"fixedResponse\",\n"
            + "              \"effects\": {},\n"
            + "              \"response\": \"response\",\n"
            + "              \"data\": {},\n"
            + "              \"status\": \"SUCCESS\",\n"
            + "              \"errorMessage\": \"errorMessage\"\n"
            + "            }\n"
            + "          },\n"
            + "          {\n"
            + "            \"actionId\": {\n"
            + "              \"type\": \"AGENT\",\n"
            + "              \"appId\": \"appId\",\n"
            + "              \"referenceId\": \"x\"\n"
            + "            },\n"
            + "            \"behavior\": {\n"
            + "              \"type\": \"fixedResponse\",\n"
            + "              \"effects\": {},\n"
            + "              \"response\": \"response\",\n"
            + "              \"data\": {},\n"
            + "              \"status\": \"SUCCESS\",\n"
            + "              \"errorMessage\": \"errorMessage\"\n"
            + "            }\n"
            + "          }\n"
            + "        ],\n"
            + "        \"defaultActionBehavior\": {\n"
            + "          \"type\": \"fixedResponse\",\n"
            + "          \"effects\": {\n"
            + "            \"conversationMetadata\": {},\n"
            + "            \"userData\": {}\n"
            + "          },\n"
            + "          \"response\": \"response\",\n"
            + "          \"data\": {\n"
            + "            \"data\": {\n"
            + "              \"key\": \"value\"\n"
            + "            }\n"
            + "          },\n"
            + "          \"status\": \"SUCCESS\",\n"
            + "          \"errorMessage\": \"errorMessage\"\n"
            + "        }\n"
            + "      },\n"
            + "      \"executionMode\": \"LIVE\",\n"
            + "      \"relatedEntities\": {\n"
            + "        \"SPAWN_FROM\": [\n"
            + "          {\n"
            + "            \"organizationId\": \"organizationId\",\n"
            + "            \"agentId\": \"agentId\",\n"
            + "            \"type\": \"AGENT\",\n"
            + "            \"appId\": \"appId\",\n"
            + "            \"referenceId\": \"x\"\n"
            + "          },\n"
            + "          {\n"
            + "            \"organizationId\": \"organizationId\",\n"
            + "            \"agentId\": \"agentId\",\n"
            + "            \"type\": \"AGENT\",\n"
            + "            \"appId\": \"appId\",\n"
            + "            \"referenceId\": \"x\"\n"
            + "          }\n"
            + "        ]\n"
            + "      },\n"
            + "      \"conversationMode\": \"VOICE\",\n"
            + "      \"variantId\": {\n"
            + "        \"organizationId\": \"organizationId\",\n"
            + "        \"agentId\": \"agentId\",\n"
            + "        \"type\": \"AGENT\",\n"
            + "        \"appId\": \"appId\",\n"
            + "        \"referenceId\": \"x\"\n"
            + "      }\n"
            + "    },\n"
            + "    {\n"
            + "      \"responseConfig\": {\n"
            + "        \"capabilities\": [\n"
            + "          \"MARKDOWN\",\n"
            + "          \"MARKDOWN\"\n"
            + "        ],\n"
            + "        \"isCopilot\": true,\n"
            + "        \"responseLength\": \"SHORT\",\n"
            + "        \"preferredLanguage\": \"preferredLanguage\",\n"
            + "        \"contextFilter\": {\n"
            + "          \"scopeType\": \"byEntities\",\n"
            + "          \"entities\": [\n"
            + "            {\n"
            + "              \"entityId\": {\n"
            + "                \"organizationId\": \"organizationId\",\n"
            + "                \"agentId\": \"agentId\",\n"
            + "                \"type\": \"AGENT\",\n"
            + "                \"appId\": \"appId\",\n"
            + "                \"referenceId\": \"x\"\n"
            + "              }\n"
            + "            }\n"
            + "          ]\n"
            + "        }\n"
            + "      },\n"
            + "      \"subject\": \"subject\",\n"
            + "      \"url\": \"url\",\n"
            + "      \"createdAt\": \"2024-01-15T09:30:00Z\",\n"
            + "      \"updatedAt\": \"2024-01-15T09:30:00Z\",\n"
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
            + "      },\n"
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
            + "      },\n"
            + "      \"tags\": [\n"
            + "        \"tags\"\n"
            + "      ],\n"
            + "      \"metadata\": {\n"
            + "        \"metadata\": \"metadata\"\n"
            + "      },\n"
            + "      \"allMetadata\": {\n"
            + "        \"allMetadata\": {\n"
            + "          \"allMetadata\": \"allMetadata\"\n"
            + "        }\n"
            + "      },\n"
            + "      \"conversationId\": {\n"
            + "        \"organizationId\": \"organizationId\",\n"
            + "        \"agentId\": \"agentId\",\n"
            + "        \"type\": \"AGENT\",\n"
            + "        \"appId\": \"appId\",\n"
            + "        \"referenceId\": \"x\"\n"
            + "      },\n"
            + "      \"analysis\": {\n"
            + "        \"userRequest\": \"userRequest\",\n"
            + "        \"agentResponse\": \"agentResponse\",\n"
            + "        \"resolutionStatus\": \"UNKNOWN\",\n"
            + "        \"category\": \"category\",\n"
            + "        \"sentiment\": \"POSITIVE\",\n"
            + "        \"quality\": \"GOOD\",\n"
            + "        \"qualityReason\": \"MISSING_KNOWLEDGE\",\n"
            + "        \"resolvedByMaven\": true,\n"
            + "        \"primaryLanguage\": \"primaryLanguage\",\n"
            + "        \"predictedNps\": 1.1,\n"
            + "        \"csat\": 1.1,\n"
            + "        \"intelligentFieldValues\": [\n"
            + "          {\n"
            + "            \"fieldId\": {\n"
            + "              \"organizationId\": \"organizationId\",\n"
            + "              \"agentId\": \"agentId\",\n"
            + "              \"type\": \"AGENT\",\n"
            + "              \"appId\": \"appId\",\n"
            + "              \"referenceId\": \"x\"\n"
            + "            },\n"
            + "            \"name\": \"name\",\n"
            + "            \"entityId\": {\n"
            + "              \"organizationId\": \"organizationId\",\n"
            + "              \"agentId\": \"agentId\",\n"
            + "              \"type\": \"AGENT\",\n"
            + "              \"appId\": \"appId\",\n"
            + "              \"referenceId\": \"x\"\n"
            + "            },\n"
            + "            \"value\": {\n"
            + "              \"key\": \"value\"\n"
            + "            },\n"
            + "            \"confidence\": 1.1,\n"
            + "            \"rationale\": \"rationale\",\n"
            + "            \"createdAt\": \"2024-01-15T09:30:00Z\",\n"
            + "            \"createdBy\": {\n"
            + "              \"name\": \"name\",\n"
            + "              \"actingAppId\": \"actingAppId\"\n"
            + "            }\n"
            + "          },\n"
            + "          {\n"
            + "            \"fieldId\": {\n"
            + "              \"organizationId\": \"organizationId\",\n"
            + "              \"agentId\": \"agentId\",\n"
            + "              \"type\": \"AGENT\",\n"
            + "              \"appId\": \"appId\",\n"
            + "              \"referenceId\": \"x\"\n"
            + "            },\n"
            + "            \"name\": \"name\",\n"
            + "            \"entityId\": {\n"
            + "              \"organizationId\": \"organizationId\",\n"
            + "              \"agentId\": \"agentId\",\n"
            + "              \"type\": \"AGENT\",\n"
            + "              \"appId\": \"appId\",\n"
            + "              \"referenceId\": \"x\"\n"
            + "            },\n"
            + "            \"value\": {\n"
            + "              \"key\": \"value\"\n"
            + "            },\n"
            + "            \"confidence\": 1.1,\n"
            + "            \"rationale\": \"rationale\",\n"
            + "            \"createdAt\": \"2024-01-15T09:30:00Z\",\n"
            + "            \"createdBy\": {\n"
            + "              \"name\": \"name\",\n"
            + "              \"actingAppId\": \"actingAppId\"\n"
            + "            }\n"
            + "          }\n"
            + "        ]\n"
            + "      },\n"
            + "      \"summary\": {\n"
            + "        \"actionIds\": [\n"
            + "          {\n"
            + "            \"type\": \"AGENT\",\n"
            + "            \"appId\": \"appId\",\n"
            + "            \"referenceId\": \"x\"\n"
            + "          },\n"
            + "          {\n"
            + "            \"type\": \"AGENT\",\n"
            + "            \"appId\": \"appId\",\n"
            + "            \"referenceId\": \"x\"\n"
            + "          }\n"
            + "        ],\n"
            + "        \"incompleteActionIds\": [\n"
            + "          {\n"
            + "            \"type\": \"AGENT\",\n"
            + "            \"appId\": \"appId\",\n"
            + "            \"referenceId\": \"x\"\n"
            + "          },\n"
            + "          {\n"
            + "            \"type\": \"AGENT\",\n"
            + "            \"appId\": \"appId\",\n"
            + "            \"referenceId\": \"x\"\n"
            + "          }\n"
            + "        ],\n"
            + "        \"matchedCharterIds\": [\n"
            + "          {\n"
            + "            \"type\": \"AGENT\",\n"
            + "            \"appId\": \"appId\",\n"
            + "            \"referenceId\": \"x\"\n"
            + "          },\n"
            + "          {\n"
            + "            \"type\": \"AGENT\",\n"
            + "            \"appId\": \"appId\",\n"
            + "            \"referenceId\": \"x\"\n"
            + "          }\n"
            + "        ],\n"
            + "        \"matchedCharterNames\": [\n"
            + "          \"matchedCharterNames\",\n"
            + "          \"matchedCharterNames\"\n"
            + "        ],\n"
            + "        \"matchedSegmentedCharterNames\": [\n"
            + "          \"matchedSegmentedCharterNames\",\n"
            + "          \"matchedSegmentedCharterNames\"\n"
            + "        ],\n"
            + "        \"insertCount\": 1,\n"
            + "        \"thumbsUpCount\": 1,\n"
            + "        \"thumbsDownCount\": 1,\n"
            + "        \"handoffCount\": 1,\n"
            + "        \"userMessageCount\": 1,\n"
            + "        \"botMessageCount\": 1,\n"
            + "        \"csat\": 1.1,\n"
            + "        \"handleTime\": 1000000,\n"
            + "        \"humanAgentResponseDelay\": 1000000,\n"
            + "        \"humanAgents\": [\n"
            + "          \"humanAgents\",\n"
            + "          \"humanAgents\"\n"
            + "        ],\n"
            + "        \"humanAgentsWithInserts\": [\n"
            + "          \"humanAgentsWithInserts\",\n"
            + "          \"humanAgentsWithInserts\"\n"
            + "        ],\n"
            + "        \"users\": [\n"
            + "          \"users\",\n"
            + "          \"users\"\n"
            + "        ],\n"
            + "        \"userIdentifiers\": [\n"
            + "          \"userIdentifiers\",\n"
            + "          \"userIdentifiers\"\n"
            + "        ],\n"
            + "        \"lastUserMessage\": \"lastUserMessage\",\n"
            + "        \"lastBotMessage\": \"lastBotMessage\",\n"
            + "        \"involvedAppIds\": [\n"
            + "          \"involvedAppIds\"\n"
            + "        ]\n"
            + "      },\n"
            + "      \"deleted\": true,\n"
            + "      \"open\": true,\n"
            + "      \"llmEnabled\": true,\n"
            + "      \"simulationContext\": {\n"
            + "        \"additionalPromptText\": \"additionalPromptText\",\n"
            + "        \"persona\": \"CASUAL_BUDDY\",\n"
            + "        \"availableKnowledgeBases\": [\n"
            + "          {\n"
            + "            \"organizationId\": \"organizationId\",\n"
            + "            \"agentId\": \"agentId\",\n"
            + "            \"type\": \"AGENT\",\n"
            + "            \"appId\": \"appId\",\n"
            + "            \"referenceId\": \"x\"\n"
            + "          }\n"
            + "        ],\n"
            + "        \"variantId\": {\n"
            + "          \"type\": \"AGENT\",\n"
            + "          \"appId\": \"appId\",\n"
            + "          \"referenceId\": \"x\"\n"
            + "        },\n"
            + "        \"evaluateWithCharters\": true,\n"
            + "        \"actionMocks\": [\n"
            + "          {\n"
            + "            \"actionId\": {\n"
            + "              \"type\": \"AGENT\",\n"
            + "              \"appId\": \"appId\",\n"
            + "              \"referenceId\": \"x\"\n"
            + "            },\n"
            + "            \"behavior\": {\n"
            + "              \"type\": \"fixedResponse\",\n"
            + "              \"effects\": {},\n"
            + "              \"response\": \"response\",\n"
            + "              \"data\": {},\n"
            + "              \"status\": \"SUCCESS\",\n"
            + "              \"errorMessage\": \"errorMessage\"\n"
            + "            }\n"
            + "          },\n"
            + "          {\n"
            + "            \"actionId\": {\n"
            + "              \"type\": \"AGENT\",\n"
            + "              \"appId\": \"appId\",\n"
            + "              \"referenceId\": \"x\"\n"
            + "            },\n"
            + "            \"behavior\": {\n"
            + "              \"type\": \"fixedResponse\",\n"
            + "              \"effects\": {},\n"
            + "              \"response\": \"response\",\n"
            + "              \"data\": {},\n"
            + "              \"status\": \"SUCCESS\",\n"
            + "              \"errorMessage\": \"errorMessage\"\n"
            + "            }\n"
            + "          }\n"
            + "        ],\n"
            + "        \"defaultActionBehavior\": {\n"
            + "          \"type\": \"fixedResponse\",\n"
            + "          \"effects\": {\n"
            + "            \"conversationMetadata\": {},\n"
            + "            \"userData\": {}\n"
            + "          },\n"
            + "          \"response\": \"response\",\n"
            + "          \"data\": {\n"
            + "            \"data\": {\n"
            + "              \"key\": \"value\"\n"
            + "            }\n"
            + "          },\n"
            + "          \"status\": \"SUCCESS\",\n"
            + "          \"errorMessage\": \"errorMessage\"\n"
            + "        }\n"
            + "      },\n"
            + "      \"executionMode\": \"LIVE\",\n"
            + "      \"relatedEntities\": {\n"
            + "        \"SPAWN_FROM\": [\n"
            + "          {\n"
            + "            \"organizationId\": \"organizationId\",\n"
            + "            \"agentId\": \"agentId\",\n"
            + "            \"type\": \"AGENT\",\n"
            + "            \"appId\": \"appId\",\n"
            + "            \"referenceId\": \"x\"\n"
            + "          },\n"
            + "          {\n"
            + "            \"organizationId\": \"organizationId\",\n"
            + "            \"agentId\": \"agentId\",\n"
            + "            \"type\": \"AGENT\",\n"
            + "            \"appId\": \"appId\",\n"
            + "            \"referenceId\": \"x\"\n"
            + "          }\n"
            + "        ]\n"
            + "      },\n"
            + "      \"conversationMode\": \"VOICE\",\n"
            + "      \"variantId\": {\n"
            + "        \"organizationId\": \"organizationId\",\n"
            + "        \"agentId\": \"agentId\",\n"
            + "        \"type\": \"AGENT\",\n"
            + "        \"appId\": \"appId\",\n"
            + "        \"referenceId\": \"x\"\n"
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
    public void testSearchCursor() throws Exception {
        server.enqueue(new MockResponse()
            .setResponseCode(200)
            .setBody("{\"conversations\":[{\"responseConfig\":{\"capabilities\":[\"MARKDOWN\",\"MARKDOWN\"],\"isCopilot\":true,\"responseLength\":\"SHORT\",\"preferredLanguage\":\"preferredLanguage\",\"contextFilter\":{\"scopeType\":\"byEntities\",\"entities\":[{\"entityId\":{\"organizationId\":\"organizationId\",\"agentId\":\"agentId\",\"type\":\"AGENT\",\"appId\":\"appId\",\"referenceId\":\"x\"}}]}},\"subject\":\"subject\",\"url\":\"url\",\"createdAt\":\"2024-01-15T09:30:00Z\",\"updatedAt\":\"2024-01-15T09:30:00Z\",\"createdBy\":{\"mavenUserId\":{\"level\":\"AGENT\",\"organizationId\":\"organizationId\",\"agentId\":\"agentId\",\"type\":\"AGENT\",\"appId\":\"appId\",\"referenceId\":\"x\"},\"name\":\"name\",\"actingAppId\":\"actingAppId\"},\"updatedBy\":{\"mavenUserId\":{\"level\":\"AGENT\",\"organizationId\":\"organizationId\",\"agentId\":\"agentId\",\"type\":\"AGENT\",\"appId\":\"appId\",\"referenceId\":\"x\"},\"name\":\"name\",\"actingAppId\":\"actingAppId\"},\"tags\":[\"tags\"],\"metadata\":{\"metadata\":\"metadata\"},\"allMetadata\":{\"allMetadata\":{\"allMetadata\":\"allMetadata\"}},\"conversationId\":{\"organizationId\":\"organizationId\",\"agentId\":\"agentId\",\"type\":\"AGENT\",\"appId\":\"appId\",\"referenceId\":\"x\"},\"analysis\":{\"userRequest\":\"userRequest\",\"agentResponse\":\"agentResponse\",\"resolutionStatus\":\"UNKNOWN\",\"category\":\"category\",\"sentiment\":\"POSITIVE\",\"quality\":\"GOOD\",\"qualityReason\":\"MISSING_KNOWLEDGE\",\"resolvedByMaven\":true,\"primaryLanguage\":\"primaryLanguage\",\"predictedNps\":1.1,\"csat\":1.1,\"intelligentFieldValues\":[{\"fieldId\":{\"organizationId\":\"organizationId\",\"agentId\":\"agentId\",\"type\":\"AGENT\",\"appId\":\"appId\",\"referenceId\":\"x\"},\"name\":\"name\",\"entityId\":{\"organizationId\":\"organizationId\",\"agentId\":\"agentId\",\"type\":\"AGENT\",\"appId\":\"appId\",\"referenceId\":\"x\"},\"value\":{\"key\":\"value\"},\"confidence\":1.1,\"rationale\":\"rationale\",\"createdAt\":\"2024-01-15T09:30:00Z\",\"createdBy\":{\"name\":\"name\",\"actingAppId\":\"actingAppId\"}},{\"fieldId\":{\"organizationId\":\"organizationId\",\"agentId\":\"agentId\",\"type\":\"AGENT\",\"appId\":\"appId\",\"referenceId\":\"x\"},\"name\":\"name\",\"entityId\":{\"organizationId\":\"organizationId\",\"agentId\":\"agentId\",\"type\":\"AGENT\",\"appId\":\"appId\",\"referenceId\":\"x\"},\"value\":{\"key\":\"value\"},\"confidence\":1.1,\"rationale\":\"rationale\",\"createdAt\":\"2024-01-15T09:30:00Z\",\"createdBy\":{\"name\":\"name\",\"actingAppId\":\"actingAppId\"}}]},\"summary\":{\"actionIds\":[{\"type\":\"AGENT\",\"appId\":\"appId\",\"referenceId\":\"x\"},{\"type\":\"AGENT\",\"appId\":\"appId\",\"referenceId\":\"x\"}],\"incompleteActionIds\":[{\"type\":\"AGENT\",\"appId\":\"appId\",\"referenceId\":\"x\"},{\"type\":\"AGENT\",\"appId\":\"appId\",\"referenceId\":\"x\"}],\"matchedCharterIds\":[{\"type\":\"AGENT\",\"appId\":\"appId\",\"referenceId\":\"x\"},{\"type\":\"AGENT\",\"appId\":\"appId\",\"referenceId\":\"x\"}],\"matchedCharterNames\":[\"matchedCharterNames\",\"matchedCharterNames\"],\"matchedSegmentedCharterNames\":[\"matchedSegmentedCharterNames\",\"matchedSegmentedCharterNames\"],\"insertCount\":1,\"thumbsUpCount\":1,\"thumbsDownCount\":1,\"handoffCount\":1,\"userMessageCount\":1,\"botMessageCount\":1,\"csat\":1.1,\"handleTime\":1000000,\"humanAgentResponseDelay\":1000000,\"humanAgents\":[\"humanAgents\",\"humanAgents\"],\"humanAgentsWithInserts\":[\"humanAgentsWithInserts\",\"humanAgentsWithInserts\"],\"users\":[\"users\",\"users\"],\"userIdentifiers\":[\"userIdentifiers\",\"userIdentifiers\"],\"lastUserMessage\":\"lastUserMessage\",\"lastBotMessage\":\"lastBotMessage\",\"involvedAppIds\":[\"involvedAppIds\"]},\"deleted\":true,\"open\":true,\"llmEnabled\":true,\"simulationContext\":{\"additionalPromptText\":\"additionalPromptText\",\"persona\":\"CASUAL_BUDDY\",\"availableKnowledgeBases\":[{\"organizationId\":\"organizationId\",\"agentId\":\"agentId\",\"type\":\"AGENT\",\"appId\":\"appId\",\"referenceId\":\"x\"}],\"variantId\":{\"type\":\"AGENT\",\"appId\":\"appId\",\"referenceId\":\"x\"},\"evaluateWithCharters\":true,\"actionMocks\":[{\"actionId\":{\"type\":\"AGENT\",\"appId\":\"appId\",\"referenceId\":\"x\"},\"behavior\":{\"type\":\"fixedResponse\",\"effects\":{},\"response\":\"response\",\"data\":{},\"status\":\"SUCCESS\",\"errorMessage\":\"errorMessage\"}},{\"actionId\":{\"type\":\"AGENT\",\"appId\":\"appId\",\"referenceId\":\"x\"},\"behavior\":{\"type\":\"fixedResponse\",\"effects\":{},\"response\":\"response\",\"data\":{},\"status\":\"SUCCESS\",\"errorMessage\":\"errorMessage\"}}],\"defaultActionBehavior\":{\"type\":\"fixedResponse\",\"effects\":{\"conversationMetadata\":{},\"userData\":{}},\"response\":\"response\",\"data\":{\"data\":{\"key\":\"value\"}},\"status\":\"SUCCESS\",\"errorMessage\":\"errorMessage\"}},\"executionMode\":\"LIVE\",\"relatedEntities\":{\"SPAWN_FROM\":[{\"organizationId\":\"organizationId\",\"agentId\":\"agentId\",\"type\":\"AGENT\",\"appId\":\"appId\",\"referenceId\":\"x\"},{\"organizationId\":\"organizationId\",\"agentId\":\"agentId\",\"type\":\"AGENT\",\"appId\":\"appId\",\"referenceId\":\"x\"}]},\"conversationMode\":\"VOICE\",\"variantId\":{\"organizationId\":\"organizationId\",\"agentId\":\"agentId\",\"type\":\"AGENT\",\"appId\":\"appId\",\"referenceId\":\"x\"}},{\"responseConfig\":{\"capabilities\":[\"MARKDOWN\",\"MARKDOWN\"],\"isCopilot\":true,\"responseLength\":\"SHORT\",\"preferredLanguage\":\"preferredLanguage\",\"contextFilter\":{\"scopeType\":\"byEntities\",\"entities\":[{\"entityId\":{\"organizationId\":\"organizationId\",\"agentId\":\"agentId\",\"type\":\"AGENT\",\"appId\":\"appId\",\"referenceId\":\"x\"}}]}},\"subject\":\"subject\",\"url\":\"url\",\"createdAt\":\"2024-01-15T09:30:00Z\",\"updatedAt\":\"2024-01-15T09:30:00Z\",\"createdBy\":{\"mavenUserId\":{\"level\":\"AGENT\",\"organizationId\":\"organizationId\",\"agentId\":\"agentId\",\"type\":\"AGENT\",\"appId\":\"appId\",\"referenceId\":\"x\"},\"name\":\"name\",\"actingAppId\":\"actingAppId\"},\"updatedBy\":{\"mavenUserId\":{\"level\":\"AGENT\",\"organizationId\":\"organizationId\",\"agentId\":\"agentId\",\"type\":\"AGENT\",\"appId\":\"appId\",\"referenceId\":\"x\"},\"name\":\"name\",\"actingAppId\":\"actingAppId\"},\"tags\":[\"tags\"],\"metadata\":{\"metadata\":\"metadata\"},\"allMetadata\":{\"allMetadata\":{\"allMetadata\":\"allMetadata\"}},\"conversationId\":{\"organizationId\":\"organizationId\",\"agentId\":\"agentId\",\"type\":\"AGENT\",\"appId\":\"appId\",\"referenceId\":\"x\"},\"analysis\":{\"userRequest\":\"userRequest\",\"agentResponse\":\"agentResponse\",\"resolutionStatus\":\"UNKNOWN\",\"category\":\"category\",\"sentiment\":\"POSITIVE\",\"quality\":\"GOOD\",\"qualityReason\":\"MISSING_KNOWLEDGE\",\"resolvedByMaven\":true,\"primaryLanguage\":\"primaryLanguage\",\"predictedNps\":1.1,\"csat\":1.1,\"intelligentFieldValues\":[{\"fieldId\":{\"organizationId\":\"organizationId\",\"agentId\":\"agentId\",\"type\":\"AGENT\",\"appId\":\"appId\",\"referenceId\":\"x\"},\"name\":\"name\",\"entityId\":{\"organizationId\":\"organizationId\",\"agentId\":\"agentId\",\"type\":\"AGENT\",\"appId\":\"appId\",\"referenceId\":\"x\"},\"value\":{\"key\":\"value\"},\"confidence\":1.1,\"rationale\":\"rationale\",\"createdAt\":\"2024-01-15T09:30:00Z\",\"createdBy\":{\"name\":\"name\",\"actingAppId\":\"actingAppId\"}},{\"fieldId\":{\"organizationId\":\"organizationId\",\"agentId\":\"agentId\",\"type\":\"AGENT\",\"appId\":\"appId\",\"referenceId\":\"x\"},\"name\":\"name\",\"entityId\":{\"organizationId\":\"organizationId\",\"agentId\":\"agentId\",\"type\":\"AGENT\",\"appId\":\"appId\",\"referenceId\":\"x\"},\"value\":{\"key\":\"value\"},\"confidence\":1.1,\"rationale\":\"rationale\",\"createdAt\":\"2024-01-15T09:30:00Z\",\"createdBy\":{\"name\":\"name\",\"actingAppId\":\"actingAppId\"}}]},\"summary\":{\"actionIds\":[{\"type\":\"AGENT\",\"appId\":\"appId\",\"referenceId\":\"x\"},{\"type\":\"AGENT\",\"appId\":\"appId\",\"referenceId\":\"x\"}],\"incompleteActionIds\":[{\"type\":\"AGENT\",\"appId\":\"appId\",\"referenceId\":\"x\"},{\"type\":\"AGENT\",\"appId\":\"appId\",\"referenceId\":\"x\"}],\"matchedCharterIds\":[{\"type\":\"AGENT\",\"appId\":\"appId\",\"referenceId\":\"x\"},{\"type\":\"AGENT\",\"appId\":\"appId\",\"referenceId\":\"x\"}],\"matchedCharterNames\":[\"matchedCharterNames\",\"matchedCharterNames\"],\"matchedSegmentedCharterNames\":[\"matchedSegmentedCharterNames\",\"matchedSegmentedCharterNames\"],\"insertCount\":1,\"thumbsUpCount\":1,\"thumbsDownCount\":1,\"handoffCount\":1,\"userMessageCount\":1,\"botMessageCount\":1,\"csat\":1.1,\"handleTime\":1000000,\"humanAgentResponseDelay\":1000000,\"humanAgents\":[\"humanAgents\",\"humanAgents\"],\"humanAgentsWithInserts\":[\"humanAgentsWithInserts\",\"humanAgentsWithInserts\"],\"users\":[\"users\",\"users\"],\"userIdentifiers\":[\"userIdentifiers\",\"userIdentifiers\"],\"lastUserMessage\":\"lastUserMessage\",\"lastBotMessage\":\"lastBotMessage\",\"involvedAppIds\":[\"involvedAppIds\"]},\"deleted\":true,\"open\":true,\"llmEnabled\":true,\"simulationContext\":{\"additionalPromptText\":\"additionalPromptText\",\"persona\":\"CASUAL_BUDDY\",\"availableKnowledgeBases\":[{\"organizationId\":\"organizationId\",\"agentId\":\"agentId\",\"type\":\"AGENT\",\"appId\":\"appId\",\"referenceId\":\"x\"}],\"variantId\":{\"type\":\"AGENT\",\"appId\":\"appId\",\"referenceId\":\"x\"},\"evaluateWithCharters\":true,\"actionMocks\":[{\"actionId\":{\"type\":\"AGENT\",\"appId\":\"appId\",\"referenceId\":\"x\"},\"behavior\":{\"type\":\"fixedResponse\",\"effects\":{},\"response\":\"response\",\"data\":{},\"status\":\"SUCCESS\",\"errorMessage\":\"errorMessage\"}},{\"actionId\":{\"type\":\"AGENT\",\"appId\":\"appId\",\"referenceId\":\"x\"},\"behavior\":{\"type\":\"fixedResponse\",\"effects\":{},\"response\":\"response\",\"data\":{},\"status\":\"SUCCESS\",\"errorMessage\":\"errorMessage\"}}],\"defaultActionBehavior\":{\"type\":\"fixedResponse\",\"effects\":{\"conversationMetadata\":{},\"userData\":{}},\"response\":\"response\",\"data\":{\"data\":{\"key\":\"value\"}},\"status\":\"SUCCESS\",\"errorMessage\":\"errorMessage\"}},\"executionMode\":\"LIVE\",\"relatedEntities\":{\"SPAWN_FROM\":[{\"organizationId\":\"organizationId\",\"agentId\":\"agentId\",\"type\":\"AGENT\",\"appId\":\"appId\",\"referenceId\":\"x\"},{\"organizationId\":\"organizationId\",\"agentId\":\"agentId\",\"type\":\"AGENT\",\"appId\":\"appId\",\"referenceId\":\"x\"}]},\"conversationMode\":\"VOICE\",\"variantId\":{\"organizationId\":\"organizationId\",\"agentId\":\"agentId\",\"type\":\"AGENT\",\"appId\":\"appId\",\"referenceId\":\"x\"}}],\"totalElements\":1000000,\"nextCursor\":\"nextCursor\"}"));
        ConversationsCursorSearchResponse response = client.conversation().searchCursor(
            ConversationsCursorSearchRequest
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
            + "  \"conversations\": [\n"
            + "    {\n"
            + "      \"responseConfig\": {\n"
            + "        \"capabilities\": [\n"
            + "          \"MARKDOWN\",\n"
            + "          \"MARKDOWN\"\n"
            + "        ],\n"
            + "        \"isCopilot\": true,\n"
            + "        \"responseLength\": \"SHORT\",\n"
            + "        \"preferredLanguage\": \"preferredLanguage\",\n"
            + "        \"contextFilter\": {\n"
            + "          \"scopeType\": \"byEntities\",\n"
            + "          \"entities\": [\n"
            + "            {\n"
            + "              \"entityId\": {\n"
            + "                \"organizationId\": \"organizationId\",\n"
            + "                \"agentId\": \"agentId\",\n"
            + "                \"type\": \"AGENT\",\n"
            + "                \"appId\": \"appId\",\n"
            + "                \"referenceId\": \"x\"\n"
            + "              }\n"
            + "            }\n"
            + "          ]\n"
            + "        }\n"
            + "      },\n"
            + "      \"subject\": \"subject\",\n"
            + "      \"url\": \"url\",\n"
            + "      \"createdAt\": \"2024-01-15T09:30:00Z\",\n"
            + "      \"updatedAt\": \"2024-01-15T09:30:00Z\",\n"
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
            + "      },\n"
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
            + "      },\n"
            + "      \"tags\": [\n"
            + "        \"tags\"\n"
            + "      ],\n"
            + "      \"metadata\": {\n"
            + "        \"metadata\": \"metadata\"\n"
            + "      },\n"
            + "      \"allMetadata\": {\n"
            + "        \"allMetadata\": {\n"
            + "          \"allMetadata\": \"allMetadata\"\n"
            + "        }\n"
            + "      },\n"
            + "      \"conversationId\": {\n"
            + "        \"organizationId\": \"organizationId\",\n"
            + "        \"agentId\": \"agentId\",\n"
            + "        \"type\": \"AGENT\",\n"
            + "        \"appId\": \"appId\",\n"
            + "        \"referenceId\": \"x\"\n"
            + "      },\n"
            + "      \"analysis\": {\n"
            + "        \"userRequest\": \"userRequest\",\n"
            + "        \"agentResponse\": \"agentResponse\",\n"
            + "        \"resolutionStatus\": \"UNKNOWN\",\n"
            + "        \"category\": \"category\",\n"
            + "        \"sentiment\": \"POSITIVE\",\n"
            + "        \"quality\": \"GOOD\",\n"
            + "        \"qualityReason\": \"MISSING_KNOWLEDGE\",\n"
            + "        \"resolvedByMaven\": true,\n"
            + "        \"primaryLanguage\": \"primaryLanguage\",\n"
            + "        \"predictedNps\": 1.1,\n"
            + "        \"csat\": 1.1,\n"
            + "        \"intelligentFieldValues\": [\n"
            + "          {\n"
            + "            \"fieldId\": {\n"
            + "              \"organizationId\": \"organizationId\",\n"
            + "              \"agentId\": \"agentId\",\n"
            + "              \"type\": \"AGENT\",\n"
            + "              \"appId\": \"appId\",\n"
            + "              \"referenceId\": \"x\"\n"
            + "            },\n"
            + "            \"name\": \"name\",\n"
            + "            \"entityId\": {\n"
            + "              \"organizationId\": \"organizationId\",\n"
            + "              \"agentId\": \"agentId\",\n"
            + "              \"type\": \"AGENT\",\n"
            + "              \"appId\": \"appId\",\n"
            + "              \"referenceId\": \"x\"\n"
            + "            },\n"
            + "            \"value\": {\n"
            + "              \"key\": \"value\"\n"
            + "            },\n"
            + "            \"confidence\": 1.1,\n"
            + "            \"rationale\": \"rationale\",\n"
            + "            \"createdAt\": \"2024-01-15T09:30:00Z\",\n"
            + "            \"createdBy\": {\n"
            + "              \"name\": \"name\",\n"
            + "              \"actingAppId\": \"actingAppId\"\n"
            + "            }\n"
            + "          },\n"
            + "          {\n"
            + "            \"fieldId\": {\n"
            + "              \"organizationId\": \"organizationId\",\n"
            + "              \"agentId\": \"agentId\",\n"
            + "              \"type\": \"AGENT\",\n"
            + "              \"appId\": \"appId\",\n"
            + "              \"referenceId\": \"x\"\n"
            + "            },\n"
            + "            \"name\": \"name\",\n"
            + "            \"entityId\": {\n"
            + "              \"organizationId\": \"organizationId\",\n"
            + "              \"agentId\": \"agentId\",\n"
            + "              \"type\": \"AGENT\",\n"
            + "              \"appId\": \"appId\",\n"
            + "              \"referenceId\": \"x\"\n"
            + "            },\n"
            + "            \"value\": {\n"
            + "              \"key\": \"value\"\n"
            + "            },\n"
            + "            \"confidence\": 1.1,\n"
            + "            \"rationale\": \"rationale\",\n"
            + "            \"createdAt\": \"2024-01-15T09:30:00Z\",\n"
            + "            \"createdBy\": {\n"
            + "              \"name\": \"name\",\n"
            + "              \"actingAppId\": \"actingAppId\"\n"
            + "            }\n"
            + "          }\n"
            + "        ]\n"
            + "      },\n"
            + "      \"summary\": {\n"
            + "        \"actionIds\": [\n"
            + "          {\n"
            + "            \"type\": \"AGENT\",\n"
            + "            \"appId\": \"appId\",\n"
            + "            \"referenceId\": \"x\"\n"
            + "          },\n"
            + "          {\n"
            + "            \"type\": \"AGENT\",\n"
            + "            \"appId\": \"appId\",\n"
            + "            \"referenceId\": \"x\"\n"
            + "          }\n"
            + "        ],\n"
            + "        \"incompleteActionIds\": [\n"
            + "          {\n"
            + "            \"type\": \"AGENT\",\n"
            + "            \"appId\": \"appId\",\n"
            + "            \"referenceId\": \"x\"\n"
            + "          },\n"
            + "          {\n"
            + "            \"type\": \"AGENT\",\n"
            + "            \"appId\": \"appId\",\n"
            + "            \"referenceId\": \"x\"\n"
            + "          }\n"
            + "        ],\n"
            + "        \"matchedCharterIds\": [\n"
            + "          {\n"
            + "            \"type\": \"AGENT\",\n"
            + "            \"appId\": \"appId\",\n"
            + "            \"referenceId\": \"x\"\n"
            + "          },\n"
            + "          {\n"
            + "            \"type\": \"AGENT\",\n"
            + "            \"appId\": \"appId\",\n"
            + "            \"referenceId\": \"x\"\n"
            + "          }\n"
            + "        ],\n"
            + "        \"matchedCharterNames\": [\n"
            + "          \"matchedCharterNames\",\n"
            + "          \"matchedCharterNames\"\n"
            + "        ],\n"
            + "        \"matchedSegmentedCharterNames\": [\n"
            + "          \"matchedSegmentedCharterNames\",\n"
            + "          \"matchedSegmentedCharterNames\"\n"
            + "        ],\n"
            + "        \"insertCount\": 1,\n"
            + "        \"thumbsUpCount\": 1,\n"
            + "        \"thumbsDownCount\": 1,\n"
            + "        \"handoffCount\": 1,\n"
            + "        \"userMessageCount\": 1,\n"
            + "        \"botMessageCount\": 1,\n"
            + "        \"csat\": 1.1,\n"
            + "        \"handleTime\": 1000000,\n"
            + "        \"humanAgentResponseDelay\": 1000000,\n"
            + "        \"humanAgents\": [\n"
            + "          \"humanAgents\",\n"
            + "          \"humanAgents\"\n"
            + "        ],\n"
            + "        \"humanAgentsWithInserts\": [\n"
            + "          \"humanAgentsWithInserts\",\n"
            + "          \"humanAgentsWithInserts\"\n"
            + "        ],\n"
            + "        \"users\": [\n"
            + "          \"users\",\n"
            + "          \"users\"\n"
            + "        ],\n"
            + "        \"userIdentifiers\": [\n"
            + "          \"userIdentifiers\",\n"
            + "          \"userIdentifiers\"\n"
            + "        ],\n"
            + "        \"lastUserMessage\": \"lastUserMessage\",\n"
            + "        \"lastBotMessage\": \"lastBotMessage\",\n"
            + "        \"involvedAppIds\": [\n"
            + "          \"involvedAppIds\"\n"
            + "        ]\n"
            + "      },\n"
            + "      \"deleted\": true,\n"
            + "      \"open\": true,\n"
            + "      \"llmEnabled\": true,\n"
            + "      \"simulationContext\": {\n"
            + "        \"additionalPromptText\": \"additionalPromptText\",\n"
            + "        \"persona\": \"CASUAL_BUDDY\",\n"
            + "        \"availableKnowledgeBases\": [\n"
            + "          {\n"
            + "            \"organizationId\": \"organizationId\",\n"
            + "            \"agentId\": \"agentId\",\n"
            + "            \"type\": \"AGENT\",\n"
            + "            \"appId\": \"appId\",\n"
            + "            \"referenceId\": \"x\"\n"
            + "          }\n"
            + "        ],\n"
            + "        \"variantId\": {\n"
            + "          \"type\": \"AGENT\",\n"
            + "          \"appId\": \"appId\",\n"
            + "          \"referenceId\": \"x\"\n"
            + "        },\n"
            + "        \"evaluateWithCharters\": true,\n"
            + "        \"actionMocks\": [\n"
            + "          {\n"
            + "            \"actionId\": {\n"
            + "              \"type\": \"AGENT\",\n"
            + "              \"appId\": \"appId\",\n"
            + "              \"referenceId\": \"x\"\n"
            + "            },\n"
            + "            \"behavior\": {\n"
            + "              \"type\": \"fixedResponse\",\n"
            + "              \"effects\": {},\n"
            + "              \"response\": \"response\",\n"
            + "              \"data\": {},\n"
            + "              \"status\": \"SUCCESS\",\n"
            + "              \"errorMessage\": \"errorMessage\"\n"
            + "            }\n"
            + "          },\n"
            + "          {\n"
            + "            \"actionId\": {\n"
            + "              \"type\": \"AGENT\",\n"
            + "              \"appId\": \"appId\",\n"
            + "              \"referenceId\": \"x\"\n"
            + "            },\n"
            + "            \"behavior\": {\n"
            + "              \"type\": \"fixedResponse\",\n"
            + "              \"effects\": {},\n"
            + "              \"response\": \"response\",\n"
            + "              \"data\": {},\n"
            + "              \"status\": \"SUCCESS\",\n"
            + "              \"errorMessage\": \"errorMessage\"\n"
            + "            }\n"
            + "          }\n"
            + "        ],\n"
            + "        \"defaultActionBehavior\": {\n"
            + "          \"type\": \"fixedResponse\",\n"
            + "          \"effects\": {\n"
            + "            \"conversationMetadata\": {},\n"
            + "            \"userData\": {}\n"
            + "          },\n"
            + "          \"response\": \"response\",\n"
            + "          \"data\": {\n"
            + "            \"data\": {\n"
            + "              \"key\": \"value\"\n"
            + "            }\n"
            + "          },\n"
            + "          \"status\": \"SUCCESS\",\n"
            + "          \"errorMessage\": \"errorMessage\"\n"
            + "        }\n"
            + "      },\n"
            + "      \"executionMode\": \"LIVE\",\n"
            + "      \"relatedEntities\": {\n"
            + "        \"SPAWN_FROM\": [\n"
            + "          {\n"
            + "            \"organizationId\": \"organizationId\",\n"
            + "            \"agentId\": \"agentId\",\n"
            + "            \"type\": \"AGENT\",\n"
            + "            \"appId\": \"appId\",\n"
            + "            \"referenceId\": \"x\"\n"
            + "          },\n"
            + "          {\n"
            + "            \"organizationId\": \"organizationId\",\n"
            + "            \"agentId\": \"agentId\",\n"
            + "            \"type\": \"AGENT\",\n"
            + "            \"appId\": \"appId\",\n"
            + "            \"referenceId\": \"x\"\n"
            + "          }\n"
            + "        ]\n"
            + "      },\n"
            + "      \"conversationMode\": \"VOICE\",\n"
            + "      \"variantId\": {\n"
            + "        \"organizationId\": \"organizationId\",\n"
            + "        \"agentId\": \"agentId\",\n"
            + "        \"type\": \"AGENT\",\n"
            + "        \"appId\": \"appId\",\n"
            + "        \"referenceId\": \"x\"\n"
            + "      }\n"
            + "    },\n"
            + "    {\n"
            + "      \"responseConfig\": {\n"
            + "        \"capabilities\": [\n"
            + "          \"MARKDOWN\",\n"
            + "          \"MARKDOWN\"\n"
            + "        ],\n"
            + "        \"isCopilot\": true,\n"
            + "        \"responseLength\": \"SHORT\",\n"
            + "        \"preferredLanguage\": \"preferredLanguage\",\n"
            + "        \"contextFilter\": {\n"
            + "          \"scopeType\": \"byEntities\",\n"
            + "          \"entities\": [\n"
            + "            {\n"
            + "              \"entityId\": {\n"
            + "                \"organizationId\": \"organizationId\",\n"
            + "                \"agentId\": \"agentId\",\n"
            + "                \"type\": \"AGENT\",\n"
            + "                \"appId\": \"appId\",\n"
            + "                \"referenceId\": \"x\"\n"
            + "              }\n"
            + "            }\n"
            + "          ]\n"
            + "        }\n"
            + "      },\n"
            + "      \"subject\": \"subject\",\n"
            + "      \"url\": \"url\",\n"
            + "      \"createdAt\": \"2024-01-15T09:30:00Z\",\n"
            + "      \"updatedAt\": \"2024-01-15T09:30:00Z\",\n"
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
            + "      },\n"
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
            + "      },\n"
            + "      \"tags\": [\n"
            + "        \"tags\"\n"
            + "      ],\n"
            + "      \"metadata\": {\n"
            + "        \"metadata\": \"metadata\"\n"
            + "      },\n"
            + "      \"allMetadata\": {\n"
            + "        \"allMetadata\": {\n"
            + "          \"allMetadata\": \"allMetadata\"\n"
            + "        }\n"
            + "      },\n"
            + "      \"conversationId\": {\n"
            + "        \"organizationId\": \"organizationId\",\n"
            + "        \"agentId\": \"agentId\",\n"
            + "        \"type\": \"AGENT\",\n"
            + "        \"appId\": \"appId\",\n"
            + "        \"referenceId\": \"x\"\n"
            + "      },\n"
            + "      \"analysis\": {\n"
            + "        \"userRequest\": \"userRequest\",\n"
            + "        \"agentResponse\": \"agentResponse\",\n"
            + "        \"resolutionStatus\": \"UNKNOWN\",\n"
            + "        \"category\": \"category\",\n"
            + "        \"sentiment\": \"POSITIVE\",\n"
            + "        \"quality\": \"GOOD\",\n"
            + "        \"qualityReason\": \"MISSING_KNOWLEDGE\",\n"
            + "        \"resolvedByMaven\": true,\n"
            + "        \"primaryLanguage\": \"primaryLanguage\",\n"
            + "        \"predictedNps\": 1.1,\n"
            + "        \"csat\": 1.1,\n"
            + "        \"intelligentFieldValues\": [\n"
            + "          {\n"
            + "            \"fieldId\": {\n"
            + "              \"organizationId\": \"organizationId\",\n"
            + "              \"agentId\": \"agentId\",\n"
            + "              \"type\": \"AGENT\",\n"
            + "              \"appId\": \"appId\",\n"
            + "              \"referenceId\": \"x\"\n"
            + "            },\n"
            + "            \"name\": \"name\",\n"
            + "            \"entityId\": {\n"
            + "              \"organizationId\": \"organizationId\",\n"
            + "              \"agentId\": \"agentId\",\n"
            + "              \"type\": \"AGENT\",\n"
            + "              \"appId\": \"appId\",\n"
            + "              \"referenceId\": \"x\"\n"
            + "            },\n"
            + "            \"value\": {\n"
            + "              \"key\": \"value\"\n"
            + "            },\n"
            + "            \"confidence\": 1.1,\n"
            + "            \"rationale\": \"rationale\",\n"
            + "            \"createdAt\": \"2024-01-15T09:30:00Z\",\n"
            + "            \"createdBy\": {\n"
            + "              \"name\": \"name\",\n"
            + "              \"actingAppId\": \"actingAppId\"\n"
            + "            }\n"
            + "          },\n"
            + "          {\n"
            + "            \"fieldId\": {\n"
            + "              \"organizationId\": \"organizationId\",\n"
            + "              \"agentId\": \"agentId\",\n"
            + "              \"type\": \"AGENT\",\n"
            + "              \"appId\": \"appId\",\n"
            + "              \"referenceId\": \"x\"\n"
            + "            },\n"
            + "            \"name\": \"name\",\n"
            + "            \"entityId\": {\n"
            + "              \"organizationId\": \"organizationId\",\n"
            + "              \"agentId\": \"agentId\",\n"
            + "              \"type\": \"AGENT\",\n"
            + "              \"appId\": \"appId\",\n"
            + "              \"referenceId\": \"x\"\n"
            + "            },\n"
            + "            \"value\": {\n"
            + "              \"key\": \"value\"\n"
            + "            },\n"
            + "            \"confidence\": 1.1,\n"
            + "            \"rationale\": \"rationale\",\n"
            + "            \"createdAt\": \"2024-01-15T09:30:00Z\",\n"
            + "            \"createdBy\": {\n"
            + "              \"name\": \"name\",\n"
            + "              \"actingAppId\": \"actingAppId\"\n"
            + "            }\n"
            + "          }\n"
            + "        ]\n"
            + "      },\n"
            + "      \"summary\": {\n"
            + "        \"actionIds\": [\n"
            + "          {\n"
            + "            \"type\": \"AGENT\",\n"
            + "            \"appId\": \"appId\",\n"
            + "            \"referenceId\": \"x\"\n"
            + "          },\n"
            + "          {\n"
            + "            \"type\": \"AGENT\",\n"
            + "            \"appId\": \"appId\",\n"
            + "            \"referenceId\": \"x\"\n"
            + "          }\n"
            + "        ],\n"
            + "        \"incompleteActionIds\": [\n"
            + "          {\n"
            + "            \"type\": \"AGENT\",\n"
            + "            \"appId\": \"appId\",\n"
            + "            \"referenceId\": \"x\"\n"
            + "          },\n"
            + "          {\n"
            + "            \"type\": \"AGENT\",\n"
            + "            \"appId\": \"appId\",\n"
            + "            \"referenceId\": \"x\"\n"
            + "          }\n"
            + "        ],\n"
            + "        \"matchedCharterIds\": [\n"
            + "          {\n"
            + "            \"type\": \"AGENT\",\n"
            + "            \"appId\": \"appId\",\n"
            + "            \"referenceId\": \"x\"\n"
            + "          },\n"
            + "          {\n"
            + "            \"type\": \"AGENT\",\n"
            + "            \"appId\": \"appId\",\n"
            + "            \"referenceId\": \"x\"\n"
            + "          }\n"
            + "        ],\n"
            + "        \"matchedCharterNames\": [\n"
            + "          \"matchedCharterNames\",\n"
            + "          \"matchedCharterNames\"\n"
            + "        ],\n"
            + "        \"matchedSegmentedCharterNames\": [\n"
            + "          \"matchedSegmentedCharterNames\",\n"
            + "          \"matchedSegmentedCharterNames\"\n"
            + "        ],\n"
            + "        \"insertCount\": 1,\n"
            + "        \"thumbsUpCount\": 1,\n"
            + "        \"thumbsDownCount\": 1,\n"
            + "        \"handoffCount\": 1,\n"
            + "        \"userMessageCount\": 1,\n"
            + "        \"botMessageCount\": 1,\n"
            + "        \"csat\": 1.1,\n"
            + "        \"handleTime\": 1000000,\n"
            + "        \"humanAgentResponseDelay\": 1000000,\n"
            + "        \"humanAgents\": [\n"
            + "          \"humanAgents\",\n"
            + "          \"humanAgents\"\n"
            + "        ],\n"
            + "        \"humanAgentsWithInserts\": [\n"
            + "          \"humanAgentsWithInserts\",\n"
            + "          \"humanAgentsWithInserts\"\n"
            + "        ],\n"
            + "        \"users\": [\n"
            + "          \"users\",\n"
            + "          \"users\"\n"
            + "        ],\n"
            + "        \"userIdentifiers\": [\n"
            + "          \"userIdentifiers\",\n"
            + "          \"userIdentifiers\"\n"
            + "        ],\n"
            + "        \"lastUserMessage\": \"lastUserMessage\",\n"
            + "        \"lastBotMessage\": \"lastBotMessage\",\n"
            + "        \"involvedAppIds\": [\n"
            + "          \"involvedAppIds\"\n"
            + "        ]\n"
            + "      },\n"
            + "      \"deleted\": true,\n"
            + "      \"open\": true,\n"
            + "      \"llmEnabled\": true,\n"
            + "      \"simulationContext\": {\n"
            + "        \"additionalPromptText\": \"additionalPromptText\",\n"
            + "        \"persona\": \"CASUAL_BUDDY\",\n"
            + "        \"availableKnowledgeBases\": [\n"
            + "          {\n"
            + "            \"organizationId\": \"organizationId\",\n"
            + "            \"agentId\": \"agentId\",\n"
            + "            \"type\": \"AGENT\",\n"
            + "            \"appId\": \"appId\",\n"
            + "            \"referenceId\": \"x\"\n"
            + "          }\n"
            + "        ],\n"
            + "        \"variantId\": {\n"
            + "          \"type\": \"AGENT\",\n"
            + "          \"appId\": \"appId\",\n"
            + "          \"referenceId\": \"x\"\n"
            + "        },\n"
            + "        \"evaluateWithCharters\": true,\n"
            + "        \"actionMocks\": [\n"
            + "          {\n"
            + "            \"actionId\": {\n"
            + "              \"type\": \"AGENT\",\n"
            + "              \"appId\": \"appId\",\n"
            + "              \"referenceId\": \"x\"\n"
            + "            },\n"
            + "            \"behavior\": {\n"
            + "              \"type\": \"fixedResponse\",\n"
            + "              \"effects\": {},\n"
            + "              \"response\": \"response\",\n"
            + "              \"data\": {},\n"
            + "              \"status\": \"SUCCESS\",\n"
            + "              \"errorMessage\": \"errorMessage\"\n"
            + "            }\n"
            + "          },\n"
            + "          {\n"
            + "            \"actionId\": {\n"
            + "              \"type\": \"AGENT\",\n"
            + "              \"appId\": \"appId\",\n"
            + "              \"referenceId\": \"x\"\n"
            + "            },\n"
            + "            \"behavior\": {\n"
            + "              \"type\": \"fixedResponse\",\n"
            + "              \"effects\": {},\n"
            + "              \"response\": \"response\",\n"
            + "              \"data\": {},\n"
            + "              \"status\": \"SUCCESS\",\n"
            + "              \"errorMessage\": \"errorMessage\"\n"
            + "            }\n"
            + "          }\n"
            + "        ],\n"
            + "        \"defaultActionBehavior\": {\n"
            + "          \"type\": \"fixedResponse\",\n"
            + "          \"effects\": {\n"
            + "            \"conversationMetadata\": {},\n"
            + "            \"userData\": {}\n"
            + "          },\n"
            + "          \"response\": \"response\",\n"
            + "          \"data\": {\n"
            + "            \"data\": {\n"
            + "              \"key\": \"value\"\n"
            + "            }\n"
            + "          },\n"
            + "          \"status\": \"SUCCESS\",\n"
            + "          \"errorMessage\": \"errorMessage\"\n"
            + "        }\n"
            + "      },\n"
            + "      \"executionMode\": \"LIVE\",\n"
            + "      \"relatedEntities\": {\n"
            + "        \"SPAWN_FROM\": [\n"
            + "          {\n"
            + "            \"organizationId\": \"organizationId\",\n"
            + "            \"agentId\": \"agentId\",\n"
            + "            \"type\": \"AGENT\",\n"
            + "            \"appId\": \"appId\",\n"
            + "            \"referenceId\": \"x\"\n"
            + "          },\n"
            + "          {\n"
            + "            \"organizationId\": \"organizationId\",\n"
            + "            \"agentId\": \"agentId\",\n"
            + "            \"type\": \"AGENT\",\n"
            + "            \"appId\": \"appId\",\n"
            + "            \"referenceId\": \"x\"\n"
            + "          }\n"
            + "        ]\n"
            + "      },\n"
            + "      \"conversationMode\": \"VOICE\",\n"
            + "      \"variantId\": {\n"
            + "        \"organizationId\": \"organizationId\",\n"
            + "        \"agentId\": \"agentId\",\n"
            + "        \"type\": \"AGENT\",\n"
            + "        \"appId\": \"appId\",\n"
            + "        \"referenceId\": \"x\"\n"
            + "      }\n"
            + "    }\n"
            + "  ],\n"
            + "  \"totalElements\": 1000000,\n"
            + "  \"nextCursor\": \"nextCursor\"\n"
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
    public void testDeliverMessage() throws Exception {
        server.enqueue(new MockResponse()
            .setResponseCode(200)
            .setBody("{\"status\":\"DELIVERED\",\"conversationId\":{\"type\":\"CONVERSATION\",\"appId\":\"chat-app\",\"referenceId\":\"conversation-0\",\"organizationId\":\"acme\",\"agentId\":\"support\"}}"));
        DeliverMessageResponse response = client.conversation().deliverMessage(
            DeliverMessageRequest.conversation(
                DeliverConversationMessageRequest
                    .builder()
                    .conversationId(
                        EntityIdWithoutAgent
                            .builder()
                            .type(EntityType.CONVERSATION)
                            .appId("chat-app")
                            .referenceId("conversation-0")
                            .build()
                    )
                    .content(
                        DeliverContent.message(
                            ConversationMessageRequest
                                .builder()
                                .conversationMessageId(
                                    EntityIdBase
                                        .builder()
                                        .referenceId("message-0")
                                        .build()
                                )
                                .userId(
                                    EntityIdBase
                                        .builder()
                                        .referenceId("human-agent-0")
                                        .build()
                                )
                                .text("Hi, I'm Priya. I can help with your refund.")
                                .userMessageType(UserConversationMessageType.HUMAN_AGENT)
                                .build()
                        )
                    )
                    .build()
            )
        );
        RecordedRequest request = server.takeRequest();
        Assertions.assertNotNull(request);
        Assertions.assertEquals("POST", request.getMethod());
        // Validate request body
        String actualRequestBody = request.getBody().readUtf8();
        String expectedRequestBody = ""
            + "{\n"
            + "  \"type\": \"conversation\",\n"
            + "  \"conversationId\": {\n"
            + "    \"type\": \"CONVERSATION\",\n"
            + "    \"appId\": \"chat-app\",\n"
            + "    \"referenceId\": \"conversation-0\"\n"
            + "  },\n"
            + "  \"content\": {\n"
            + "    \"contentType\": \"message\",\n"
            + "    \"conversationMessageId\": {\n"
            + "      \"referenceId\": \"message-0\"\n"
            + "    },\n"
            + "    \"userId\": {\n"
            + "      \"referenceId\": \"human-agent-0\"\n"
            + "    },\n"
            + "    \"text\": \"Hi, I'm Priya. I can help with your refund.\",\n"
            + "    \"userMessageType\": \"HUMAN_AGENT\"\n"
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
            + "  \"status\": \"DELIVERED\",\n"
            + "  \"conversationId\": {\n"
            + "    \"type\": \"CONVERSATION\",\n"
            + "    \"appId\": \"chat-app\",\n"
            + "    \"referenceId\": \"conversation-0\",\n"
            + "    \"organizationId\": \"acme\",\n"
            + "    \"agentId\": \"support\"\n"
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
