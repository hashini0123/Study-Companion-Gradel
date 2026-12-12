package edu.icet.study_companion.controller;

import edu.icet.study_companion.dto.*;
import edu.icet.study_companion.service.QuizService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/quizzes")
@RequiredArgsConstructor
public class QuizController {

    private final QuizService quizService;

    @PostMapping("/create")
    public ResponseEntity<Map<String, Long>> create(@RequestBody CreateQuizRequest request) {
        Map<String, Long> response = new HashMap<>();
        response.put("quiz_id", quizService.createQuiz(request));
        return new ResponseEntity<>(response, HttpStatus.CREATED);
    }

    @GetMapping("/{id}")
    public ResponseEntity<QuizDetailsDTO> getQuiz(@PathVariable("id") Long id) {
        return new ResponseEntity<>(quizService.getQuiz(id), HttpStatus.OK);
    }

    @PostMapping("/{id}/submit")
    public ResponseEntity<QuizResultDTO> submit(@PathVariable("id") Long id,
                                                @RequestBody SubmitQuizRequest request) {
        return new ResponseEntity<>(quizService.submit(id, request), HttpStatus.OK);
    }

    @GetMapping("/user/{user_id}")
    public ResponseEntity<List<QuizHistoryDTO>> history(@PathVariable("user_id") Long userId) {
        return new ResponseEntity<>(quizService.getHistory(userId), HttpStatus.OK);
    }
}