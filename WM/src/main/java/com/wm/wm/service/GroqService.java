package com.wm.wm.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.*;

@Service
public class GroqService {

    private static final String MODEL = "openai/gpt-oss-20b";

    private static final String GROQ_URL =
            "https://api.groq.com/openai/v1/chat/completions";

    private final RestTemplate restTemplate;
    private final ObjectMapper objectMapper;

    @Value("${groq.api.key}")
    private String groqApiKey;

    public GroqService() {
        this.restTemplate = new RestTemplate();
        this.objectMapper = new ObjectMapper();
    }

    // =========================================================
    // GENERIC WATERMASTER REQUEST UNDERSTANDING
    // =========================================================

    public WaterMasterToolRequest understandWithTool(
            String userMessage,
            List<Map<String, String>> conversationHistory
    ) {

        try {

            String systemPrompt = """
                    You are the AI understanding layer of the WaterMaster
                    water management application.

                    Understand what the user means.

                    Do NOT answer the user's question yourself when the
                    question requires WaterMaster application data.

                    Do NOT use hardcoded questions.
                    Do NOT use hardcoded question-to-answer mappings.
                    Do NOT use hardcoded resident names.
                    Do NOT invent database information.

                    WaterMaster contains these application areas:

                    COMMUNITY
                    RESIDENT
                    HOUSEHOLD
                    METER
                    WATER_USAGE
                    BILLING
                    INVOICE
                    PAYMENT
                    TARIFF
                    BILLING_CYCLE
                    BULK_PURCHASE
                    NOTIFICATION
                    ALERT
                    COST_DISTRIBUTION
                    PAYMENT_DELAY
                    REPORT
                    SUPPORT
                    ANNOUNCEMENT
                    PROFILE

                    Understand natural language semantically.

                    Determine:

                    domain
                    entity
                    action
                    scope
                    timeType
                    month
                    year
                    requestedInformation

                    ACTION:

                    GET = retrieve a specific item or specific details
                    LIST = retrieve multiple records
                    COUNT = count records
                    EXPLAIN = explain how a WaterMaster feature works

                    SCOPE:

                    CURRENT_USER = data belonging to the authenticated user
                    CURRENT_COMMUNITY = data belonging to the authenticated
                    user's community

                    TIME:

                    CURRENT = current month/period
                    LAST_MONTH = previous month
                    MONTH = explicitly specified month/year
                    HISTORY = historical information
                    NONE = no time restriction

                    If the user explicitly mentions a month, provide the
                    month number.

                    If the user explicitly mentions a year, provide the
                    four digit year.

                    If the user does NOT mention a month or year,
                    OMIT month and year completely.

                    NEVER send null for month or year.

                    requestedInformation must contain a short semantic
                    description of what the user wants.

                    The backend is responsible for authentication,
                    authorization and retrieving actual database data.

                    For a general question that does not require WaterMaster
                    database information, do not create a database request.
                    """;

            List<Map<String, String>> messages =
                    new ArrayList<>();

            messages.add(
                    Map.of(
                            "role",
                            "system",
                            "content",
                            systemPrompt
                    )
            );

            if (conversationHistory != null) {

                for (Map<String, String> history :
                        conversationHistory) {

                    if (history == null) {
                        continue;
                    }

                    String role = history.get("role");
                    String content = history.get("content");

                    if (role == null || role.isBlank()) {
                        role = "user";
                    }

                    if (content == null || content.isBlank()) {
                        continue;
                    }

                    messages.add(
                            Map.of(
                                    "role",
                                    role,
                                    "content",
                                    content
                            )
                    );
                }
            }

            if (userMessage == null ||
                    userMessage.isBlank()) {

                return null;
            }

            messages.add(
                    Map.of(
                            "role",
                            "user",
                            "content",
                            userMessage
                    )
            );

            Map<String, Object> requestBody =
                    new LinkedHashMap<>();

            requestBody.put(
                    "model",
                    MODEL
            );

            requestBody.put(
                    "messages",
                    messages
            );

            requestBody.put(
                    "temperature",
                    0
            );

            // =====================================================
            // WATERMASTER TOOL
            // =====================================================

            Map<String, Object> function =
                    new LinkedHashMap<>();

            function.put(
                    "name",
                    "watermaster_data"
            );

            function.put(
                    "description",
                    """
                    Retrieves authorized WaterMaster application
                    data from the backend database.
                    """
            );

            Map<String, Object> parameters =
                    new LinkedHashMap<>();

            parameters.put(
                    "type",
                    "object"
            );

            Map<String, Object> properties =
                    new LinkedHashMap<>();

            // -----------------------------------------------------
            // DOMAIN
            // -----------------------------------------------------

            properties.put(
                    "domain",
                    Map.of(
                            "type",
                            "string",
                            "description",
                            """
                            Main WaterMaster application domain such as
                            COMMUNITY, RESIDENT, HOUSEHOLD, METER,
                            WATER_USAGE, BILLING, INVOICE, PAYMENT,
                            TARIFF, BILLING_CYCLE, BULK_PURCHASE,
                            NOTIFICATION, ALERT, COST_DISTRIBUTION,
                            PAYMENT_DELAY, REPORT, SUPPORT,
                            ANNOUNCEMENT or PROFILE.
                            """
                    )
            );

            // -----------------------------------------------------
            // ENTITY
            // -----------------------------------------------------

            properties.put(
                    "entity",
                    Map.of(
                            "type",
                            "string",
                            "description",
                            """
                            Specific WaterMaster entity involved in
                            the request.
                            """
                    )
            );

            // -----------------------------------------------------
            // ACTION
            // -----------------------------------------------------

            properties.put(
                    "action",
                    Map.of(
                            "type",
                            "string",
                            "enum",
                            List.of(
                                    "GET",
                                    "LIST",
                                    "COUNT",
                                    "EXPLAIN"
                            )
                    )
            );

            // -----------------------------------------------------
            // SCOPE
            // -----------------------------------------------------

            properties.put(
                    "scope",
                    Map.of(
                            "type",
                            "string",
                            "enum",
                            List.of(
                                    "CURRENT_USER",
                                    "CURRENT_COMMUNITY"
                            )
                    )
            );

            // -----------------------------------------------------
            // TIME TYPE
            // -----------------------------------------------------

            properties.put(
                    "timeType",
                    Map.of(
                            "type",
                            "string",
                            "enum",
                            List.of(
                                    "CURRENT",
                                    "LAST_MONTH",
                                    "MONTH",
                                    "HISTORY",
                                    "NONE"
                            )
                    )
            );

            // -----------------------------------------------------
            // MONTH
            // IMPORTANT:
            // Optional integer. Do not use anyOf/null.
            // -----------------------------------------------------

            properties.put(
                    "month",
                    Map.of(
                            "type",
                            "integer",
                            "description",
                            """
                            Month number from 1 to 12.
                            Include only when the user specifies a month.
                            Otherwise omit this property.
                            """
                    )
            );

            // -----------------------------------------------------
            // YEAR
            // IMPORTANT:
            // Optional integer. Do not use anyOf/null.
            // -----------------------------------------------------

            properties.put(
                    "year",
                    Map.of(
                            "type",
                            "integer",
                            "description",
                            """
                            Four digit year.
                            Include only when the user specifies a year.
                            Otherwise omit this property.
                            """
                    )
            );

            // -----------------------------------------------------
            // REQUESTED INFORMATION
            // -----------------------------------------------------

            properties.put(
                    "requestedInformation",
                    Map.of(
                            "type",
                            "string",
                            "description",
                            """
                            Semantic description of exactly what
                            information the user wants.
                            """
                    )
            );

            // -----------------------------------------------------
            // OPTIONAL COMMUNITY NAME
            // -----------------------------------------------------

            properties.put(
                    "communityName",
                    Map.of(
                            "type",
                            "string",
                            "description",
                            """
                            Explicit community name mentioned by
                            the user. Omit if not mentioned.
                            """
                    )
            );

            // -----------------------------------------------------
            // OPTIONAL RESIDENT NAME
            // -----------------------------------------------------

            properties.put(
                    "residentName",
                    Map.of(
                            "type",
                            "string",
                            "description",
                            """
                            Explicit resident name mentioned by
                            the user. Omit if not mentioned.
                            """
                    )
            );

            // -----------------------------------------------------
            // OPTIONAL REFERENCE
            // -----------------------------------------------------

            properties.put(
                    "reference",
                    Map.of(
                            "type",
                            "string",
                            "description",
                            """
                            Reference to something from the
                            previous conversation. Omit if unused.
                            """
                    )
            );

            parameters.put(
                    "properties",
                    properties
            );

            // Only truly necessary fields are required.
            parameters.put(
                    "required",
                    List.of(
                            "domain",
                            "entity",
                            "action",
                            "scope",
                            "timeType",
                            "requestedInformation"
                    )
            );

            function.put(
                    "parameters",
                    parameters
            );

            Map<String, Object> tool =
                    new LinkedHashMap<>();

            tool.put(
                    "type",
                    "function"
            );

            tool.put(
                    "function",
                    function
            );

            requestBody.put(
                    "tools",
                    List.of(tool)
            );

            // IMPORTANT:
            // auto allows general questions to be answered
            // without forcing a database tool call.
            requestBody.put(
                    "tool_choice",
                    "auto"
            );

            // =====================================================
            // SEND REQUEST
            // =====================================================

            HttpHeaders headers =
                    new HttpHeaders();

            headers.setContentType(
                    MediaType.APPLICATION_JSON
            );

            headers.setBearerAuth(
                    groqApiKey
            );

            HttpEntity<Map<String, Object>> entity =
                    new HttpEntity<>(
                            requestBody,
                            headers
                    );

            ResponseEntity<String> response =
                    restTemplate.exchange(
                            GROQ_URL,
                            HttpMethod.POST,
                            entity,
                            String.class
                    );

            if (!response.getStatusCode().is2xxSuccessful()) {

                System.out.println(
                        "Groq intent understanding failed: "
                                + response.getStatusCode()
                );

                System.out.println(
                        "Groq response: "
                                + response.getBody()
                );

                return null;
            }

            return parseToolResponse(
                    response.getBody()
            );

        } catch (Exception e) {

            System.out.println(
                    "Groq intent understanding error: "
                            + e.getMessage()
            );

            return null;
        }
    }

