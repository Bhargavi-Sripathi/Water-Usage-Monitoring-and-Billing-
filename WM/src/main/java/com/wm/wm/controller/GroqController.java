
        package com.wm.wm.controller;

import com.wm.wm.service.AssistantService;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/api/assistant")
@CrossOrigin(origins = "http://localhost:5173")
public class GroqController {

    private final AssistantService assistantService;

    public GroqController(
            AssistantService assistantService
    ) {
        this.assistantService = assistantService;
    }

    // =====================================================
    // AI ASSISTANT CHAT
    // =====================================================

    @PostMapping("/groq-chat")
    public Map<String, String> chat(
            @RequestBody Map<String, String> request,
            Authentication authentication
    ) {

        // -------------------------------------------------
        // 1. Get user message
        // -------------------------------------------------

        String userMessage =
                request.get("message");

        if (userMessage == null
                || userMessage.isBlank()) {

            return Map.of(
                    "response",
                    "Please enter a message."
            );
        }

        // -------------------------------------------------
        // 2. Get / create conversation ID
        // -------------------------------------------------

        String conversationId =
                request.get("conversationId");

        if (conversationId == null
                || conversationId.isBlank()) {

            conversationId =
                    UUID.randomUUID().toString();
        }

        // -------------------------------------------------
        // 3. PUBLIC USER
        // -------------------------------------------------

        if (authentication == null
                || !authentication.isAuthenticated()
                || authentication instanceof AnonymousAuthenticationToken) {

            String response =
                    assistantService.processPublicQuestion(
                            userMessage,
                            conversationId
                    );

            return Map.of(
                    "response",
                    response,
                    "conversationId",
                    conversationId
            );
        }

        // -------------------------------------------------
        // 4. GET AUTHENTICATED USER ID
        // -------------------------------------------------

        Long userId;

        try {

            userId =
                    (Long) authentication.getPrincipal();

        } catch (Exception e) {

            return Map.of(
                    "response",
                    "Your account could not be verified. Please log in again.",
                    "conversationId",
                    conversationId
            );
        }

        // -------------------------------------------------
        // 5. GET EMAIL FROM AUTHENTICATION
        // -------------------------------------------------

        String email =
                (String) authentication.getDetails();

        // -------------------------------------------------
        // 6. GET ROLE FROM AUTHENTICATION
        // -------------------------------------------------

        String role =
                authentication.getAuthorities()
                        .stream()
                        .findFirst()
                        .map(authority ->
                                authority.getAuthority()
                                        .replace(
                                                "ROLE_",
                                                ""
                                        )
                        )
                        .orElse(null);

        // -------------------------------------------------
        // 7. PROCESS QUESTION
        // -------------------------------------------------

        /*
         * AssistantService is responsible for:
         *
         * - validating the user
         * - checking the database role
         * - checking the email
         * - checking community
         * - understanding the question
         * - checking authorization
         * - retrieving authorized database data
         * - generating the final response
         * - maintaining conversation history
         */

        String response =
                assistantService.processQuestion(
                        userMessage,
                        userId,
                        email,
                        role,
                        conversationId
                );

        // -------------------------------------------------
        // 8. RETURN FINAL RESPONSE
        // -------------------------------------------------

        return Map.of(
                "response",
                response,
                "conversationId",
                conversationId
        );
    }
}

