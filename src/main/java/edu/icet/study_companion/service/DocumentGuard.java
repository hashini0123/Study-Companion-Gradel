package edu.icet.study_companion.service;

import edu.icet.study_companion.entity.Document;
import edu.icet.study_companion.repository.DocumentRepository;
import edu.icet.study_companion.security.CurrentUser;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ResponseStatusException;

@Component
@RequiredArgsConstructor
public class DocumentGuard {

    private final DocumentRepository documentRepository;
    private final CurrentUser currentUser;

    public Document getOwnedDocument(Long documentId) {
        Document doc = documentRepository.findById(documentId);
        if (doc == null || doc.getUser_id() == null
                || !currentUser.getId().equals(doc.getUser_id().longValue())) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Document not found");
        }
        return doc;
    }
}