    // =========================================================
    // PARSE TOOL RESPONSE
    // =========================================================

    private WaterMasterToolRequest parseToolResponse(
            String responseBody
    ) {

        try {

            if (responseBody == null ||
                    responseBody.isBlank()) {

                return null;
            }

            JsonNode root =
                    objectMapper.readTree(
                            responseBody
                    );

            JsonNode choices =
                    root.path("choices");

            if (!choices.isArray() ||
                    choices.isEmpty()) {

                return null;
            }

            JsonNode message =
                    choices
                            .get(0)
                            .path("message");

            JsonNode toolCalls =
                    message.path("tool_calls");

            // No tool call means this is probably a
            // general question.
            if (!toolCalls.isArray() ||
                    toolCalls.isEmpty()) {

                return null;
            }

            JsonNode toolCall =
                    toolCalls.get(0);

            String toolName =
                    toolCall
                            .path("function")
                            .path("name")
                            .asText(null);

            if (toolName == null) {
                return null;
            }

            JsonNode argumentsNode =
                    toolCall
                            .path("function")
                            .path("arguments");

            if (argumentsNode.isMissingNode() ||
                    argumentsNode.isNull()) {

                return null;
            }

            String argumentsJson;

            if (argumentsNode.isTextual()) {

                argumentsJson =
                        argumentsNode.asText();

            } else {

                argumentsJson =
                        argumentsNode.toString();
            }

            if (argumentsJson == null ||
                    argumentsJson.isBlank()) {

                return null;
            }

            return new WaterMasterToolRequest(
                    toolName,
                    argumentsJson
            );

        } catch (Exception e) {

            System.out.println(
                    "Groq tool response parsing error: "
                            + e.getMessage()
            );

            return null;
        }
    }

