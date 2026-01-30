package com.example.taskmanagement.repository;

import com.example.taskmanagement.model.Task;
import com.example.taskmanagement.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface TaskRepository extends JpaRepository<Task, Long> {
	
    List<Task> findByAssignedTo(User assignedTo);
    List<Task> findByAssignedToOrderByCreatedAtDesc(User assignedTo);
    List<Task> findByCreatedBy(User createdBy);
    List<Task> findByCreatedByOrderByCreatedAtDesc(User createdBy);
    List<Task> findByStatus(String status);
    
    List<Task> findByAssignedTo_Id(Long userId);


}
