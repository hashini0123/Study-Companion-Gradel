package edu.icet.study_companion.repository;

import edu.icet.study_companion.dto.QuizHistoryDTO;
import edu.icet.study_companion.entity.Quiz;
import edu.icet.study_companion.entity.QuizAttempt;

import java.util.List;

public interface QuizRepository {

    Quiz save(Quiz quiz);

    Quiz findById(Long id);

    Long findOwnerId(Long quizId);

    QuizAttempt saveAttempt(QuizAttempt attempt);

    List<QuizHistoryDTO> findHistoryByUserId(Long userId);

}