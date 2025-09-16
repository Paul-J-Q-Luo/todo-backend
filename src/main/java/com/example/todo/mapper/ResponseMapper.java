package com.example.todo.mapper;

import com.example.todo.dto.TodoResponse;
import com.example.todo.entity.Todo;
import org.springframework.beans.BeanUtils;

public class ResponseMapper {
    public static TodoResponse toResponse(Todo todo) {
        TodoResponse todoResponse = new TodoResponse();
        BeanUtils.copyProperties(todo, todoResponse);
        return todoResponse;
    }
}
