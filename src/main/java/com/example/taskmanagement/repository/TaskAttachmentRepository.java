package com.example.taskmanagement.repository;

import com.example.taskmanagement.model.TaskAttachment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface TaskAttachmentRepository extends JpaRepository<TaskAttachment, Long> {
    
    // Find all attachments for a specific task
    List<TaskAttachment> findByTaskIdOrderByUploadedAtDesc(Long taskId);
    
    // Find attachments by uploader
    List<TaskAttachment> findByUploadedByIdOrderByUploadedAtDesc(Long userId);
    
    // Count attachments for a task
    Long countByTaskId(Long taskId);
    
    // Custom query with user details
    @Query("SELECT a FROM TaskAttachment a " +
           "LEFT JOIN FETCH a.uploadedBy " +
           "WHERE a.task.id = :taskId " +
           "ORDER BY a.uploadedAt DESC")
    List<TaskAttachment> findAttachmentsWithUserByTaskId(@Param("taskId") Long taskId);
}
