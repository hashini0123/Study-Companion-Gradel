package edu.icet.study_companion.repository;

import edu.icet.study_companion.entity.Question;

import java.util.List;

public interface QuestionRepository {

    Question save(Question question);

    List<Question> findByQuizId(Long quizId);

    List<Question> findByDocumentId(Long documentId);

}