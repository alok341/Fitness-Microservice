package com.fitness.aiservice.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fitness.aiservice.model.Activity;
import com.fitness.aiservice.model.Recommendation;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.w3c.dom.stylesheets.LinkStyle;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class ActivityAiService {

    private final GeminiService geminiService;

    public Recommendation generateActivityRecommendations(Activity activity) {
        String prompt = createPrompt(activity);
        String aiResponse = geminiService.getRecommendation(prompt);
        log.info("RESPONSE FRPM AI: {}", aiResponse);
        return processAiResponse(aiResponse, activity);
    }

    private Recommendation processAiResponse(String aiResponse, Activity activity) {
        try{
            ObjectMapper objectMapper = new ObjectMapper();
            JsonNode rootNode = objectMapper.readTree(aiResponse);
            JsonNode textNode = rootNode.path("candidates")
                    .get(0)
                    .path("content")
                    .path("parts")
                    .get(0)
                    .path("text");

            String jsonContent = textNode.asText()
                    .replaceAll("```json\\n","")
                    .replaceAll("\\n```","")
                    .trim();

       //     log.info("Extracted JSON content: {}", jsonContent);
            JsonNode jsonNode = objectMapper.readTree(jsonContent);
            JsonNode analysisNode = jsonNode.path("analysis");
            StringBuilder fullAnalysis = new StringBuilder();
            addAnalysisSection(fullAnalysis,analysisNode, "overall","Overall:");
            addAnalysisSection(fullAnalysis,analysisNode, "pace","Pace:");
            addAnalysisSection(fullAnalysis,analysisNode, "heartRate","Heart Rate:");
            addAnalysisSection(fullAnalysis,analysisNode, "caloriesBurned","Calories Burned:");
            List<String> improvements = extractImprovements(analysisNode.path("improvements"));
            List<String> suggestions = extractSuggestions(jsonNode.path("suggestions"));
            List<String> safety = extractSafety(jsonNode.path("safety"));
            return Recommendation.builder()
                    .activityId(activity.getId())
                    .userId(activity.getUserId())
                    .activityType(activity.getType())
                    .recommendation(fullAnalysis.toString().trim())
                    .improvements(improvements)
                    .suggestions(suggestions)
                    .safety(safety)
                    .createdAt(LocalDateTime.now())
                    .build();
        } catch (Exception e) {
                e.printStackTrace();
                return createDefaultRecommendation(activity);
        }
    }

    private Recommendation createDefaultRecommendation(Activity activity) {
        return Recommendation.builder()
                .activityId(activity.getId())
                .userId(activity.getUserId())
                .activityType(activity.getType())
                .recommendation("Unable to generate specific recommendations at this time. Please ensure your activity data is complete and try again.")
                .improvements(List.of("No specific improvements identified. Keep up the good work!"))
                .suggestions(List.of("No specific workout suggestions at this time. Focus on maintaining consistency and gradually increasing intensity."))
                .safety(List.of("No specific safety concerns identified. Continue to listen to your body and stay hydrated."))
                .createdAt(LocalDateTime.now())
                .build();
    }

    private List<String> extractSafety(JsonNode safety) {
        List<String> safetyList = new ArrayList<>();
        if(safety.isArray()){
            for(JsonNode safetyPoint : safety){
                safetyList.add(safetyPoint.asText());
            }
        }
        return safetyList.isEmpty() ? List.of("No specific safety concerns identified. Continue to listen to your body and stay hydrated.") : safetyList;
    }

    private List<String> extractSuggestions(JsonNode suggestions) {
        List<String> suggestionList = new ArrayList<>();
        if(suggestions.isArray()){
            for(JsonNode suggestion : suggestions){
                String workout = suggestion.path("workout").asText();
                String description = suggestion.path("description").asText();
                suggestionList.add(workout + ": " + description);
            }
        }
        return suggestionList.isEmpty() ? List.of("No specific workout suggestions at this time. Focus on maintaining consistency and gradually increasing intensity.") : suggestionList;
    }

    private List<String> extractImprovements(JsonNode improvements) {
        List<String> improvementList = new ArrayList<>();
        if(improvements.isArray()){
            for(JsonNode improvement : improvements){
                String area = improvement.path("area").asText();
                String recommendation = improvement.path("recommendation").asText();
                improvementList.add(area + ": " + recommendation);
            }
        }
        return improvementList.isEmpty() ? List.of("No specific improvements identified. Keep up the good work!") : improvementList;
    }

    private void addAnalysisSection(StringBuilder fullAnalysis, JsonNode analysisNode, String overall, String s) {
        if(!analysisNode.path(overall).isMissingNode()){
            fullAnalysis.append(s).append(analysisNode.path(overall).asText()).append("\n\n");
        }
    }


    private String createPrompt(Activity activity) {
        return String.format("""
        Analyze this fitness activity and provide detailed recommendations in the following EXACT JSON format:
        {
          "analysis": {
            "overall": "Overall analysis here",
            "pace": "Pace analysis here",
            "heartRate": "Heart rate analysis here",
            "caloriesBurned": "Calories analysis here"
          },
          "improvements": [
            {
              "area": "Area name",
              "recommendation": "Detailed recommendation"
            }
          ],
          "suggestions": [
            {
              "workout": "Workout name",
              "description": "Detailed workout description"
            }
          ],
          "safety": [
            "Safety point 1",
            "Safety point 2"
          ]
        }

        Analyze this activity:
        Activity Type: %s
        Duration: %d minutes
        Calories Burned: %.2f
        Additional Metrics: %s
        
        Provide detailed analysis focusing on performance, improvements, next workout suggestions, and safety guidelines.
        Ensure the response follows the EXACT JSON format shown above.
        """,
                activity.getType(),
                activity.getDuration(),
                activity.getCaloriesBurned(),
                activity.getAdditionalInfo()
        );
    }}
