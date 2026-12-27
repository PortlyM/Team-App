package com.example.teamapp.tasks.services.impl;

import com.example.teamapp.tasks.domain.TaskMapper;
import com.example.teamapp.tasks.domain.dtos.CreateTaskRequest;
import com.example.teamapp.tasks.domain.dtos.TaskDto;
import com.example.teamapp.tasks.domain.dtos.UpdateTaskStatus;
import com.example.teamapp.tasks.domain.enitities.Task;
import com.example.teamapp.tasks.domain.enitities.TodoList;
import com.example.teamapp.tasks.repository.TaskRepository;
import com.example.teamapp.tasks.repository.TodoListRepository;
import com.example.teamapp.tasks.services.TaskService;
import jakarta.persistence.EntityExistsException;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.CachePut;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.cache.annotation.Caching;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@RequiredArgsConstructor
public class TaskServiceImpl implements TaskService {

    private final TaskRepository taskRepository;
    private final TodoListRepository todoListRepository;
    private final TaskMapper taskMapper;

    @Override
    @Transactional
    @Caching(put = @CachePut(value = "tasks", key = "#result.id"), evict = { @CacheEvict(value = "todoLists", allEntries = true), @CacheEvict(value = "teams", allEntries = true) })
    public TaskDto createTask(CreateTaskRequest createTaskRequest, UUID listId) {
        Task task = taskMapper.toEntity(createTaskRequest);
        TodoList todoList = todoListRepository.findById(listId)
                    .orElseThrow(() -> new EntityNotFoundException("List with id " + listId + " not found"));
        task.setList(todoList);

        if (!taskRepository.existsByContent(task.getContent())) {
            Task savedTask = taskRepository.save(task);
            return taskMapper.toDto(savedTask);
        }
        throw new EntityExistsException("Task " + task.getContent() + " already exists");
    }

    @Override
    @Caching(put = @CachePut(value = "tasks", key = "#taskId"), evict = { @CacheEvict(value = "todoLists", allEntries = true), @CacheEvict(value = "teams", allEntries = true) })
    public TaskDto updateTaskStatus(UUID taskId, UpdateTaskStatus updateTaskStatus) {
        Task task = taskRepository.findById(taskId).orElseThrow(() -> new EntityNotFoundException("Task with id " + taskId + " not found"));
        task.setStatus(updateTaskStatus.getStatus());
        Task savedTask = taskRepository.save(task);
        return taskMapper.toDto(savedTask);
    }

    @Override
    @Caching(evict = { @CacheEvict(value = "tasks", key = "#taskId"), @CacheEvict(value = "todoLists", allEntries = true), @CacheEvict(value = "teams", allEntries = true) })
    public void deleteTask(UUID taskId) {
        taskRepository.deleteById(taskId);
    }

    @Override
    @Cacheable(value = "tasks", key = "#taskId")
    public TaskDto getTask(UUID taskId) {
        Task foundTask = taskRepository.findById(taskId)
                .orElseThrow(() -> new EntityNotFoundException("Task with id " + taskId + " not found"));
        return taskMapper.toDto(foundTask);
    }
}
