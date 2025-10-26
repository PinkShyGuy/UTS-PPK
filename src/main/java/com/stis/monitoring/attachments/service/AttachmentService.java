package com.stis.monitoring.attachments.service;

import com.stis.monitoring.attachments.dto.AttachmentDto;
import com.stis.monitoring.attachments.entity.Attachment;
import com.stis.monitoring.attachments.repository.AttachmentRepository;
import com.stis.monitoring.common.enums.Role;
import com.stis.monitoring.common.exception.ResourceNotFoundException;
import com.stis.monitoring.common.exception.UnauthorizedException;
import com.stis.monitoring.users.entity.User;
import com.stis.monitoring.users.repository.UserRepository;
import com.stis.monitoring.visits.entity.VisitAttempt;
import com.stis.monitoring.visits.repository.VisitRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class AttachmentService {

    private final AttachmentRepository attachmentRepository;
    private final VisitRepository visitRepository;
    private final UserRepository userRepository;

    @Value("${app.upload.dir}")
    private String uploadDir;

    private static final long MAX_FILE_SIZE = 5 * 1024 * 1024; // 5MB

    @Transactional
    public AttachmentDto uploadAttachment(Long visitId, MultipartFile file) {
        VisitAttempt visit = visitRepository.findById(visitId)
                .orElseThrow(() -> new ResourceNotFoundException("Visit not found with id: " + visitId));

        String email = SecurityContextHolder.getContext().getAuthentication().getName();
        User currentUser = userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        if (currentUser.getRole() == Role.ENUMERATOR &&
                !visit.getAssignment().getEnumerator().getId().equals(currentUser.getId())) {
            throw new UnauthorizedException("You can only upload attachments for your own visits");
        }

        if (file.isEmpty()) {
            throw new IllegalArgumentException("File is empty");
        }

        if (file.getSize() > MAX_FILE_SIZE) {
            throw new IllegalArgumentException("File size exceeds maximum limit of 5MB");
        }

        String contentType = file.getContentType();
        if (contentType == null || !contentType.startsWith("image/")) {
            throw new IllegalArgumentException("Only image files are allowed");
        }

        String originalFilename = file.getOriginalFilename();
        String extension = originalFilename != null && originalFilename.contains(".")
                ? originalFilename.substring(originalFilename.lastIndexOf("."))
                : "";
        String uniqueFilename = UUID.randomUUID().toString() + extension;

        Long surveyId = visit.getAssignment().getSurvey().getId();
        Long assignmentId = visit.getAssignment().getId();
        Path uploadPath = Paths.get(uploadDir, surveyId.toString(), assignmentId.toString());

        try {
            Files.createDirectories(uploadPath);
            Path filePath = uploadPath.resolve(uniqueFilename);
            Files.copy(file.getInputStream(), filePath, StandardCopyOption.REPLACE_EXISTING);

            String fileUrl = String.format("/uploads/%d/%d/%s", surveyId, assignmentId, uniqueFilename);

            Attachment attachment = new Attachment();
            attachment.setVisitAttempt(visit);
            attachment.setFileName(originalFilename);
            attachment.setFileUrl(fileUrl);
            attachment.setMimeType(contentType);
            attachment.setSizeBytes(file.getSize());

            Attachment saved = attachmentRepository.save(attachment);
            log.info("File uploaded successfully: {}", fileUrl);

            return mapToDto(saved);

        } catch (IOException e) {
            log.error("Error uploading file", e);
            throw new RuntimeException("Could not store file: " + e.getMessage());
        }
    }

    @Transactional
    public void deleteAttachment(Long id) {
        Attachment attachment = attachmentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Attachment not found with id: " + id));

        String email = SecurityContextHolder.getContext().getAuthentication().getName();
        User currentUser = userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        if (currentUser.getRole() == Role.ENUMERATOR &&
                !attachment.getVisitAttempt().getAssignment().getEnumerator().getId().equals(currentUser.getId())) {
            throw new UnauthorizedException("You can only delete your own attachments");
        }

        try {
            Path filePath = Paths.get(uploadDir).resolve(attachment.getFileUrl().substring(9)); // Remove /uploads/
            Files.deleteIfExists(filePath);
            log.info("File deleted from filesystem: {}", filePath);
        } catch (IOException e) {
            log.warn("Could not delete file from filesystem", e);
        }

        attachmentRepository.delete(attachment);
    }

    private AttachmentDto mapToDto(Attachment attachment) {
        return new AttachmentDto(
                attachment.getId(),
                attachment.getVisitAttempt().getId(),
                attachment.getFileName(),
                attachment.getFileUrl(),
                attachment.getMimeType(),
                attachment.getSizeBytes(),
                attachment.getUploadedAt()
        );
    }
}
