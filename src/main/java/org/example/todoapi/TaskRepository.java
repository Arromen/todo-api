package org.example.todoapi;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface TaskRepository extends JpaRepository<Task, Long> {

    List<Task> findByCompleted(Boolean completed);

    @Query("SELECT t FROM Task t WHERE (:completed IS NULL OR t.completed = :completed)")
    List<Task> findByCompletedOrAll(@Param("completed") Boolean completed);
}
