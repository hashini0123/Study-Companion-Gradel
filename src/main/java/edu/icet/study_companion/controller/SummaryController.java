package edu.icet.study_companion.controller;

import edu.icet.study_companion.dto.GenerateSummaryRequest;
import edu.icet.study_companion.dto.SummaryDTO;
import edu.icet.study_companion.service.SummaryService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/summaries")
@RequiredArgsConstructor
public class SummaryController {

    private final SummaryService summaryService;

    @PostMapping("/generate")
    public ResponseEntity<SummaryDTO> generate(@RequestBody GenerateSummaryRequest request) {
        return new ResponseEntity<>(summaryService.generate(request.getDocumentId()), HttpStatus.CREATED);
    }

    @GetMapping("/{documentId}")
    public ResponseEntity<SummaryDTO> get(@PathVariable("documentId") Long documentId) {
        return ResponseEntity.ok(summaryService.getByDocumentId(documentId));
    }
}