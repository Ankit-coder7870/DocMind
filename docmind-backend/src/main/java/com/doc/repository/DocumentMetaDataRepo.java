package com.doc.repository;



import com.doc.entity.DocumentMetaData;
import com.doc.entity.DocumentStatus;
import com.doc.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface DocumentMetaDataRepo extends JpaRepository<DocumentMetaData, UUID> {

    public List<DocumentMetaData> findAllByOrderByCreatedAtDesc();
    public List<DocumentMetaData> findByStatus(DocumentStatus status);
    List<DocumentMetaData> findByUserOrderByCreatedAtDesc(User user);
}
