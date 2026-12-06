package com.zavarykin.spring_ai.task;

import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public class DeveloperTaskRepository {

    private final JdbcClient jdbcClient;

    public DeveloperTaskRepository(JdbcClient jdbcClient) {
        this.jdbcClient = jdbcClient;
    }

    public List<DeveloperTask> findByStatus(String status) {
        return jdbcClient.sql("""
                SELECT id, title, description, status
                FROM lab_tasks.developer_tasks
                WHERE status = :status
                ORDER BY id
                LIMIT 20
                """)
                .param("status", status)
                .query((rs, rowNum) -> new DeveloperTask(
                        rs.getLong("id"),
                        rs.getString("title"),
                        rs.getString("description"),
                        rs.getString("status")
                ))
                .list();
    }

    public DeveloperTask create(String title, String description) {
        return jdbcClient.sql("""
                INSERT INTO lab_tasks.developer_tasks (title, description, status)
                VALUES (:title, :description, 'TODO')
                RETURNING id, title, description, status
                """)
                .param("title", title)
                .param("description", description)
                .query(DeveloperTask.class)
                .single();
    }

    public Optional<DeveloperTask> updateStatus(long id, String status) {
        return jdbcClient.sql("""
                UPDATE lab_tasks.developer_tasks
                SET status = :status
                WHERE id = :id
                RETURNING id, title, description, status
                """)
                .param("id", id)
                .param("status", status)
                .query(DeveloperTask.class)
                .optional();
    }

    public Optional<DeveloperTask> findById(long id) {
        return jdbcClient.sql("""
                SELECT id, title, description, status
                FROM lab_tasks.developer_tasks
                WHERE id = :id
                """)
                .param("id", id)
                .query(DeveloperTask.class)
                .optional();
    }

    public boolean deleteById(long id) {
        return jdbcClient.sql("""
                DELETE FROM lab_tasks.developer_tasks
                WHERE id = :id
                """)
                .param("id", id)
                .update() == 1;
    }
}

