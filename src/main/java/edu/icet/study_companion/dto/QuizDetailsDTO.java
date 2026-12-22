package edu.icet.study_companion.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class QuizDetailsDTO {
    private Long id;
    private Long document_id;
    private String title;
    private Integer total_question;
    private List<QuizQuestionDTO> questions;
}