package com.example.todo.service;

import com.example.todo.entity.Todo;
import com.example.todo.repository.TodoRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
public class TodoService {
    private final TodoRepository todoRepository;

    TodoService(TodoRepository todoRepository) {
        this.todoRepository = todoRepository;
    }

    public List<Todo> index() {
        return todoRepository.findAll();
    }

    public Todo save(Todo todo) {
        if ("".equals(todo.getText())) {
            throw new ResponseStatusException(HttpStatus.UNPROCESSABLE_ENTITY, "Text is required");
        }
        if (todo.getId() != null) {
            todo.setId(null);
        }
        return todoRepository.save(todo);
    }

    public Todo save(String id, Todo todo) {
        if (todoIsEmpty(todo)) {
            throw new ResponseStatusException(HttpStatus.UNPROCESSABLE_ENTITY, "Text or done is required");
        }
        if ("".equals(todo.getText())) {
            throw new ResponseStatusException(HttpStatus.UNPROCESSABLE_ENTITY, "Text is required");
        }
        if (!todoRepository.existsById(id)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Todo not found");
        }
        todo.setId(id);
        return todoRepository.save(todo);
    }

    private boolean todoIsEmpty(Todo todo) {
        if (todo.getText() == null && !todo.isDone()) {
            return true;
        }
        return false;
    }

    public void delete(String id) {
        if (!todoRepository.existsById(id)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Todo not found");
        }
        todoRepository.deleteById(id);
    }
}
