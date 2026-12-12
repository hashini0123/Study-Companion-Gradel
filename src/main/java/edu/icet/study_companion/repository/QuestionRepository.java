package edu.icet.study_companion.repository;

import edu.icet.study_companion.entity.Question;

import java.util.Arrays;

public interface QuestionRepository {
    Question save(Question question);

    Arrays findByDocumentId(Long documentId);

    Arrays findByQuizId(Long id);
}
