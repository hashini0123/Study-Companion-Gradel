package edu.icet.study_companion.service.Impl;

import edu.icet.study_companion.dto.*;
import edu.icet.study_companion.entity.Question;
import edu.icet.study_companion.entity.Quiz;
import edu.icet.study_companion.entity.QuizAttempt;
import edu.icet.study_companion.repository.QuestionRepository;
import edu.icet.study_companion.repository.QuizRepository;
import edu.icet.study_companion.security.CurrentUser;
import edu.icet.study_companion.service.DocumentGuard;
import edu.icet.study_companion.service.QuizService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

@Service
@RequiredArgsConstructor
public class QuizServiceImpl implements QuizService {

    private final QuizRepository quizRepository;
    private final QuestionRepository questionRepository;
    private final DocumentGuard documentGuard;
    private final CurrentUser currentUser;

    @Override
    @Transactional
    public Long createQuiz(CreateQuizRequest request) {
        // document නැත්නම් 404
        documentGuard.getOwnedDocument(request.getDocument_id());

        List<Question> all = new ArrayList<>(questionRepository.findByDocumentId(request.getDocument_id()));
        if (all.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "No questions for this document. Generate questions first.");
        }

        // ඉල්ලපු ගණන විතරක් random ව ගන්නවා
        int count = (request.getCount() == null || request.getCount() < 1)
                ? all.size() : Math.min(request.getCount(), all.size());
        Collections.shuffle(all);
        List<Long> ids = all.subList(0, count).stream().map(Question::getId).toList();

        Quiz quiz = new Quiz(null, currentUser.getId(), request.getDocument_id(), count, LocalDateTime.now());
        return quizRepository.save(quiz, ids).getId();
    }

    @Override
    public QuizDetailsDTO getQuiz(Long id) {
        Quiz quiz = getOwnedQuiz(id);
        List<QuizQuestionDTO> questions = questionRepository.findByQuizId(id).stream()
                .map(q -> new QuizQuestionDTO(q.getId(), q.getQuestion()))
                .toList();
        return new QuizDetailsDTO(quiz.getId(), quiz.getDocument_id(), questions);
    }

    @Override
    public QuizResultDTO submit(Long id, SubmitQuizRequest request) {
        getOwnedQuiz(id);
        List<Question> questions = questionRepository.findByQuizId(id);
        List<String> answers = request.getAnswer() == null ? List.of() : request.getAnswer();

        int marks = 0;
        for (int i = 0; i < questions.size(); i++) {
            if (i < answers.size() && answers.get(i) != null
                    && normalize(answers.get(i)).equals(normalize(questions.get(i).getAnswer()))) {
                marks++;
            }
        }

        quizRepository.saveAttempt(new QuizAttempt(null, id, currentUser.getId(), marks, LocalDateTime.now()));
        return new QuizResultDTO(marks, questions.size());
    }

    @Override
    public List<QuizHistoryDTO> getHistory(Long userId) {
        if (!currentUser.getId().equals(userId)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "You can only view your own quiz history");
        }
        return quizRepository.findHistoryByUserId(userId);
    }

    private Quiz getOwnedQuiz(Long id) {
        Quiz quiz = quizRepository.findById(id);
        if (quiz == null || !quiz.getUser_id().equals(currentUser.getId())) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Quiz not found");
        }
        return quiz;
    }

    // ලොකු/පොඩි අකුරු සහ punctuation නොසලකා compare කරනවා
    private String normalize(String s) {
        return s.toLowerCase().replaceAll("[^a-z0-9 ]", "").trim();
    }
}