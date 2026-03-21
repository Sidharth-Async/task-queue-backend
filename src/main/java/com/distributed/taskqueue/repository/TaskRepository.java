package com.distributed.taskqueue.repository;

import com.distributed.taskqueue.model.Task;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.Optional;
import java.util.UUID;

public interface TaskRepository extends JpaRepository<Task, UUID> {

    Optional<Task> findFirstByStatusOrderByCreatedAtAsc(Task.Status status);

    @Modifying
    @Query("UPDATE Task t SET t.status = 'PENDING' " +
            "WHERE t.status = 'PROCESSING' AND t.updatedAt < :timeoutThreshold")
    int resetStuckTasks(@Param("timeoutThreshold") LocalDateTime timeoutThreshold);
}
