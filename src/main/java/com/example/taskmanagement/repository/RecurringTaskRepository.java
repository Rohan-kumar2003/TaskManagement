package com.example.taskmanagement.repository;

import com.example.taskmanagement.model.RecurringTask;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.List;

public interface RecurringTaskRepository extends JpaRepository<RecurringTask, Long> {
    
    // Option 1: Using underscore notation
    List<RecurringTask> findByAssignedTo_IdAndIsActive(Long userId, Boolean isActive);
    
    // OR Option 2: Using @Query (more explicit)
    // @Query("SELECT r FROM RecurringTask r WHERE r.assignedTo.id = :userId AND r.isActive = :isActive")
    // List<RecurringTask> findWorkerRecurringTasks(@Param("userId") Long userId, @Param("isActive") Boolean isActive);
}
