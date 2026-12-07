package edu.icet.study_companion.controller;

import edu.icet.study_companion.dto.GenerateQuestionsRequest;
import edu.icet.study_companion.dto.QuestionDTO;
import edu.icet.study_companion.service.QuestionService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/questions")
@RequiredArgsConstructor
public class QuestionController {

    private final QuestionService questionService;

    @PostMapping("/generate")
    public ResponseEntity<List<QuestionDTO>> generate(@RequestBody GenerateQuestionsRequest request) {
        List<QuestionDTO> questions = questionService.generate(request.getDocument_id(), request.getCount());
        return new ResponseEntity<>(questions, HttpStatus.CREATED);
    }

    @GetMapping("/{document_id}")
    public ResponseEntity<List<QuestionDTO>> getQuestions(@PathVariable("document_id") Long documentId) {
        return new ResponseEntity<>(questionService.getByDocumentId(documentId), HttpStatus.OK);
    }
}