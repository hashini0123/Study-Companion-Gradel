package edu.icet.study_companion.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

@Data
public class GenerateSummaryRequest {
    @JsonProperty("document_id")
    private Long documentId;
}