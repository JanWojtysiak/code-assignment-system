package io.github.janwojtysiak.code_assignment_system.classroom;

import java.util.List;
import java.util.Optional;

import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

@Repository
class ClassroomRepository {

    private static final String SELECT_CLASSROOM = """
            SELECT cl.id, cl.course_id, c.name AS course_name, cl.group_number
            FROM classroom cl
            JOIN course c ON c.id = cl.course_id
            WHERE c.deleted_at IS NULL
            """;

    private final JdbcClient jdbc;

    ClassroomRepository(JdbcClient jdbc) {
        this.jdbc = jdbc;
    }

    List<Classroom> findAll() {
        return jdbc.sql(SELECT_CLASSROOM + " ORDER BY c.name, cl.group_number")
                .query(Classroom.class)
                .list();
    }

    Optional<Classroom> findById(int id) {
        return jdbc.sql(SELECT_CLASSROOM + " AND cl.id = :id")
                .param("id", id)
                .query(Classroom.class)
                .optional();
    }

    Optional<Integer> insert(int courseId, int groupNumber) {
        return jdbc.sql("""
                INSERT INTO classroom (course_id, group_number)
                SELECT :courseId, :groupNumber
                WHERE EXISTS (SELECT 1 FROM course WHERE id = :courseId AND deleted_at IS NULL)
                RETURNING id
                """)
                .param("courseId", courseId)
                .param("groupNumber", groupNumber)
                .query(Integer.class)
                .optional();
    }

    boolean update(int id, int groupNumber) {
        int updated = jdbc.sql("""
                UPDATE classroom
                SET group_number = :groupNumber
                WHERE id = :id
                  AND course_id IN (SELECT id FROM course WHERE deleted_at IS NULL)
                """)
                .param("id", id)
                .param("groupNumber", groupNumber)
                .update();
        return updated > 0;
    }

    boolean deleteById(int id) {
        int deleted = jdbc.sql("""
                DELETE FROM classroom
                WHERE id = :id
                  AND course_id IN (SELECT id FROM course WHERE deleted_at IS NULL)
                """)
                .param("id", id)
                .update();
        return deleted > 0;
    }
}
