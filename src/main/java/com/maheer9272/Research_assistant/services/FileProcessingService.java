package com.maheer9272.Research_assistant.services;

import org.apache.tika.*;
import org.apache.tika.exception.TikaException;
import org.apache.tika.metadata.Metadata;
import org.apache.tika.parser.AutoDetectParser;
import org.apache.tika.parser.ParseContext;
import org.apache.tika.parser.ocr.TesseractOCRConfig;
import org.apache.tika.parser.pdf.PDFParserConfig;
import org.apache.tika.sax.BodyContentHandler;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.Set;

@Service
public class FileProcessingService {

    @Value("${file.upload.max-size:10485760}")
    private long maxFileSize;

    @Value("${file.upload.allowed-types:pdf,doc,docx,txt}")
    private Set<String> allowedFileTypes;

    public FileProcessingService() {
        Tika tika = new Tika();
        tika.setMaxStringLength(1000000);
    }

    public String extractTextFromFile(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new IllegalArgumentException("File cannot be null or empty");
        }

        if (file.getSize() > maxFileSize) {
            throw new IllegalArgumentException(String.format("File size exceeds maximum limit of %d bytes", maxFileSize));
        }

        String fileExtension = getFileExtension(file.getOriginalFilename());
        if (!allowedFileTypes.contains(fileExtension.toLowerCase())) {
            throw new IllegalArgumentException(
                    String.format("Unsupported file type: %s. Allowed types: %s", fileExtension, String.join(", ", allowedFileTypes)));
        }

        try (var inputStream = file.getInputStream()) {
            TesseractOCRConfig tessConfig = new TesseractOCRConfig();
            tessConfig.setLanguage("eng");

            PDFParserConfig pdfConfig = new PDFParserConfig();
            pdfConfig.setExtractInlineImages(true);

            ParseContext context = new ParseContext();
            context.set(TesseractOCRConfig.class, tessConfig);
            context.set(PDFParserConfig.class, pdfConfig);

            AutoDetectParser parser = new AutoDetectParser();
            context.set(AutoDetectParser.class, parser);

            BodyContentHandler handler = new BodyContentHandler(-1);
            Metadata metadata = new Metadata();

            parser.parse(inputStream, handler, metadata, context);
            String extractedText = handler.toString();

            if (extractedText == null || extractedText.trim().isEmpty()) {
                throw new IllegalStateException("No text could be extracted from the file");
            }
            return extractedText;
        } catch (IOException | TikaException | org.xml.sax.SAXException e) {
            throw new RuntimeException(
                    String.format("Error while processing file '%s': %s", file.getOriginalFilename(), e.getMessage()), e
            );
        }
    }

    private String getFileExtension(String fileName) {
        if (fileName == null || !fileName.contains(".")) {
            return "";
        }
        return fileName.substring(fileName.lastIndexOf(".") + 1);
    }
}