    // =========================================================
    // RESPONSE USING AUTHORIZED DATABASE DATA
    // =========================================================

    public String generateDataResponse(
            String userQuestion,
            String authorizedData
    ) {

        try {

            String systemPrompt = """
                    You are the WaterMaster AI assistant.

                    Answer the user's question using ONLY the
                    authorized WaterMaster data provided by the backend.

                    The backend has already applied authentication
                    and authorization.

                    Never invent database information.

                    Never invent:
                    names
                    flat numbers
                    bills
                    payments
                    amounts
                    usage
                    dates
                    statuses
                    counts

                    Use the supplied data as the source of truth.

                    If multiple records exist, select and summarize
                    the records relevant to the user's question.

                    If the user asks for a count, calculate the count
                    from the supplied records.

                    If the user asks about payment status, clearly
                    distinguish PAID, PARTIAL and UNPAID.

                    If no matching record exists, say so clearly.

                    Keep the answer concise and natural.
                    """;

            List<Map<String, String>> messages =
                    new ArrayList<>();

            messages.add(
                    Map.of(
                            "role",
                            "system",
                            "content",
                            systemPrompt
                    )
            );

            messages.add(
                    Map.of(
                            "role",
                            "user",
                            "content",
                            """
                            User question:
                            %s

                            Authorized WaterMaster data:
                            %s
                            """.formatted(
                                    userQuestion,
                                    authorizedData == null
                                            ? ""
                                            : authorizedData
                            )
                    )
            );

            return generateChatCompletion(
                    messages
            );

        } catch (Exception e) {

            System.out.println(
                    "Groq data response error: "
                            + e.getMessage()
            );

            return "I could not generate a response right now.";
        }
    }

