package com.example.teamapp.util;

import com.example.teamapp.tasks.domain.TaskStatus;
import com.example.teamapp.tasks.domain.dtos.CreateTaskRequest;
import com.example.teamapp.tasks.domain.dtos.CreateTodoListRequest;
import com.example.teamapp.tasks.domain.dtos.TaskDto;
import com.example.teamapp.tasks.domain.dtos.TodoListDto;
import com.example.teamapp.tasks.domain.enitities.Task;
import com.example.teamapp.tasks.domain.enitities.TodoList;
import com.example.teamapp.teams.domain.dtos.CreateTeamRequest;
import com.example.teamapp.teams.domain.dtos.TeamDto;
import com.example.teamapp.teams.domain.entity.Team;
import com.example.teamapp.user.domain.dtos.RegisterUserRequest;
import com.example.teamapp.user.domain.dtos.UserDto;
import com.example.teamapp.user.domain.entity.User;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class TestDataUtil {

    // --- USER ---

    //User with ID
    public static User createTestUser() {
        return createTestUser("test@example.com", "Test User");
    }

    public static User createTestUser(String email, String name) {
        User userWithId = createTestControllerUser(email, name);
        userWithId.setId(UUID.randomUUID());
        return userWithId;
    }

    //User without ID
    public static User createTestControllerUser() {
        return createTestControllerUser("test@example.com", "Test User");
    }

    public static User createTestControllerUser(String email, String name) {
        return User.builder()
                .email(email)
                .password("encodedPassword123")
                .name(name)
                .createdAt(LocalDateTime.now())
                .teamOwner(new ArrayList<>())
                .teamMember(new ArrayList<>())
                .build();
    }

    //UserDto
    public static UserDto createTestUserDto() {
        return createTestUserDto("test@example.com", "Test User");
    }

    public static UserDto createTestUserDto(String email, String name) {
        return createTestUserDto(UUID.randomUUID(), email, name);
    }

    public static UserDto createTestUserDto(UUID id, String email, String name) {
        return UserDto.builder()
                .id(id)
                .email(email)
                .name(name)
                .build();
    }

    //Register User Request
    public static RegisterUserRequest createTestRegisterRequest() {
        return createTestRegisterRequest("testUser", "test@example.com");
    }

    public static RegisterUserRequest createTestRegisterRequest(String name, String email) {
        return RegisterUserRequest.builder()
                .name(name)
                .email(email)
                .password("testPassword")
                .build();
    }

    // --- TEAM ---

    //Team with ID
    public static Team createTestTeam(User leader) {
        return createTestTeam("Test Team", leader);
    }

    public static Team createTestTeam(String name, User leader) {
        Team teamWithId = createTestControllerTeam(name, leader);
        teamWithId.setId(UUID.randomUUID());
        return teamWithId;
    }

    //Team without ID
    public static Team createTestControllerTeam(User leader) {
        return createTestControllerTeam("Test Team", leader);
    }

    public static Team createTestControllerTeam(String name, User leader) {
        Team team = Team.builder()
                .name(name)
                .leader(leader)
                .todoLists(new ArrayList<>())
                .members(new ArrayList<>(List.of(leader)))
                .build();

        if (leader != null) {
            leader.getTeamOwner().add(team);
            leader.getTeamMember().add(team);
        }

        return team;
    }

    //TeamDto
    public static TeamDto createTestTeamDto(UserDto leader) {
        return createTestTeamDto("Test Team", leader);
    }

    public static TeamDto createTestTeamDto(String name, UserDto leader) {
        return createTestTeamDto(UUID.randomUUID(), name, leader);
    }

    public static TeamDto createTestTeamDto(UUID id, String name, UserDto leader) {
        return TeamDto.builder()
                .id(id)
                .name(name)
                .leader(leader)
                .todoLists(new ArrayList<>())
                .members(leader != null ? new ArrayList<>(List.of(leader)) : new ArrayList<>())
                .build();
    }

    //Create team request
    public static CreateTeamRequest createTeamRequest() {
        return createTeamRequest("Test Team");
    }

    public static CreateTeamRequest createTeamRequest(String name) {
        return CreateTeamRequest.builder()
                .name(name)
                .build();
    }


    // --- TODOLIST ---

    //TodoList with ID
    public static TodoList createTestTodoList(Team team) {
        return createTestTodoList("Test TodoList", team);
    }

    public static TodoList createTestTodoList(String name, Team team) {
        TodoList todoListWithID = createTestControllerTodoList(name, team);
        todoListWithID.setId(UUID.randomUUID());
        return todoListWithID;
    }

    //TodoList without ID
    public static TodoList createTestControllerTodoList(Team team) {
        return createTestControllerTodoList("Test TodoList", team);
    }

    public static TodoList createTestControllerTodoList(String name, Team team) {
        TodoList todoList = TodoList.builder()
                .name(name)
                .team(team)
                .tasks(new ArrayList<>())
                .build();

        if (team != null) {
            team.getTodoLists().add(todoList);
        }

        return todoList;
    }

    //TodoListDto
    public static TodoListDto createTestTodoListDto(UUID teamId) {
        return createTestTodoListDto("Test TodoList", teamId);
    }

    public static TodoListDto createTestTodoListDto(String name, UUID teamId) {
        return createTestTodoListDto(UUID.randomUUID(), name, teamId);
    }

    public static TodoListDto createTestTodoListDto(UUID id, String name, UUID teamId) {
        return TodoListDto.builder()
                .id(id)
                .name(name)
                .teamId(teamId)
                .tasks(new ArrayList<>())
                .build();
    }

    //Create todo list request
    public static CreateTodoListRequest createRequestTodoList() {
        return createRequestTodoList("Test TodoList");
    }

    public static CreateTodoListRequest createRequestTodoList(String name) {
        return CreateTodoListRequest.builder()
                .name(name)
                .build();
    }

    // --- TASK ---

    //Task with ID
    public static Task createTestTask(TodoList list) {
        return createTestTask("Do something awesome", TaskStatus.NOT_STARTED, list);
    };

    public static Task createTestTask(String content, TaskStatus status, TodoList list) {
        Task taskWithID = createTestControllerTask(content, status, list);
        taskWithID.setId(UUID.randomUUID());
        return taskWithID;
    }

    //Task without ID
    public static Task createTestControllerTask(TodoList list) {
        return createTestControllerTask("Do something awesome", TaskStatus.NOT_STARTED, list);
    }

    public static Task createTestControllerTask(String content, TaskStatus status, TodoList list) {
        Task task = Task.builder()
                .content(content)
                .status(status)
                .list(list)
                .build();

        if (list != null) {
            list.getTasks().add(task);
        }

        return task;
    }

    //TaskDto
    public static TaskDto createTestTaskDto(UUID todoListId) {
        return createTestTaskDto("Do something awesome", TaskStatus.NOT_STARTED, todoListId);
    }

    public static TaskDto createTestTaskDto(String content, TaskStatus status, UUID todoListId) {
        return createTestTaskDto(UUID.randomUUID(), content, status, todoListId);
    }

    public static TaskDto createTestTaskDto(UUID id, String content, TaskStatus status, UUID todoListId) {
        return TaskDto.builder()
                .id(id)
                .content(content)
                .status(status)
                .todoListId(todoListId)
                .build();
    }

    //Create task request
    public static CreateTaskRequest createTestTaskRequest(UUID listId) {
        return createTestTaskRequest("Test task content", TaskStatus.NOT_STARTED, listId);
    }

    public static CreateTaskRequest createTestTaskRequest(String content, TaskStatus status, UUID listId) {
        return CreateTaskRequest.builder()
                .content(content)
                .status(status)
                .todoListId(listId)
                .build();
    }

    // --- PAGINATION UTIL ---

    //Pageable util
    public static Pageable createPageable(int start, int end) {
        return PageRequest.of(start, end);
    }

    public static Pageable createPageable() {
        return createPageable(0, 100);
    }
}
