package com.stis.monitoring.attachments.repository;

import com.stis.monitoring.attachments.entity.Attachment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface AttachmentRepository extends JpaRepository<Attachment, Long> {
    List<Attachment> findByVisitAttemptId(Long visitAttemptId);

    int countByVisitAttemptId(Long visitAttemptId);
}