package edu.icet.study_companion.repository;

import edu.icet.study_companion.entity.Summary;

public interface SummaryRepository {

    Summary save(Summary summary);

    Summary findByDocumentId(Long documentId);

    void deleteByDocumentId(Long documentId);
}