package edu.icet.study_companion.service.Impl;

import edu.icet.study_companion.dto.*;
import edu.icet.study_companion.entity.Document;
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
        Document document = documentGuard.getOwnedDocument(request.getDocument_id());   // නැත්නම් 404

        List<Question> all = new ArrayList<>(questionRepository.findByDocumentId(request.getDocument_id()));
        if (all.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "No questions for this document. Generate questions first.");
        }

        int count = (request.getCount() == null || request.getCount() < 1)
                ? all.size() : Math.min(request.getCount(), all.size());
        Collections.shuffle(all);

        String title = "Quiz - " + document.getFile_name();
        if (title.length() > 100) {
            title = title.substring(0, 100);
        }
        Quiz quiz = quizRepository.save(
                new Quiz(null, request.getDocument_id(), title, count, "MEDIUM", "system", LocalDateTime.now()));

        // තෝරගත්ත questions අලුත් quiz එකට copy කරනවා
        for (Question q : all.subList(0, count)) {
            questionRepository.save(new Question(null, quiz.getId(), q.getQuestion_text(),
                    q.getOption_a(), q.getOption_b(), q.getOption_c(), q.getOption_d(), q.getCorrect_option()));
        }
        return quiz.getId();
    }

    @Override
    public QuizDetailsDTO getQuiz(Long id) {
        Quiz quiz = getOwnedQuiz(id);
        List<QuizQuestionDTO> questions = questionRepository.findByQuizId(id).stream()
                .map(q -> new QuizQuestionDTO(q.getId(), q.getQuestion_text(),
                        q.getOption_a(), q.getOption_b(), q.getOption_c(), q.getOption_d()))
                .toList();
        return new QuizDetailsDTO(quiz.getId(), quiz.getDocument_id(), quiz.getTitle(),
                quiz.getTotal_question(), questions);
    }

    @Override
    public QuizResultDTO submit(Long id, SubmitQuizRequest request) {
        getOwnedQuiz(id);
        List<Question> questions = (List<Question>) questionRepository.findByQuizId(id);
        List<String> answers = request.getAnswer() == null ? List.of() : request.getAnswer();

        int marks = 0;
        for (int i = 0; i < questions.size(); i++) {
            if (i < answers.size() && answers.get(i) != null
                    && answers.get(i).trim().equalsIgnoreCase(questions.get(i).getCorrect_option())) {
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
        Long ownerId = (quiz == null) ? null : quizRepository.findOwnerId(id);
        if (quiz == null || ownerId == null || !ownerId.equals(currentUser.getId())) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Quiz not found");
        }
        return quiz;
    }
}