package edu.icet.study_companion.service.Impl;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import edu.icet.study_companion.dto.QuestionDTO;
import edu.icet.study_companion.entity.Document;
import edu.icet.study_companion.entity.Question;
import edu.icet.study_companion.entity.Quiz;
import edu.icet.study_companion.repository.QuestionRepository;
import edu.icet.study_companion.repository.QuizRepository;
import edu.icet.study_companion.service.DocumentGuard;
import edu.icet.study_companion.service.DocumentTextExtractor;
import edu.icet.study_companion.service.OllamaService;
import edu.icet.study_companion.service.QuestionService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class QuestionServiceImpl implements QuestionService {

    private final DocumentGuard documentGuard;
    private final DocumentTextExtractor textExtractor;
    private final OllamaService ollamaService;
    private final QuestionRepository questionRepository;
    private final QuizRepository quizRepository;
    private final ObjectMapper objectMapper;

    @Override
    @Transactional
    public List<QuestionDTO> generate(Long documentId, Integer count) {
        int n = (count == null) ? 5 : Math.max(1, Math.min(count, 20));

        Document document = documentGuard.getOwnedDocument(documentId);
        String text = textExtractor.extract(document);

        String prompt = "Create exactly " + n + " multiple choice questions from the study material below. "
                + "Each question has 4 options (A, B, C, D) and exactly one correct answer. "
                + "Respond ONLY with a valid JSON array, no extra text, in this format: "
                + "[{\"question\":\"...\",\"options\":{\"A\":\"...\",\"B\":\"...\",\"C\":\"...\",\"D\":\"...\"},\"answer\":\"A\"}]"
                + "\n\n" + text;

        JsonNode items = parse(ollamaService.generateResponse(prompt));

        // valid questions විතරක් තෝරගන්නවා
        List<Question> valid = new ArrayList<>();
        for (JsonNode item : items) {
            String q = item.path("question").asText(null);
            JsonNode o = item.path("options");
            String a = o.path("A").asText(null);
            String b = o.path("B").asText(null);
            String c = o.path("C").asText(null);
            String d = o.path("D").asText(null);
            String correct = item.path("answer").asText("").trim().toUpperCase();
            if (correct.length() > 1) {
                correct = correct.substring(0, 1);
            }
            if (q == null || a == null || b == null || c == null || d == null || !correct.matches("[ABCD]")) {
                continue;
            }
            valid.add(new Question(null, null, q, a, b, c, d, correct));
        }

        if (valid.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.BAD_GATEWAY, "AI returned no usable questions, try again");
        }

        // questions තියෙන්නේ quiz එකකට, ඒ නිසා මුලින් quiz row එක හදනවා
        String title = "Quiz - " + document.getFile_name();
        if (title.length() > 100) {
            title = title.substring(0, 100);
        }
        Quiz quiz = quizRepository.save(
                new Quiz(null, documentId, title, valid.size(), "MEDIUM", "ollama", LocalDateTime.now()));

        List<QuestionDTO> result = new ArrayList<>();
        for (Question q : valid) {
            q.setQuiz_id(quiz.getId());
            result.add(toDTO(questionRepository.save(q)));
        }
        return result;
    }

    @Override
    public List<QuestionDTO> getByDocumentId(Long documentId) {
        documentGuard.getOwnedDocument(documentId);
        return questionRepository.findByDocumentId(documentId).stream().map(this::toDTO).toList();
    }

    private JsonNode parse(String raw) {
        int start = raw.indexOf('[');
        int end = raw.lastIndexOf(']');
        if (start < 0 || end <= start) {
            throw new ResponseStatusException(HttpStatus.BAD_GATEWAY, "AI returned invalid format, try again");
        }
        try {
            JsonNode node = objectMapper.readTree(raw.substring(start, end + 1));
            if (!node.isArray()) {
                throw new ResponseStatusException(HttpStatus.BAD_GATEWAY, "AI returned invalid format, try again");
            }
            return node;
        } catch (JsonProcessingException e) {
            throw new ResponseStatusException(HttpStatus.BAD_GATEWAY, "AI returned invalid format, try again");
        }
    }

    private QuestionDTO toDTO(Question q) {
        QuestionDTO dto = new QuestionDTO();
        dto.setId(q.getId());
        dto.setQuestion(q.getQuestion_text());
        dto.setOption_a(q.getOption_a());
        dto.setOption_b(q.getOption_b());
        dto.setOption_c(q.getOption_c());
        dto.setOption_d(q.getOption_d());
        dto.setAnswer(q.getCorrect_option());
        return dto;
    }
}