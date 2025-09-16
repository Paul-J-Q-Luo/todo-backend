package com.example.todo.mapper;

import com.example.todo.dto.TodoRequest;
import com.example.todo.entity.Todo;
import org.springframework.beans.BeanUtils;

public class RequestMapper {
    public static Todo requestToTodo(TodoRequest todoRequest) {
        Todo todo = new Todo();
        BeanUtils.copyProperties(todoRequest, todo);
        return todo;
    }
}
