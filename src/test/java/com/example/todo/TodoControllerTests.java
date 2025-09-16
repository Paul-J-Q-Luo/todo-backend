package com.example.todo;

import com.example.todo.entity.Todo;
import com.example.todo.repository.TodoRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;

import static org.hamcrest.Matchers.not;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
public class TodoControllerTests {
    @Autowired
    private MockMvc mockMvc;
    @Autowired
    private TodoRepository todoRepository;

    @BeforeEach
    void setUp() {
        todoRepository.deleteAll();
    }

    @Test
    void should_response_empty_list_when_index_with_no_any_todo() throws Exception {
        MockHttpServletRequestBuilder request = get("/todos")
                .contentType("application/json");

        mockMvc.perform(request)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$.length()").value(0));
    }

    @Test
    void should_response_one_todo_when_index_with_one_todo() throws Exception {
        Todo todo = new Todo(null, "Buy milk", false);
        todoRepository.save(todo);
        MockHttpServletRequestBuilder request = get("/todos")
                .contentType("application/json");

        mockMvc.perform(request)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].id").exists())
                .andExpect(jsonPath("$[0].text").value("Buy milk"))
                .andExpect(jsonPath("$[0].done").value(false));
    }

    @Test
    void should_response_201_when_create_todo() throws Exception {
        MockHttpServletRequestBuilder request = post("/todos")
                .contentType("application/json").content("{\"text\":\"Buy banana\",\"done\":false}");

        mockMvc.perform(request)
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").exists())
                .andExpect(jsonPath("$.text").value("Buy banana"))
                .andExpect(jsonPath("$.done").value(false));
    }

    @Test
    void should_response_422_when_create_todo_with_empty_text() throws Exception {
        MockHttpServletRequestBuilder request = post("/todos")
                .contentType("application/json").content("{\"text\":\"\",\"done\":false}");

        mockMvc.perform(request)
                .andExpect(status().isUnprocessableEntity());
    }

    @Test
    void should_response_422_when_create_todo_without_text_field() throws Exception {
        MockHttpServletRequestBuilder request = post("/todos")
                .contentType("application/json").content("""
                        { "done": false }
                        """);

        mockMvc.perform(request)
                .andExpect(status().isUnprocessableEntity());
    }

    @Test
    void should_response_201_when_create_todo_with_client_id() throws Exception {
        MockHttpServletRequestBuilder request = post("/todos")
                .contentType("application/json").content("{\"id\":\"client-sent\",\"text\":\"Buy bread\",\"done\":false}");

        mockMvc.perform(request)
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(not("client-sent")))
                .andExpect(jsonPath("$.text").value("Buy bread"))
                .andExpect(jsonPath("$.done").value(false));
    }

    @Test
    void should_response_updated_todo_when_update_todo() throws Exception {
        Todo todo = new Todo(null, "Buy milk", false);
        todo = todoRepository.save(todo);
        MockHttpServletRequestBuilder request = put("/todos/" + todo.getId())
                .contentType("application/json").content("{\"id\":\"" + todo.getId() + "\",\"text\":\"Buy milk and bread\",\"done\":true}");

        mockMvc.perform(request)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(todo.getId()))
                .andExpect(jsonPath("$.text").value("Buy milk and bread"))
                .andExpect(jsonPath("$.done").value(true));
    }

    @Test
    void should_ignore_id_in_body_when_update_todo() throws Exception {
        Todo todoToUpdate = todoRepository.save(new Todo(null, "Original Text 1", false));
        Todo anotherTodo = todoRepository.save(new Todo(null, "Original Text 2", false));
        MockHttpServletRequestBuilder request = put("/todos/" + todoToUpdate.getId())
                .contentType("application/json")
                .content("{\"id\":\"" + anotherTodo.getId() + "\",\"text\":\"Buy snacks\",\"done\":true}");

        mockMvc.perform(request)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(todoToUpdate.getId()))
                .andExpect(jsonPath("$.text").value("Buy snacks"))
                .andExpect(jsonPath("$.done").value(true));
    }

    @Test
    void should_response_404_when_update_todo_id_is_not_exits() throws Exception {
        Todo todo = todoRepository.save(new Todo(null, "Buy milk", false));
        MockHttpServletRequestBuilder request = put("/todos/999")
                .contentType("application/json")
                .content("""
                        { "text": "Buy snacks", "done": true }
                        """);

        mockMvc.perform(request)
                .andExpect(status().isNotFound());
    }

    @Test
    void should_response_422_when_update_todo_with_empty_body() throws Exception {
        Todo todo = todoRepository.save(new Todo(null, "Buy milk", false));
        MockHttpServletRequestBuilder request = put("/todos/" + todo.getId())
                .contentType("application/json").content("""
                        {}
                        """);

        mockMvc.perform(request)
                .andExpect(status().isUnprocessableEntity());
    }

    @Test
    void should_response_204_when_delete_todo() throws Exception {
        Todo todo = todoRepository.save(new Todo(null, "Buy milk", false));
        MockHttpServletRequestBuilder request = delete("/todos/" + todo.getId())
                .contentType("application/json");

        mockMvc.perform(request)
                .andExpect(status().isNoContent());
    }

    @Test
    void should_response_404_when_delete_todo_id_is_not_exits() throws Exception {
        MockHttpServletRequestBuilder request = delete("/todos/999")
                .contentType("application/json");

        mockMvc.perform(request)
                .andExpect(status().isNotFound());
    }

    @Test
    void should_allow_cross_origin_request() throws Exception {
        MockHttpServletRequestBuilder request = options("/todos")
                .header("Origin", "http://localhost:3000")
                .header("Access-Control-Request-Method", "GET", "POST", "PUT", "DELETE")
                .contentType("application/json");

        mockMvc.perform(request)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").doesNotExist())
                .andExpect(header().string("Access-Control-Allow-Origin", "*"))
                .andExpect(header().string("Access-Control-Allow-Methods", "GET,POST,PUT,DELETE,OPTIONS"));
    }
}