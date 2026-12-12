package edu.icet.study_companion.dto;

import lombok.Data;

import java.util.List;

@Data
public class SubmitQuizRequest {
    private List<String> answer;
}