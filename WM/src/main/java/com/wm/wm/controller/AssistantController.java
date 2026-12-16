
        package com.wm.wm.controller;

import com.wm.wm.service.AssistantService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/api/assistant")
@CrossOrigin(origins = "http://localhost:5173")
public class AssistantController {

    private final AssistantService assistantService;

    public AssistantController(
            AssistantService assistantService
    ) {
        this.assistantService = assistantService;
    }

    @PostMapping("/chat")
    public ResponseEntity<?> chat(
            @RequestBody Map<String, String> request,
            Authentication authentication
    ) {

        String message =
                request.get("message");

        String conversationId =
                request.get("conversationId");

        /*
         * --------------------------------------------------------
         * VALIDATE MESSAGE
         * --------------------------------------------------------
         */

        if (message == null
                || message.trim().isEmpty()) {

            return ResponseEntity.badRequest()
                    .body(
                            Map.of(
                                    "error",
                                    "Message cannot be empty"
                            )
                    );
        }

        /*
         * --------------------------------------------------------
         * CREATE / REUSE CONVERSATION ID
         * --------------------------------------------------------
         */

        String actualConversationId =
                conversationId == null
                        || conversationId.isBlank()
                        ? UUID.randomUUID().toString()
                        : conversationId.trim();

        /*
         * --------------------------------------------------------
         * PUBLIC USER
         * --------------------------------------------------------
         */

        if (authentication == null
                || !authentication.isAuthenticated()) {

            String response =
                    assistantService.processPublicQuestion(
                            message,
                            actualConversationId
                    );

            return ResponseEntity.ok(
                    Map.of(
                            "response",
                            response,
                            "conversationId",
                            actualConversationId
                    )
            );
        }

        /*
         * --------------------------------------------------------
         * AUTHENTICATED USER
         * --------------------------------------------------------
         */

        Long userId =
                (Long) authentication.getPrincipal();

        String email =
                authentication
                        .getDetails()
                        .toString();

        String role =
                authentication
                        .getAuthorities()
                        .iterator()
                        .next()
                        .getAuthority()
                        .replace(
                                "ROLE_",
                                ""
                        );

        String response =
                assistantService.processQuestion(
                        message,
                        userId,
                        email,
                        role,
                        actualConversationId
                );

        return ResponseEntity.ok(
                Map.of(
                        "response",
                        response,
                        "conversationId",
                        actualConversationId
                )
        );
    }
}

