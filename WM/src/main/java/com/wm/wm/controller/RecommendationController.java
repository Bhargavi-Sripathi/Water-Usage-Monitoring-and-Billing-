package com.wm.wm.controller;

import com.wm.wm.entity.Recommendation;
import com.wm.wm.service.RecommendationService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/recommendations")
@CrossOrigin
public class RecommendationController {

    private final RecommendationService recommendationService;

    public RecommendationController(
            RecommendationService recommendationService
    ) {

        this.recommendationService =
                recommendationService;
    }

    // =========================================================
    // GET MY LATEST 3 RECOMMENDATIONS
    // =========================================================

    @GetMapping
    public ResponseEntity<?> getMyRecommendations() {

        try {

            List<Recommendation> recommendations =
                    recommendationService
                            .getMyRecommendations();

            List<Map<String, Object>> response =
                    recommendations.stream()
                            .map(this::toResponse)
                            .toList();

            return ResponseEntity.ok(
                    response
            );

        } catch (RuntimeException e) {

            return ResponseEntity
                    .status(403)
                    .body(
                            Map.of(
                                    "message",
                                    e.getMessage()
                            )
                    );
        }
    }

    // =========================================================
    // RESPONSE MAPPING
    // =========================================================

    private Map<String, Object> toResponse(
            Recommendation recommendation
    ) {

        Map<String, Object> response =
                new LinkedHashMap<>();

        response.put(
                "id",
                recommendation.getId()
        );

        response.put(
                "sourceType",
                recommendation.getSourceType()
        );

        response.put(
                "title",
                recommendation.getTitle()
        );

        response.put(
                "description",
                recommendation.getDescription()
        );

        response.put(
                "createdAt",
                recommendation.getCreatedAt()
        );

        return response;
    }
}