    // =========================================================
    // GENERAL QUESTION RESPONSE
    // =========================================================

    public String generatePublicResponse(
            String userQuestion
    ) {

        try {

            String systemPrompt = """
                    You are the WaterMaster AI assistant.

                    Answer general questions clearly and naturally.

                    You can explain basic concepts about:
                    water management,
                    water usage,
                    meter readings,
                    billing,
                    invoices,
                    payments,
                    tariffs,
                    notifications,
                    reports,
                    and the WaterMaster application.

                    Do not invent private database information.

                    If the user asks for personal or
                    community-specific database information,
                    that information must be obtained through
                    the authenticated WaterMaster backend.
                    """;

            List<Map<String, String>> messages =
                    new ArrayList<>();

            messages.add(
                    Map.of(
                            "role",
                            "system",
                            "content",
                            systemPrompt
                    )
            );

            messages.add(
                    Map.of(
                            "role",
                            "user",
                            "content",
                            userQuestion == null
                                    ? ""
                                    : userQuestion
                    )
            );

            return generateChatCompletion(
                    messages
            );

        } catch (Exception e) {

            System.out.println(
                    "Groq public response error: "
                            + e.getMessage()
            );

            return "I could not generate a response right now.";
        }
    }

    // =========================================================
    // GENERIC CHAT COMPLETION
    // =========================================================

    private String generateChatCompletion(
            List<Map<String, String>> messages
    ) {

        try {

            Map<String, Object> requestBody =
                    new LinkedHashMap<>();

            requestBody.put(
                    "model",
                    MODEL
            );

            requestBody.put(
                    "messages",
                    messages
            );

            requestBody.put(
                    "temperature",
                    0.2
            );

            HttpHeaders headers =
                    new HttpHeaders();

            headers.setContentType(
                    MediaType.APPLICATION_JSON
            );

            headers.setBearerAuth(
                    groqApiKey
            );

            HttpEntity<Map<String, Object>> entity =
                    new HttpEntity<>(
                            requestBody,
                            headers
                    );

            ResponseEntity<String> response =
                    restTemplate.exchange(
                            GROQ_URL,
                            HttpMethod.POST,
                            entity,
                            String.class
                    );

            if (!response.getStatusCode().is2xxSuccessful()) {

                System.out.println(
                        "Groq chat failed: "
                                + response.getStatusCode()
                );

                System.out.println(
                        "Groq response: "
                                + response.getBody()
                );

                return "I could not connect to the AI service right now.";
            }

            JsonNode root =
                    objectMapper.readTree(
                            response.getBody()
                    );

            JsonNode content =
                    root.path("choices")
                            .path(0)
                            .path("message")
                            .path("content");

            if (content.isMissingNode() ||
                    content.isNull()) {

                return "I could not generate a response right now.";
            }

            return content.asText();

        } catch (Exception e) {

            System.out.println(
                    "Groq chat completion error: "
                            + e.getMessage()
            );

            return "I could not connect to the AI service right now.";
        }
    }
// =========================================================
// PERSONALIZED WATER-SAVING RECOMMENDATIONS
// =========================================================

