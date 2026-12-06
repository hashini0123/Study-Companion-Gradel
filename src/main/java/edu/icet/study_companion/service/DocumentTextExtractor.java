package edu.icet.study_companion.service;

import edu.icet.study_companion.entity.Document;
import org.apache.pdfbox.Loader;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.text.PDFTextStripper;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ResponseStatusException;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

@Component
public class DocumentTextExtractor {

    private static final int MAX_CHARS = 6000;   // local model එකට ලොකු text යවන්න බෑ

    public String extract(Document doc) {
        try {
            Path path = Paths.get(doc.getFile_path());
            String name = doc.getFile_name() == null ? "" : doc.getFile_name().toLowerCase();
            String text;

            if (name.endsWith(".pdf")) {
                try (PDDocument pdf = Loader.loadPDF(path.toFile())) {
                    text = new PDFTextStripper().getText(pdf);
                }
            } else if (name.endsWith(".txt")) {
                text = Files.readString(path);
            } else {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Only PDF and TXT files are supported");
            }

            text = text.trim();
            if (text.isEmpty()) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "No readable text found in document");
            }
            return text.length() > MAX_CHARS ? text.substring(0, MAX_CHARS) : text;

        } catch (IOException e) {
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "Could not read file: " + e.getMessage());
        }
    }
}