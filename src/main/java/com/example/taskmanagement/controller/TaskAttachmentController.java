package com.example.taskmanagement.controller;

import com.example.taskmanagement.model.Task;
import com.example.taskmanagement.model.TaskAttachment;
import com.example.taskmanagement.model.User;
import com.example.taskmanagement.repository.TaskAttachmentRepository;
import com.example.taskmanagement.repository.TaskRepository;
import com.example.taskmanagement.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.util.*;

@RestController
@RequestMapping("/api/attachments")
@CrossOrigin(origins = "*")
public class TaskAttachmentController {
    
    @Autowired
    private TaskAttachmentRepository attachmentRepository;
    
    @Autowired
    private TaskRepository taskRepository;
    
    @Autowired
    private UserRepository userRepository;
    
    private static final String UPLOAD_DIR = "uploads/task-attachments/";
    
    // Get all attachments for a task
    @GetMapping("/task/{taskId}")
    public ResponseEntity<List<Map<String, Object>>> getTaskAttachments(@PathVariable Long taskId) {
        List<TaskAttachment> attachments = attachmentRepository.findAttachmentsWithUserByTaskId(taskId);
        List<Map<String, Object>> response = new ArrayList<>();
        
        for (TaskAttachment attachment : attachments) {
            Map<String, Object> attachmentMap = new HashMap<>();
            attachmentMap.put("id", attachment.getId());
            attachmentMap.put("taskId", attachment.getTask().getId());
            attachmentMap.put("fileName", attachment.getFileName());
            attachmentMap.put("filePath", attachment.getFilePath());
            attachmentMap.put("fileSize", attachment.getFileSize());
            attachmentMap.put("uploadedAt", attachment.getUploadedAt());
            
            // User details
            Map<String, Object> userMap = new HashMap<>();
            userMap.put("id", attachment.getUploadedBy().getId());
            userMap.put("name", attachment.getUploadedBy().getName());
            userMap.put("username", attachment.getUploadedBy().getUsername());
            attachmentMap.put("uploadedBy", userMap);
            
            response.add(attachmentMap);
        }
        
        return ResponseEntity.ok(response);
    }
    
    // Upload file to task
    @PostMapping("/upload")
    public ResponseEntity<?> uploadFile(
            @RequestParam("file") MultipartFile file,
            @RequestParam("taskId") Long taskId,
            @RequestParam("userId") Long userId) {
        try {
            if (file.isEmpty()) {
                return ResponseEntity.badRequest().body("Please select a file to upload");
            }
            
            Task task = taskRepository.findById(taskId)
                .orElseThrow(() -> new RuntimeException("Task not found"));
            
            User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));
            
            // Create directory if not exists
            File uploadDir = new File(UPLOAD_DIR);
            if (!uploadDir.exists()) {
                uploadDir.mkdirs();
            }
            
            // Generate unique filename
            String originalFilename = file.getOriginalFilename();
            String extension = originalFilename.substring(originalFilename.lastIndexOf("."));
            String uniqueFilename = System.currentTimeMillis() + "_" + originalFilename;
            
            // Save file
            Path filePath = Paths.get(UPLOAD_DIR + uniqueFilename);
            Files.copy(file.getInputStream(), filePath);
            
            // Save to database
            TaskAttachment attachment = new TaskAttachment();
            attachment.setTask(task);
            attachment.setFileName(originalFilename);
            attachment.setFilePath(filePath.toString());
            attachment.setFileSize(file.getSize());
            attachment.setUploadedBy(user);
            attachment.setUploadedAt(LocalDateTime.now());
            
            TaskAttachment saved = attachmentRepository.save(attachment);
            
            Map<String, Object> response = new HashMap<>();
            response.put("id", saved.getId());
            response.put("fileName", saved.getFileName());
            response.put("fileSize", saved.getFileSize());
            response.put("message", "File uploaded successfully");
            
            return ResponseEntity.ok(response);
        } catch (IOException e) {
            return ResponseEntity.badRequest().body("Error uploading file: " + e.getMessage());
        }
    }
    
    // Download/View file
    @GetMapping("/download/{id}")
    public ResponseEntity<Resource> downloadFile(@PathVariable Long id) {
        try {
            TaskAttachment attachment = attachmentRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Attachment not found"));
            
            Path filePath = Paths.get(attachment.getFilePath());
            Resource resource = new UrlResource(filePath.toUri());
            
            if (resource.exists() && resource.isReadable()) {
                String contentType = Files.probeContentType(filePath);
                if (contentType == null) {
                    contentType = "application/octet-stream";
                }
                
                return ResponseEntity.ok()
                    .contentType(MediaType.parseMediaType(contentType))
                    .header(HttpHeaders.CONTENT_DISPOSITION, 
                           "attachment; filename=\"" + attachment.getFileName() + "\"")
                    .body(resource);
            } else {
                return ResponseEntity.notFound().build();
            }
        } catch (Exception e) {
            return ResponseEntity.badRequest().build();
        }
    }
    
    // Delete attachment
    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteAttachment(@PathVariable Long id) {
        try {
            TaskAttachment attachment = attachmentRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Attachment not found"));
            
            // Delete file from disk
            Path filePath = Paths.get(attachment.getFilePath());
            Files.deleteIfExists(filePath);
            
            // Delete from database
            attachmentRepository.deleteById(id);
            
            return ResponseEntity.ok().body("Attachment deleted successfully");
        } catch (Exception e) {
            return ResponseEntity.badRequest().body("Error: " + e.getMessage());
        }
    }
}