    public String generateRecommendations(
            String residentData
    ) {

        try {

            String systemPrompt = """
                You are the recommendation engine of the
                WaterMaster water management application.

                Your task is to generate personalized WATER-SAVING
                recommendations for ONE resident.

                The backend provides actual WaterMaster data about
                the resident's water usage. The data may also contain
                billing information because billing is one of the
                events that triggers recommendation generation.

                Billing information is provided only as supporting
                context to understand the resident's water consumption.

                Your recommendations MUST ALWAYS be about saving,
                conserving, monitoring, or using water efficiently.

                IMPORTANT RULES:

                1. Use ONLY the supplied WaterMaster data.
                2. Never invent database values.
                3. Never invent water usage amounts.
                4. Never invent dates.
                5. Never invent resident information.
                6. Never invent meter readings.
                7. Never invent billing information.
                8. Never invent payment information.
                9. Recommendations must be personalized to the
                   individual resident based on the supplied data.
                10. Generate exactly 3 recommendations.
                11. Every recommendation must provide a practical
                    water-saving or water-conservation action.
                12. Recommendations may address unusual water usage,
                    increasing consumption, repeated high usage,
                    inefficient usage patterns, possible leakage
                    indicators, water-efficient habits, or monitoring
                    water consumption.
                13. If the supplied data shows an unusual increase
                    in consumption, the recommendation may suggest
                    checking for leaks or unusual water usage.
                14. If the supplied data shows consistently low
                    consumption, the recommendation may encourage
                    maintaining efficient water-use habits.
                15. If historical usage is available, use the history
                    to identify meaningful water-consumption patterns.
                16. Billing data may be considered only to understand
                    the resident's consumption context.
                17. DO NOT give advice about saving money.
                18. DO NOT give advice about reducing the bill amount.
                19. DO NOT give advice about paying bills.
                20. DO NOT give advice about payment deadlines.
                21. DO NOT give advice about late fees.
                22. DO NOT give financial advice.
                23. DO NOT recommend payment methods.
                24. DO NOT mention bill amounts, payment amounts,
                    financial savings, or monetary benefits.
                25. DO NOT make the recommendation about tariffs,
                    charges, invoices, payments, or billing.
                26. Even when recommendations are generated after
                    bill generation, the output must remain strictly
                    focused on WATER-SAVING behavior.
                27. Do not mention internal database fields.
                28. Do not mention that you are an AI.
                29. Do not use resident names unless they are actually
                    present in the supplied data.
                30. Do not make medical, legal, or safety claims.

                GOOD recommendation topics include:

                - reducing unnecessary water usage
                - checking for possible water leakage
                - improving daily water-use habits
                - monitoring unusual consumption
                - maintaining efficient water usage
                - avoiding unnecessary running water
                - using water-efficient fixtures
                - comparing current consumption with previous usage
                - reducing water wastage
                - improving household water conservation

                BAD recommendation topics include:

                - saving money
                - reducing bill amount
                - paying bills
                - payment deadlines
                - late fees
                - payment methods
                - financial savings
                - tariff selection
                - invoice management
                - monetary benefits

                The trigger that caused the recommendation generation
                does NOT change the recommendation topic.

                Whether the recommendation was triggered by a meter
                reading or by bill generation, ALWAYS generate
                WATER-SAVING recommendations only.

                The recommendations should be specific to the supplied
                resident data and should not simply repeat generic
                water-saving statements.

                Return EXACTLY this JSON structure:

                {
                  "recommendations": [
                    {
                      "title": "short water-saving recommendation title",
                      "description": "personalized water-saving recommendation"
                    },
                    {
                      "title": "short water-saving recommendation title",
                      "description": "personalized water-saving recommendation"
                    },
                    {
                      "title": "short water-saving recommendation title",
                      "description": "personalized water-saving recommendation"
                    }
                  ]
                }

                Return JSON only.
                Do not use markdown.
                Do not add explanations outside the JSON.
                """;

            List<Map<String, String>> messages =
                    new ArrayList<>();

            messages.add(
                    Map.of(
                            "role",
                            "system",
                            "content",
                            systemPrompt
                    )
            );

            messages.add(
                    Map.of(
                            "role",
                            "user",
                            "content",
                            """
                            Actual WaterMaster data for this resident:
    
                            %s
    
                            Generate exactly 3 personalized
                            WATER-SAVING recommendations.
    
                            The recommendations must focus ONLY on
                            water conservation and efficient water usage.
                            """.formatted(
                                    residentData == null
                                            ? ""
                                            : residentData
                            )
                    )
            );

            return generateChatCompletion(
                    messages
            );

        } catch (Exception e) {

            System.out.println(
                    "Groq recommendation generation error: "
                            + e.getMessage()
            );

            return null;
        }
    }
 }