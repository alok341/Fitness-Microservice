package com.fitness.activityservice.service;

import com.fitness.activityservice.DTO.request.ActivityRequest;
import com.fitness.activityservice.DTO.response.ActivityResponse;
import com.fitness.activityservice.model.Activity;
import com.fitness.activityservice.repository.ActivityRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class ActivityService {

    private final ActivityRepository activityRepository;
    private final UserValidationService userValidationService;
    private final KafkaTemplate<String, Activity> kafkaTemplate;

    @Value("${kafka.topic.name}")
    private String topicName;

    public ActivityResponse trackActivity(ActivityRequest request) {

        boolean isValidUser = userValidationService.validateUser(request.getUserId());

        if (!isValidUser) {
            throw new IllegalArgumentException(
                    "Invalid user ID: " + request.getUserId()
            );
        }

        Activity activity = new Activity();
        activity.setUserId(request.getUserId());
        activity.setType(request.getType());
        activity.setDuration(request.getDuration());
        activity.setCaloriesBurned(request.getCaloriesBurned());
        activity.setDistance(request.getDistance());
        activity.setStartTime(request.getStartTime());
        activity.setAdditionalInfo(request.getAdditionalInfo());

        Activity savedActivity = activityRepository.save(activity);

        try {
            kafkaTemplate.send(
                    topicName,
                    savedActivity.getUserId(),
                    savedActivity
            );
        } catch (Exception e) {
            System.err.println(
                    "Failed to send activity to Kafka: " + e.getMessage()
            );
        }

        return mapToActivityResponse(savedActivity);
    }

    private ActivityResponse mapToActivityResponse(Activity activity) {

        ActivityResponse response = new ActivityResponse();

        response.setId(activity.getId());
        response.setUserId(activity.getUserId());
        response.setType(activity.getType());
        response.setDuration(activity.getDuration());
        response.setCaloriesBurned(activity.getCaloriesBurned());
        response.setDistance(activity.getDistance());
        response.setStartTime(activity.getStartTime());
        response.setCreatedAt(activity.getCreatedAt());
        response.setUpdatedAt(activity.getUpdatedAt());
        response.setAdditionalInfo(activity.getAdditionalInfo());

        return response;
    }
}