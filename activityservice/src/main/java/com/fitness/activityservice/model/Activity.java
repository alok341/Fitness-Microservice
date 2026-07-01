package com.fitness.activityservice.model;

import com.fitness.activityservice.model.enums.ActivityTpye;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.Id;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.mapping.Field;

import java.time.LocalDateTime;
import java.util.Map;

@Document(collection = "activities")
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class Activity {
    @Id
    private String id;
    private String userId;
    private ActivityTpye type;// e.g., "running", "cycling"
    private Double distance; // in kilometers
    private Integer duration;
    private Double caloriesBurned;
    private LocalDateTime startTime;
    @CreatedDate
    private LocalDateTime createdAt;
    @LastModifiedDate
    private LocalDateTime updatedAt;
    @Field("additional_info")
    private Map<String, Object> additionalInfo; // For any extra data like pace, heart rate, etc.O
}
