package edu.icet.study_companion.service;

import edu.icet.study_companion.dto.SummaryDTO;

public interface SummaryService {
    SummaryDTO getByDocumentId(Long documentId);

    SummaryDTO generate(Long documentId);
}
