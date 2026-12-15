package edu.icet.study_companion.repository;

import edu.icet.study_companion.dto.QuizHistoryDTO;
import edu.icet.study_companion.entity.Quiz;
import edu.icet.study_companion.entity.QuizAttempt;
import edu.icet.study_companion.security.CurrentUser;

import java.util.List;

public interface QuizRepository {
    CurrentUser save(Quiz quiz, List<Long> ids);

    List<QuizHistoryDTO> findHistoryByUserId(Long userId);

    Quiz findById(Long id);

    void saveAttempt(QuizAttempt quizAttempt);
}
