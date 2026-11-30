package io.github.janwojtysiak.code_assignment_system.student;

import java.util.List;
import java.util.Optional;

import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

@Repository
class StudentRepository {

    private static final String SELECT_STUDENT = """
            SELECT s.id, s.person_id, p.name, p.surname, p.email, p.github
            FROM student s
            JOIN person p ON p.id = s.person_id
            WHERE p.deleted_at IS NULL
            """;

    private final JdbcClient jdbc;

    StudentRepository(JdbcClient jdbc) {
        this.jdbc = jdbc;
    }

    List<Student> findAll() {
    return jdbc.sql(SELECT_STUDENT + " ORDER BY p.surname, p.name")
            .query(Student.class)
            .list();
    }

    Optional<Student> findById(int id) {
        return jdbc.sql(SELECT_STUDENT + " AND s.id = :id")
                .param("id", id)
                .query(Student.class)
                .optional();
    }
    // Add student only if he exists and is not deleted
    Optional<Integer> insert(int personId) {
        return jdbc.sql("""
                INSERT INTO student (person_id)
                SELECT :personId
                WHERE EXISTS (SELECT 1 FROM person WHERE id = :personId AND deleted_at IS NULL)
                RETURNING id
                """)
                .param("personId", personId)
                .query(Integer.class)
                .optional();
    }

        boolean deleteById(int id) {
        int deleted = jdbc.sql("DELETE FROM student WHERE id = :id")
                .param("id", id)
                .update();
        return deleted > 0;
    }
}