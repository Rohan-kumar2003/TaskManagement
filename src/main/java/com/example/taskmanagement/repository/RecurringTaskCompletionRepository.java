package com.example.taskmanagement.repository;

import com.example.taskmanagement.model.RecurringTaskCompletion;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public interface RecurringTaskCompletionRepository extends JpaRepository<RecurringTaskCompletion, Long> {
    
    // FIXED: Changed to User_Id (with underscore)
    Optional<RecurringTaskCompletion> findByRecurringTask_IdAndUser_IdAndCompletionDate(
            Long recurringTaskId, Long userId, LocalDate completionDate);
    
    List<RecurringTaskCompletion> findByUser_IdAndCompletionDateBetween(
            Long userId, LocalDate startDate, LocalDate endDate);
}
