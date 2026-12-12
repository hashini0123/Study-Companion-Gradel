package edu.icet.study_companion.dto;

import lombok.Data;

@Data
public class CreateQuizRequest {
    private Long document_id;
    private Integer count;
}