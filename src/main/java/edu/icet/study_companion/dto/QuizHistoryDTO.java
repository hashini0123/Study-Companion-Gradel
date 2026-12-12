package edu.icet.study_companion.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class QuizHistoryDTO {
    private Long quiz_id;
    private Integer marks;
    private Integer total;
    private LocalDateTime submitted_at;
}