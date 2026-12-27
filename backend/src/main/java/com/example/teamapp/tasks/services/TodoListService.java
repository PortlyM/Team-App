package com.example.teamapp.tasks.services;

import com.example.teamapp.tasks.domain.dtos.CreateTodoListRequest;
import com.example.teamapp.tasks.domain.dtos.TodoListDto;
import com.example.teamapp.tasks.domain.enitities.TodoList;

import java.util.List;
import java.util.UUID;

public interface TodoListService {
    TodoListDto createTodoList(UUID teamId, CreateTodoListRequest createTodoListRequest);
    void deleteTodoListById(UUID listId);
    List<TodoListDto> getAllLists(UUID teamId);
}
