package com.doc.service;

import com.doc.dto.DocumentMetaDataDto;
import com.doc.dto.DocumentResponseDto;
import com.doc.entity.DocumentMetaData;
import com.doc.entity.DocumentStatus;
import com.doc.entity.User;
import com.doc.exception.DocumentProcessingException;
import com.doc.exception.ResourceNotFoundException;
import com.doc.repository.DocumentMetaDataRepo;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.modelmapper.ModelMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.document.Document;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class DocumentMetaDataService {

    private static final Logger log = LoggerFactory.getLogger(DocumentMetaDataService.class);
    private final DocumentMetaDataRepo documentMetaDataRepo;
    private final DocumentParseService parseService;
    private final DocumentIngestionService ingestService;
    private final ModelMapper modelMapper;
    private final JdbcTemplate jdbcTemplate;

    //method to upload and parse document
    @Transactional
    public DocumentResponseDto UploadAndProcess(MultipartFile file, User user) {

        String fileName = file.getOriginalFilename() != null ? file.getOriginalFilename() : "document";
        String contentType = file.getContentType() != null ? file.getContentType() : "application/octet-stream";

        //document metadata create
        DocumentMetaData documentMetaData = DocumentMetaData.builder().filename(fileName).
                contentType(contentType)
                .fileSize(file.getSize())
                .user(user)
                .status(DocumentStatus.UPLOADING)
                .createdAt(LocalDateTime.now())
                .build();

        //save the document metadata
        documentMetaData = documentMetaDataRepo.save(documentMetaData);
        List<Document> parseDocs = null;
        int chunkCreated = 0;

        try {
            //parse the file
            parseDocs = parseService.parse(file);

            //ingest service
            chunkCreated = ingestService.ingest(documentMetaData, parseDocs);
        } catch (DocumentProcessingException e) {
            log.info("Document metadata deleting due to fail processing");
            documentMetaDataRepo.delete(documentMetaData);
            throw e;
        }


        return DocumentResponseDto.builder()
                .id(documentMetaData.getId())
                .fileName(documentMetaData.getFilename())
                .fileSize(documentMetaData.getFileSize())
                .chunksCreated(chunkCreated)
                .status(documentMetaData.getStatus())
                .userId(user.getId())
                .message("Document successfully processed and indexed")
                .build();
    }

    public List<DocumentResponseDto> uploadMultipleDocuments(List<MultipartFile> files,User user) {

        List<DocumentResponseDto> responseDtos = new ArrayList<>();

        for (MultipartFile file : files) {
            DocumentResponseDto result = this.UploadAndProcess(file,user);
            responseDtos.add(result);
        }

        return responseDtos;

    }

    //    to get all the documents: This method is useful for admin
    public List<DocumentMetaDataDto> getAllDocuments() {
        List<DocumentMetaData> allDocuments = documentMetaDataRepo.findAllByOrderByCreatedAtDesc();
        return allDocuments.stream().map(documentMetaData -> modelMapper.map(documentMetaData, DocumentMetaDataDto.class)).toList();
    }

    // to get all the documents based on user
    public List<DocumentMetaDataDto> getAllDocumentsByUser(User user){

        List<DocumentMetaData> documents = documentMetaDataRepo.findByUserOrderByCreatedAtDesc(user);
        return documents.stream().map(documentMetaData -> modelMapper.map(documentMetaData, DocumentMetaDataDto.class)).toList();

    }

    public DocumentMetaDataDto getDocumentById(UUID id) {
        DocumentMetaData document = documentMetaDataRepo.findById(id).orElseThrow(() -> new ResourceNotFoundException("Document with given id not found !!"));
        return modelMapper.map(document, DocumentMetaDataDto.class);
    }


    @Transactional
    public void deleteDocument(UUID id) {
        DocumentMetaData documentMetadata = documentMetaDataRepo.findById(id).orElseThrow(() -> new ResourceNotFoundException("Document with given id not found !!"));

        documentMetaDataRepo.delete(documentMetadata);
        try {
            String deleteVectorsSql = "DELETE FROM vector_store WHERE metadata->>'documentId' = ?";
            int deletedCount = jdbcTemplate.update(deleteVectorsSql, id.toString());
            log.info("Deleted {} vector chunks for document id {} ", deletedCount, id);
        } catch (Exception e) {
            log.warn("cloud not delete vectors from vector store directly: {}", e.getMessage());
        }
    }
}
