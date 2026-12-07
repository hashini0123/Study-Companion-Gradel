package edu.icet.study_companion.dto;

import lombok.Data;

@Data
public class GenerateQuestionsRequest {
    private Long document_id;
    private Integer count;
}