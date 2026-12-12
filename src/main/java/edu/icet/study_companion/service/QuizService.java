package edu.icet.study_companion.service;

import edu.icet.study_companion.dto.*;

import java.util.List;

public interface QuizService {
    Long createQuiz(CreateQuizRequest request);

    QuizDetailsDTO getQuiz(Long id);

    QuizResultDTO submit(Long id, SubmitQuizRequest request);

    List<QuizHistoryDTO> getHistory(Long userId);
}
