package com.wm.wm.service;

import com.wm.wm.entity.Community;
import com.wm.wm.entity.User;
import com.wm.wm.repository.CommunityRepository;
import com.wm.wm.repository.UserRepository;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class AssistantService {

    private final UserRepository userRepository;
    private final CommunityRepository communityRepository;
    private final GroqService groqService;
    private final WaterMasterDataService waterMasterDataService;

    /*
     * ============================================================
     * CONVERSATION MEMORY
     * ============================================================
     */

    private final Map<String, List<Map<String, String>>> conversations =
            new ConcurrentHashMap<>();

    public AssistantService(
            UserRepository userRepository,
            CommunityRepository communityRepository,
            GroqService groqService,
            WaterMasterDataService waterMasterDataService
    ) {
        this.userRepository = userRepository;
        this.communityRepository = communityRepository;
        this.groqService = groqService;
        this.waterMasterDataService = waterMasterDataService;
    }

    /*
     * ============================================================
     * PUBLIC QUESTIONS
     * ============================================================
     */

    public String processPublicQuestion(
            String userMessage,
            String conversationId
    ) {

        if (userMessage == null || userMessage.isBlank()) {
            return "Please enter a message.";
        }

        String message = userMessage.trim();

        String actualConversationId =
                getConversationId(conversationId);

        List<Map<String, String>> history =
                conversations.computeIfAbsent(
                        actualConversationId,
                        key -> new ArrayList<>()
                );

        WaterMasterToolRequest toolRequest =
                groqService.understandWithTool(
                        message,
                        history
                );

        String response;

        /*
         * If Groq cannot identify a WaterMaster data request,
         * treat it as a general/public question.
         */
        if (toolRequest == null) {

            response =
                    groqService.generatePublicResponse(
                            message
                    );

        } else {

            /*
             * Public users cannot access private WaterMaster data.
             */
            response =
                    "Please log in to access your WaterMaster account information.";
        }

        addConversation(
                history,
                message,
                response
        );

        return response;
    }

    /*
     * ============================================================
     * AUTHENTICATED QUESTIONS
     * ============================================================
     */

    public String processQuestion(
            String userMessage,
            Long userId,
            String email,
            String role,
            String conversationId
    ) {

        if (userMessage == null || userMessage.isBlank()) {
            return "Please enter a message.";
        }

        if (userId == null) {
            return "Your account could not be verified. Please log in again.";
        }

        /*
         * --------------------------------------------------------
         * VERIFY USER
         * --------------------------------------------------------
         */

        User currentUser =
                userRepository.findById(userId).orElse(null);

        if (currentUser == null) {
            return "Your account could not be verified. Please log in again.";
        }

        String databaseRole =
                currentUser.getRole();

        System.out.println(
                "DEBUG - Database Role: ["
                        + databaseRole
                        + "]"
        );

        System.out.println(
                "DEBUG - Authenticated Role: ["
                        + role
                        + "]"
        );

        if (databaseRole == null
                || role == null
                || !databaseRole.equalsIgnoreCase(role)) {

            return "Your account permissions could not be verified. Please log in again.";
        }

        /*
         * --------------------------------------------------------
         * VERIFY EMAIL
         * --------------------------------------------------------
         */

        if (currentUser.getEmail() == null
                || email == null
                || !currentUser.getEmail().equalsIgnoreCase(email)) {

            return "Your account could not be verified. Please log in again.";
        }

        /*
         * --------------------------------------------------------
         * VERIFY COMMUNITY
         * --------------------------------------------------------
         */

        if (currentUser.getCommunity() == null
                || currentUser.getCommunity().getId() == null) {

            return "Your community information could not be verified.";
        }

        String message =
                userMessage.trim();

        /*
         * --------------------------------------------------------
         * CONVERSATION HISTORY
         * --------------------------------------------------------
         */

        String actualConversationId =
                getConversationId(conversationId);

        List<Map<String, String>> history =
                conversations.computeIfAbsent(
                        actualConversationId,
                        key -> new ArrayList<>()
                );

        /*
         * --------------------------------------------------------
         * COMMUNITY SECURITY
         * --------------------------------------------------------
         *
         * Only the current user question is used to detect an
         * explicitly requested community.
         *
         * Conversation history is NOT used to authorize another
         * community.
         */

        String requestedCommunity =
                findExplicitCommunityInQuestion(
                        message
                );

        String authorizedCommunity =
                currentUser
                        .getCommunity()
                        .getCommunityName();

        System.out.println(
                "DEBUG - Authorized Community: ["
                        + authorizedCommunity
                        + "]"
        );

        System.out.println(
                "DEBUG - Requested Community: ["
                        + requestedCommunity
                        + "]"
        );

        /*
         * If a community was explicitly named, make sure it is
         * the authenticated user's community.
         */

        if (requestedCommunity != null) {

            if (authorizedCommunity == null
                    || !normalizeCommunityName(
                    authorizedCommunity
            ).equals(
                    normalizeCommunityName(
                            requestedCommunity
                    )
            )) {

                String response =
                        "I can only provide information for your authorized community, "
                                + authorizedCommunity
                                + ".";

                addConversation(
                        history,
                        message,
                        response
                );

                return response;
            }
        }

        /*
         * --------------------------------------------------------
         * GROQ INTENT UNDERSTANDING
         * --------------------------------------------------------
         */

        WaterMasterToolRequest toolRequest =
                groqService.understandWithTool(
                        message,
                        history
                );

        System.out.println(
                "DEBUG - Tool Request: "
                        + toolRequest
        );

        /*
         * --------------------------------------------------------
         * GENERAL / NON-DATABASE QUESTION
         * --------------------------------------------------------
         */

        if (toolRequest == null) {

            String response =
                    groqService.generatePublicResponse(
                            message
                    );

            addConversation(
                    history,
                    message,
                    response
            );

            return response;
        }

        /*
         * --------------------------------------------------------
         * TOOL VALIDATION
         * --------------------------------------------------------
         */

        if (!"watermaster_data".equalsIgnoreCase(
                toolRequest.toolName()
        )) {

            String response =
                    "I can only help with information available through the WaterMaster portal.";

            addConversation(
                    history,
                    message,
                    response
            );

            return response;
        }

        /*
         * --------------------------------------------------------
         * DATABASE ACCESS
         * --------------------------------------------------------
         *
         * Groq never accesses MySQL directly.
         *
         * WaterMasterDataService:
         *
         * 1. validates the request
         * 2. determines the authenticated scope
         * 3. retrieves authorized database data
         */

        String authorizedData;

        try {

            authorizedData =
                    waterMasterDataService.getAuthorizedData(
                            toolRequest,
                            currentUser
                    );

        } catch (Exception e) {

            System.out.println(
                    "WaterMaster data retrieval error: "
                            + e.getMessage()
            );

            e.printStackTrace();

            String response =
                    "I couldn't retrieve the requested WaterMaster data right now.";

            addConversation(
                    history,
                    message,
                    response
            );

            return response;
        }

        /*
         * --------------------------------------------------------
         * EMPTY DATA
         * --------------------------------------------------------
         *
         * IMPORTANT:
         *
         * Empty data does NOT automatically mean that the user
         * lacks permission.
         *
         * It can simply mean that there are no matching records.
         *
         * Therefore, do not say:
         *
         * "Please log in"
         *
         * here.
         */

        if (authorizedData == null
                || authorizedData.isBlank()) {

            String response =
                    generateEmptyDataResponse(
                            message,
                            toolRequest
                    );

            addConversation(
                    history,
                    message,
                    response
            );

            return response;
        }

        /*
         * --------------------------------------------------------
         * NATURAL LANGUAGE RESPONSE
         * --------------------------------------------------------
         */

        String response;

        try {

            response =
                    groqService.generateDataResponse(
                            message,
                            authorizedData
                    );

        } catch (Exception e) {

            System.out.println(
                    "Groq response generation error: "
                            + e.getMessage()
            );

            e.printStackTrace();

            response =
                    "I couldn't generate the requested answer right now.";
        }

        /*
         * --------------------------------------------------------
         * SAVE CONVERSATION
         * --------------------------------------------------------
         */

        addConversation(
                history,
                message,
                response
        );

        return response;
    }

    /*
     * ============================================================
     * EMPTY DATA RESPONSE
     * ============================================================
     *
     * This is only used when the authorized database service
     * returns no data.
     *
     * We deliberately do NOT hardcode resident names or billing
     * values here.
     */

    private String generateEmptyDataResponse(
            String userMessage,
            WaterMasterToolRequest toolRequest
    ) {

        String domain =
                extractArgument(
                        toolRequest.argumentsJson(),
                        "domain"
                );

        String entity =
                extractArgument(
                        toolRequest.argumentsJson(),
                        "entity"
                );

        String requestedInformation =
                extractArgument(
                        toolRequest.argumentsJson(),
                        "requestedInformation"
                );

        /*
         * Let Groq formulate a natural response based on the fact
         * that the authorized query returned no matching records.
         */

        String context = """
                The authenticated user has permission to access this
                WaterMaster data.

                The authorized database query returned no matching records.

                Domain: %s
                Entity: %s
                Requested information: %s

                Answer the user's original question clearly.
                Do not say that the user needs to log in.
                Do not invent database records or values.
                Explain that no matching records were found when appropriate.
                """.formatted(
                domain == null ? "" : domain,
                entity == null ? "" : entity,
                requestedInformation == null
                        ? ""
                        : requestedInformation
        );

        try {

            return groqService.generateDataResponse(
                    userMessage,
                    context
            );

        } catch (Exception e) {

            return "No matching WaterMaster records were found for your request.";
        }
    }

    /*
     * ============================================================
     * SIMPLE JSON STRING EXTRACTION
     * ============================================================
     */

    private String extractArgument(
            String json,
            String key
    ) {

        if (json == null
                || json.isBlank()
                || key == null
                || key.isBlank()) {

            return null;
        }

        try {

            String pattern =
                    "\""
                            + java.util.regex.Pattern.quote(key)
                            + "\"\\s*:\\s*\"((?:\\\\.|[^\"\\\\])*)\"";

            java.util.regex.Pattern compiledPattern =
                    java.util.regex.Pattern.compile(
                            pattern
                    );

            java.util.regex.Matcher matcher =
                    compiledPattern.matcher(
                            json
                    );

            if (matcher.find()) {

                return matcher
                        .group(1)
                        .replace("\\\"", "\"")
                        .replace("\\\\", "\\");
            }

        } catch (Exception e) {

            System.out.println(
                    "Argument extraction error: "
                            + e.getMessage()
            );
        }

        return null;
    }

    /*
     * ============================================================
     * CONVERSATION ID
     * ============================================================
     */

    private String getConversationId(
            String conversationId
    ) {

        if (conversationId == null
                || conversationId.isBlank()) {

            return UUID.randomUUID().toString();
        }

        return conversationId.trim();
    }

    /*
     * ============================================================
     * ADD CONVERSATION
     * ============================================================
     */

    private void addConversation(
            List<Map<String, String>> history,
            String userMessage,
            String assistantResponse
    ) {

        addToHistory(
                history,
                "user",
                userMessage
        );

        addToHistory(
                history,
                "assistant",
                assistantResponse
        );

        /*
         * Keep only the most recent 20 messages.
         */

        if (history.size() > 20) {

            history.subList(
                    0,
                    history.size() - 20
            ).clear();
        }
    }

    private void addToHistory(
            List<Map<String, String>> history,
            String role,
            String content
    ) {

        if (content == null
                || content.isBlank()) {

            return;
        }

        history.add(
                Map.of(
                        "role",
                        role,
                        "content",
                        content
                )
        );
    }

    /*
     * ============================================================
     * COMMUNITY DETECTION
     * ============================================================
     */

    private String findExplicitCommunityInQuestion(
            String question
    ) {

        if (question == null || question.isBlank()) {
            return null;
        }

        String normalizedQuestion =
                normalizeCommunityName(
                        question
                );

        List<Community> communities =
                communityRepository.findAll();

        if (communities == null
                || communities.isEmpty()) {

            return null;
        }

        for (Community community : communities) {

            if (community == null
                    || community.getCommunityName() == null
                    || community.getCommunityName().isBlank()) {

                continue;
            }

            String communityName =
                    normalizeCommunityName(
                            community.getCommunityName()
                    );

            if (normalizedQuestion.contains(
                    communityName
            )) {

                return community.getCommunityName();
            }
        }

        return null;
    }

    private String normalizeCommunityName(
            String communityName
    ) {

        if (communityName == null) {
            return "";
        }

        return communityName
                .trim()
                .replaceAll(
                        "\\s+",
                        " "
                )
                .toLowerCase();
    }
}