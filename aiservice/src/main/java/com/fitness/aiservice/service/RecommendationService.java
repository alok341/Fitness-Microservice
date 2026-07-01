package com.fitness.aiservice.service;

import com.fitness.aiservice.model.Recommendation;
import com.fitness.aiservice.repository.AiRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class RecommendationService {
    private final AiRepository recommendationRepository;


    public List<Recommendation> getRecommendationsForUser(String userId) {
        return recommendationRepository.findByUserId(userId);
    }

    public Recommendation getRecommendationForActivity(String activityId) {
        return recommendationRepository.findByActivityId(activityId).orElseThrow(()-> new RuntimeException("Recommendation not found for activity: " + activityId));
    }
}
