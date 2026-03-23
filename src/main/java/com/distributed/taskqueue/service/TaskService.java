package com.distributed.taskqueue.service;

import com.distributed.taskqueue.model.Task;
import com.distributed.taskqueue.repository.TaskRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.Optional;
import java.util.UUID;


@Service
@RequiredArgsConstructor
public class TaskService {

    private final TaskRepository taskRepository;

    //Method 1: enqueueTask
    @Transactional
    public Task enqueue(String payload ) {
        Task task = new Task();
        task.setPayload(payload);
        task.setStatus(Task.Status.PENDING);
        return taskRepository.save(task);

    }

    //Method 2: fetchNextTask
    @Transactional
    public Optional<Task> fetchNextTask() {
        Optional<Task> optionalTask = taskRepository.findFirstByStatusOrderByCreatedAtAsc(Task.Status.PENDING);
        if (optionalTask.isPresent()) {
            Task task = optionalTask.get();
            task.setStatus(Task.Status.PROCESSING);
            return Optional.of(taskRepository.save(task));
        }
        return Optional.empty();
    }

    //Method 3: completeTask
    @Transactional
    public void completeTask(UUID id) {
        taskRepository.findById(id).ifPresent(task -> {
            task.setStatus(Task.Status.COMPLETED);
            taskRepository.save(task);
        });
    }

    @Transactional
    public int resetStuckTasks(int minutesOld) {
        LocalDateTime threshold = LocalDateTime.now().minusMinutes(minutesOld);
        return taskRepository.resetStuckTasks(threshold);
    }
}
