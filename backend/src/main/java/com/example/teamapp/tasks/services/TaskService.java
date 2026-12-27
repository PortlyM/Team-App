package com.example.teamapp.tasks.services;

import com.example.teamapp.tasks.domain.dtos.CreateTaskRequest;
import com.example.teamapp.tasks.domain.dtos.TaskDto;
import com.example.teamapp.tasks.domain.dtos.UpdateTaskStatus;
import com.example.teamapp.tasks.domain.enitities.Task;

import java.util.UUID;

public interface TaskService {
    TaskDto createTask(CreateTaskRequest createTaskRequest, UUID listId);
    TaskDto updateTaskStatus(UUID taskId, UpdateTaskStatus updateTaskStatus);
    void deleteTask(UUID taskId);
    TaskDto getTask(UUID taskId);
}
