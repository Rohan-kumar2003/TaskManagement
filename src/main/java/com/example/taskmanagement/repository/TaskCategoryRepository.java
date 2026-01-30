package com.example.taskmanagement.repository;

import com.example.taskmanagement.model.TaskCategory;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface TaskCategoryRepository extends JpaRepository<TaskCategory, Long> {
    List<TaskCategory> findByIsActiveTrue();
    TaskCategory findByName(String name);
}
