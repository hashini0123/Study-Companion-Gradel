package edu.icet.study_companion.service.Impl;

import edu.icet.study_companion.dto.SummaryDTO;
import edu.icet.study_companion.entity.Document;
import edu.icet.study_companion.entity.Summary;
import edu.icet.study_companion.repository.SummaryRepository;
import edu.icet.study_companion.service.DocumentGuard;
import edu.icet.study_companion.service.DocumentTextExtractor;
import edu.icet.study_companion.service.OllamaService;
import edu.icet.study_companion.service.SummaryService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class SummaryServiceImpl implements SummaryService {

    private final DocumentGuard documentGuard;
    private final DocumentTextExtractor textExtractor;
    private final OllamaService ollamaService;
    private final SummaryRepository summaryRepository;

    @Override
    public SummaryDTO generate(Long documentId) {

        Document document = documentGuard.getOwnedDocument(documentId);
        String text = textExtractor.extract(document);

        String prompt = "Summarize the following study material in clear, concise bullet points "
                + "(maximum 200 words). Return only the summary.\n\n" + text;
        String result = ollamaService.generateResponse(prompt);

        summaryRepository.deleteByDocumentId(documentId);

        Summary summary = new Summary();
        summary.setDocument_id(documentId);
        summary.setSummary_text(result.trim());
        summary.setLanguage("English");
        summary.setGenerated_by("ollama");
        summary.setGenerated_at(LocalDateTime.now());
        summary.setCreated_at(LocalDateTime.now());
        return toDTO(summaryRepository.save(summary));

    }

    @Override
    public SummaryDTO getByDocumentId(Long documentId) {
        documentGuard.getOwnedDocument(documentId);
        Summary summary = summaryRepository.findByDocumentId(documentId);
        if (summary == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Summary not found");
        }
        return toDTO(summary);
    }

    private SummaryDTO toDTO(Summary summary) {
        SummaryDTO dto = new SummaryDTO();
        dto.setId(summary.getId());
        dto.setSummary_text(summary.getSummary_text());
        return dto;
    }
}