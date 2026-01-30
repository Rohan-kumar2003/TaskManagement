package com.example.taskmanagement.repository;

import com.example.taskmanagement.model.TaskComment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface TaskCommentRepository extends JpaRepository<TaskComment, Long> {
    
    // Find all comments for a specific task
    List<TaskComment> findByTaskIdOrderByCreatedAtDesc(Long taskId);
    
    // Find comments by user
    List<TaskComment> findByUserIdOrderByCreatedAtDesc(Long userId);
    
    // Count comments for a task
    Long countByTaskId(Long taskId);
    
    // Custom query with user details
    @Query("SELECT c FROM TaskComment c " +
           "LEFT JOIN FETCH c.user " +
           "WHERE c.task.id = :taskId " +
           "ORDER BY c.createdAt DESC")
    List<TaskComment> findCommentsWithUserByTaskId(@Param("taskId") Long taskId);
}
