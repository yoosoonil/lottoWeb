package com.example.todo.service;

import com.example.todo.dto.TodoFormDto;
import com.example.todo.dto.TodoRequestDto;
import com.example.todo.dto.TodoResponseDto;
import com.example.todo.entity.Todo;
import com.example.todo.entity.User;
import com.example.todo.exception.ResourceNotFoundException;
import com.example.todo.repository.TodoRepository;
import com.example.todo.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class TodoService {

    private final TodoRepository todoRepository;
    private final UserRepository userRepository;

    @Transactional
    public TodoResponseDto createTodo(TodoRequestDto request) {
        User user = findUserOrThrow(request.getUserId());
        Todo todo = new Todo(request.getTitle(), request.isCompleted(), user);
        Todo saved = todoRepository.save(todo);
        return new TodoResponseDto(saved);
    }

    public List<TodoResponseDto> getTodos(Long userId, Boolean completed) {
        List<Todo> todos;
        if (userId != null && completed != null) {
            todos = todoRepository.findByUserIdAndCompleted(userId, completed);
        } else if (userId != null) {
            todos = todoRepository.findByUserId(userId);
        } else {
            todos = todoRepository.findAll();
        }
        return todos.stream().map(TodoResponseDto::new).toList();
    }

    // ---- 세션 로그인 사용자 전용(웹 화면) : 본인 소유 할 일만 접근 가능하도록 소유권 검증 ----

    public List<TodoResponseDto> getTodosForUser(Long userId, Boolean completed) {
        List<Todo> todos = (completed != null)
                ? todoRepository.findByUserIdAndCompleted(userId, completed)
                : todoRepository.findByUserId(userId);
        return todos.stream().map(TodoResponseDto::new).toList();
    }

    public TodoResponseDto getTodoForUser(Long id, Long userId) {
        return new TodoResponseDto(findTodoOwnedByOrThrow(id, userId));
    }

    @Transactional
    public TodoResponseDto createTodoForUser(Long userId, TodoFormDto form) {
        User user = findUserOrThrow(userId);
        Todo todo = new Todo(form.getTitle(), form.isCompleted(), user);
        return new TodoResponseDto(todoRepository.save(todo));
    }

    @Transactional
    public TodoResponseDto updateTodoForUser(Long id, Long userId, TodoFormDto form) {
        Todo todo = findTodoOwnedByOrThrow(id, userId);
        todo.setTitle(form.getTitle());
        todo.setCompleted(form.isCompleted());
        return new TodoResponseDto(todo);
    }

    @Transactional
    public void deleteTodoForUser(Long id, Long userId) {
        Todo todo = findTodoOwnedByOrThrow(id, userId);
        todoRepository.delete(todo);
    }

    @Transactional
    public TodoResponseDto toggleCompleteForUser(Long id, Long userId) {
        Todo todo = findTodoOwnedByOrThrow(id, userId);
        todo.setCompleted(!todo.isCompleted());
        return new TodoResponseDto(todo);
    }

    private Todo findTodoOwnedByOrThrow(Long id, Long userId) {
        Todo todo = findTodoOrThrow(id);
        if (!todo.getUser().getId().equals(userId)) {
            throw new ResourceNotFoundException("할 일을 찾을 수 없습니다. id=" + id);
        }
        return todo;
    }

    public TodoResponseDto getTodo(Long id) {
        return new TodoResponseDto(findTodoOrThrow(id));
    }

    @Transactional
    public TodoResponseDto updateTodo(Long id, TodoRequestDto request) {
        Todo todo = findTodoOrThrow(id);

        if (!todo.getUser().getId().equals(request.getUserId())) {
            User user = findUserOrThrow(request.getUserId());
            todo.setUser(user);
        }

        todo.setTitle(request.getTitle());
        todo.setCompleted(request.isCompleted());
        return new TodoResponseDto(todo);
    }

    @Transactional
    public void deleteTodo(Long id) {
        Todo todo = findTodoOrThrow(id);
        todoRepository.delete(todo);
    }

    private Todo findTodoOrThrow(Long id) {
        return todoRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("할 일을 찾을 수 없습니다. id=" + id));
    }

    private User findUserOrThrow(Long userId) {
        return userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("사용자를 찾을 수 없습니다. id=" + userId));
    }
}
