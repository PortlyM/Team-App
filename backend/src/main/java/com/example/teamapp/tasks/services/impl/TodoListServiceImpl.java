package com.example.teamapp.tasks.services.impl;

import com.example.teamapp.tasks.domain.TodoListMapper;
import com.example.teamapp.tasks.domain.dtos.CreateTodoListRequest;
import com.example.teamapp.tasks.domain.dtos.TodoListDto;
import com.example.teamapp.tasks.domain.enitities.TodoList;
import com.example.teamapp.tasks.repository.TodoListRepository;
import com.example.teamapp.tasks.services.TodoListService;
import com.example.teamapp.teams.domain.entity.Team;
import com.example.teamapp.teams.repository.TeamRepository;
import jakarta.persistence.EntityExistsException;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.cache.annotation.Caching;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class TodoListServiceImpl implements TodoListService {

    private final TodoListRepository todoListRepository;
    private final TeamRepository teamRepository;
    private final TodoListMapper todoListMapper;

    @Override
    @Transactional
    @Caching(evict = { @CacheEvict(value = "todoLists", key = "#teamId"), @CacheEvict(value = "teams", key = "#teamId") })
    public TodoListDto createTodoList(UUID teamId, CreateTodoListRequest createTodoListRequest) {
        TodoList createTodoListEntity = todoListMapper.toEntity(createTodoListRequest);
        Team team = teamRepository.findById(teamId)
                .orElseThrow(() -> new EntityNotFoundException("Team with id " + teamId + " does not exist"));
        createTodoListEntity.setTeam(team);

        if (!todoListRepository.existsByName(createTodoListEntity.getName())) {
            TodoList savedTodoList = todoListRepository.save(createTodoListEntity);
            return todoListMapper.toDto(savedTodoList);
        }
        throw new EntityExistsException("Todo list with name " + createTodoListEntity.getName() + " already exists");
    }

    @Override
    @Caching(evict = { @CacheEvict(value = "todoLists", allEntries = true), @CacheEvict(value = "teams", allEntries = true), @CacheEvict(value = "tasks", allEntries = true) })
    public void deleteTodoListById(UUID listId) {
        todoListRepository.deleteById(listId);
    }

    @Override
    @Cacheable(value = "todoLists", key = "#teamId")
    public List<TodoListDto> getAllLists(UUID teamId) {
        List<TodoList> foundTodoList = todoListRepository.findAllByTeam_Id(teamId);
        return todoListMapper.toDtoList(foundTodoList);
    }
}
