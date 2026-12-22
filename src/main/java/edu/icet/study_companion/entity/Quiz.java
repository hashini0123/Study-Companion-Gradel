package edu.icet.study_companion.entity;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class Quiz {
    private Long id;
    private Long document_id;
    private String title;
    private Integer total_question;
    private String difficulty;
    private String generated_by;
    private LocalDateTime created_at;
}