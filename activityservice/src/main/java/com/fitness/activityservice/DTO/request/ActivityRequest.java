package com.fitness.activityservice.DTO.request;

import com.fitness.activityservice.model.enums.ActivityTpye;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.Map;

@Data
public class ActivityRequest {
    private String userId;
    private ActivityTpye type;// e.g., "running", "cycling"
    private Double distance; // in kilometers
    private Integer duration;
    private Double caloriesBurned;
    private LocalDateTime startTime;
    private Map<String, Object> additionalInfo; // For any extra data like pace, heart rate, etc.O
}
