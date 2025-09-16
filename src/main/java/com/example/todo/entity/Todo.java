package com.example.todo.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.PrePersist;
import lombok.Data;

import java.util.UUID;

@Entity
@Data
public class Todo {
    @Id
    private String id;
    private String text;
    private boolean done;

    public Todo() {
    }

    public Todo(String id, String text, boolean done) {
        this.id = id;
        this.text = text;
        this.done = done;
    }

    @PrePersist
    public void prePersist() {
        if (this.id == null) {
            this.id = UUID.randomUUID().toString();
        }
    }
}
