package edu.icet.study_companion.dto;

import lombok.Data;

@Data
public class QuestionDTO {
    private Long id;
    private Long quiz_id;
    private String question;
    private String option_a;
    private String option_b;
    private String option_c;
    private String option_d;
    private String correct_option;
}