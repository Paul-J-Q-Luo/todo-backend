package com.example.todo.controller;

import com.example.todo.dto.TodoRequest;
import com.example.todo.dto.TodoResponse;
import com.example.todo.entity.Todo;
import com.example.todo.mapper.RequestMapper;
import com.example.todo.mapper.ResponseMapper;
import com.example.todo.service.TodoService;
import org.springframework.http.HttpStatus;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/todos")
class TodoController {
    private final TodoService todoService;

    public TodoController(TodoService todoService) {
        this.todoService = todoService;
    }

    @GetMapping
    public List<Todo> index() {
        return todoService.index();
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public TodoResponse create(@RequestBody @Validated TodoRequest todoRequest) {
        Todo todo = RequestMapper.requestToTodo(todoRequest);
        return ResponseMapper.toResponse(todoService.create(todo));
    }

    @PutMapping("/{id}")
    public TodoResponse update(@PathVariable String id, @RequestBody @Validated TodoRequest todoRequest) {
        Todo todo = RequestMapper.requestToTodo(todoRequest);
        return ResponseMapper.toResponse(todoService.update(id, todo));
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable String id) {
        todoService.delete(id);
    }
}
