package edu.icet.study_companion.entity;

import lombok.*;
import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class Summary {
    private Long id;
    private Long document_id;
    private String summary_text;
    private String language;
    private String generated_by;
    private LocalDateTime generated_at;
    private LocalDateTime created_at;

}