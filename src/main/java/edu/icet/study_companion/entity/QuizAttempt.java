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
public class QuizAttempt {
    private Long id;
    private Long quiz_id;
    private Long user_id;
    private Integer marks;
    private LocalDateTime submitted_at;
}