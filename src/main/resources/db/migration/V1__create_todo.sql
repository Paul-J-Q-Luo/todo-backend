CREATE TABLE todo
(
    id   VARCHAR(255) NOT NULL,
    text VARCHAR(255) NULL,
    done BOOLEAN      NOT NULL,
    CONSTRAINT pk_todo PRIMARY KEY (id)
);