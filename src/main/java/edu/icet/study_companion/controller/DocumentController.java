package edu.icet.study_companion.controller;

import edu.icet.study_companion.dto.DocumentDTO;
import edu.icet.study_companion.dto.DocumentDetailsDTO;
import edu.icet.study_companion.dto.DocumentListItemDTO;
import edu.icet.study_companion.service.DocumentService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequiredArgsConstructor
@RequestMapping("api/documents")
public class DocumentController {

    private final DocumentService documentService;

    @PostMapping(value = "/upload", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<DocumentDTO> uploadDocument(
            @RequestParam("user_id") Integer userId,
            @RequestPart("file") MultipartFile file) {

        DocumentDTO response = documentService.uploadDocument(userId, file);
        return new ResponseEntity<>(response, HttpStatus.CREATED);
    }

    @GetMapping
    public ResponseEntity<List<DocumentListItemDTO>> getDocumentsByUSerId(@RequestParam("user_id") Integer userId){
        List<DocumentListItemDTO> document = documentService.getDocumentsByUserId(userId);
        return new ResponseEntity<>(document, HttpStatus.OK);
    }

    @GetMapping("/{id}")
    public ResponseEntity<DocumentDetailsDTO> getDocumentById(
            @PathVariable("id") Long id,
            @RequestParam("user_id") Integer userId) {

        DocumentDetailsDTO document = documentService.getDocumentById(id, userId);
        return new ResponseEntity<>(document, HttpStatus.OK);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Map<String, String>> deleteDocument(
            @PathVariable("id") Long id,
            @RequestParam("user_id") Integer userId) {

        String message = documentService.deleteDocument(id, userId);

        Map<String, String> response = new HashMap<>();
        response.put("message", message);

        return new ResponseEntity<>(response, HttpStatus.OK);
    }

}