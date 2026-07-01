package com.fitness.activityservice.DTO.response;

import com.fitness.activityservice.model.enums.ActivityTpye;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.Map;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class ActivityResponse {
    private String id;
    private String userId;
    private ActivityTpye type;// e.g., "running", "cycling"
    private Double distance; // in kilometers
    private Integer duration;
    private Double caloriesBurned;
    private LocalDateTime startTime;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private Map<String, Object> additionalInfo;
}
