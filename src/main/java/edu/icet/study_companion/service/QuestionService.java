package edu.icet.study_companion.service;

import edu.icet.study_companion.dto.QuestionDTO;

import java.util.List;

public interface QuestionService {
    List<QuestionDTO> generate(Long documentId, Integer count);

    List<QuestionDTO> getByDocumentId(Long documentId);
}
