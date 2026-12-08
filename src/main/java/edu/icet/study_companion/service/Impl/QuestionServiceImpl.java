package edu.icet.study_companion.service.Impl;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import edu.icet.study_companion.dto.QuestionDTO;
import edu.icet.study_companion.entity.Document;
import edu.icet.study_companion.entity.Question;
import edu.icet.study_companion.repository.QuestionRepository;
import edu.icet.study_companion.service.DocumentGuard;
import edu.icet.study_companion.service.DocumentTextExtractor;
import edu.icet.study_companion.service.OllamaService;
import edu.icet.study_companion.service.QuestionService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class QuestionServiceImpl implements QuestionService {

    private final DocumentGuard documentGuard;
    private final DocumentTextExtractor textExtractor;
    private final OllamaService ollamaService;
    private final QuestionRepository questionRepository;
    private final ObjectMapper objectMapper;

    @Override
    public List<QuestionDTO> generate(Long documentId, Integer count) {
        int n = (count == null) ? 5 : Math.max(1, Math.min(count, 20));

        Document document = documentGuard.getOwnedDocument(documentId);
        String text = textExtractor.extract(document);

        String prompt = "Create exactly " + n + " question and answer pairs from the study material below. "
                + "Keep each answer short (a word or a short phrase). "
                + "Respond ONLY with a valid JSON array, no extra text, in this format: "
                + "[{\"question\":\"...\",\"answer\":\"...\"}]\n\n" + text;

        List<Map<String, Object>> items = parse(ollamaService.generateResponse(prompt));

        List<QuestionDTO> result = new ArrayList<>();
        for (Map<String, Object> item : items) {
            Object q = item.get("question");
            Object a = item.get("answer");
            if (q == null || a == null) {
                continue;
            }
            Question saved = questionRepository.save(
                    new Question(null, documentId, String.valueOf(q), String.valueOf(a), LocalDateTime.now()));
            result.add(toDTO(saved));
        }

        if (result.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.BAD_GATEWAY, "AI returned no usable questions, try again");
        }
        return result;
    }

    @Override
    public List<QuestionDTO> getByDocumentId(Long documentId) {
        documentGuard.getOwnedDocument(documentId);
        return questionRepository.findByDocumentId(documentId).stream().map(this::toDTO).toList();
    }

    // AI response එකෙන් JSON array එක විතරක් කපාගන්නවා
    private List<Map<String, Object>> parse(String raw) {
        int start = raw.indexOf('[');
        int end = raw.lastIndexOf(']');
        if (start < 0 || end <= start) {
            throw new ResponseStatusException(HttpStatus.BAD_GATEWAY, "AI returned invalid format, try again");
        }
        try {
            return objectMapper.readValue(raw.substring(start, end + 1),
                    new TypeReference<List<Map<String, Object>>>() {});
        } catch (JsonProcessingException e) {
            throw new ResponseStatusException(HttpStatus.BAD_GATEWAY, "AI returned invalid format, try again");
        }
    }

    private QuestionDTO toDTO(Question question) {
        QuestionDTO dto = new QuestionDTO();
        dto.setId(question.getId());
        dto.setQuestion(question.getQuestion());
        dto.setCorrect_option(question.getCorrect_option());
        return dto;
    }
}