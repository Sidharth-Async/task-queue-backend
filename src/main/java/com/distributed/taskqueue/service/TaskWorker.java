package com.distributed.taskqueue.service;

import com.distributed.taskqueue.model.Task;
import com.distributed.taskqueue.repository.TaskRepository;
import jakarta.transaction.Transactional;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.Optional;

@Component
@Slf4j
public class TaskWorker {
    private final TaskService taskservice;
    private final TaskRepository taskRepository;
    public TaskWorker(TaskService taskservice, TaskRepository taskRepository){
        this.taskservice = taskservice;
        this.taskRepository = taskRepository;
    }

    @Scheduled(fixedRate = 30000)
    public void worker (){
        log.info("Worker checking for new tasks...");
        Optional<Task> optionalTask = taskservice.fetchNextTask();
        if(optionalTask.isPresent()){
            Task task = optionalTask.get();
            processTask(task);
        } else {
            log.info("No pending tasks found. Going back to sleep.");
        }
    }

    public void processTask(Task task){
        log.info("STARTING: Task ID {} | Payload: {}", task.getId(), task.getPayload());
        try {
            Thread.sleep(30000);
            taskservice.completeTask(task.getId());
            log.info("COMPLETED: Task ID {}", task.getId());
        } catch (InterruptedException e) {
            log.error("Error processing task: {}", e.getMessage());
            Thread.currentThread().interrupt();
        }
    }
    @Scheduled(fixedRate = 30000)
    @Transactional
    public void ghostProcessTask(){
        log.info("Ghost Process Task");
        LocalDateTime fiveMinutesAgo = LocalDateTime.now().minusMinutes(5);
        int resetCount = taskRepository.resetStuckTasks(fiveMinutesAgo);
        if(resetCount > 0){
            log.info("Reset {} stuck tasks", resetCount);
        }

    }
}
