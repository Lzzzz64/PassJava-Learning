package org.example.passjava.study.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.*;
import lombok.Data;

import java.util.List;

@Data
public class AiPracticeResponse {
    private String knowledge;

    private String difficulty;

    private Integer total;

    private List<GeneratedQuestion> questions;

    private List<KnowledgeSource> sources;

    @Data
    public static class GeneratedQuestion {

        private String title;

        @JsonProperty("reference_answer")
        private String referenceAnswer;

        private String explanation;

        @JsonProperty("knowledge_points")
        private List<String> knowledgePoints;

        @JsonProperty("source_ids")
        private List<Integer> sourceIds;
    }


    @Data
    public static class KnowledgeSource {

        @JsonProperty("source_id")
        private Integer sourceId;

        private String source;

        private String category;

        @JsonProperty("chunk_index")
        private Integer chunkIndex;

        private Double score;
    }
}
