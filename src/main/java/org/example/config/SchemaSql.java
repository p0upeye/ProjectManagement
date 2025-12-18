package org.example.config;

public final class SchemaSql {
    private SchemaSql() {}

    public static final String CREATE_USERS_TABLE = """
            CREATE TABLE IF NOT EXISTS users (
            id SERIAL PRIMARY KEY,
            name VARCHAR(255) NOT NULL)
            """;

    public static final String CREATE_PROJECTS_TABLE = """
            CREATE TABLE IF NOT EXISTS projects (
            id SERIAL PRIMARY KEY,
            name VARCHAR(255) NOT NULL,
            description TEXT,
            start_date DATE NOT NULL,
            end_date DATE NOT NULL)
            """;

    public static final String CREATE_TASKS_TABLE = """
            CREATE TABLE IF NOT EXISTS tasks (
            id SERIAL PRIMARY KEY,
            title VARCHAR(255) NOT NULL,
            description TEXT,
            status VARCHAR(50) NOT NULL DEFAULT 'TODO',
            project_id INTEGER NOT NULL,
            assigned_to INTEGER DEFAULT NULL)
            """;
}
