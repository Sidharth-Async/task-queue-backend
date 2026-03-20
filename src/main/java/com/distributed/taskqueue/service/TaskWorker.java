package com.distributed.taskqueue.service;

import com.distributed.taskqueue.model.Task;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.util.Optional;

@Component
@Slf4j
public class TaskWorker {
    private final TaskService taskservice;
    public TaskWorker(TaskService taskservice){
        this.taskservice = taskservice;
    }

    @Scheduled(fixedRate = 1000)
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
            Thread.sleep(2000);
            taskservice.completeTask(task.getId());
            log.info("COMPLETED: Task ID {}", task.getId());
        } catch (InterruptedException e) {
            log.error("Error processing task: {}", e.getMessage());
            Thread.currentThread().interrupt();
        }
    }
}
