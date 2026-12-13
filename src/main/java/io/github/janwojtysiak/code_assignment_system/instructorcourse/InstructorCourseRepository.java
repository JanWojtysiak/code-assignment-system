package io.github.janwojtysiak.code_assignment_system.instructorcourse;

import java.util.List;
import java.util.Optional;

import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

@Repository
class InstructorCourseRepository {

    private static final String SELECT_INSTRUCTOR_COURSE = """
            SELECT ic.instructor_id,
                   p.name AS instructor_name,
                   p.surname AS instructor_surname,
                   p.email AS instructor_email,
                   ic.course_id,
                   c.name AS course_name
            FROM instructor_course ic
            JOIN instructor i ON i.id = ic.instructor_id
            JOIN person p ON p.id = i.person_id
            JOIN course c ON c.id = ic.course_id
            WHERE p.deleted_at IS NULL
              AND c.deleted_at IS NULL
            """;

    private final JdbcClient jdbc;

    InstructorCourseRepository(JdbcClient jdbc) {
        this.jdbc = jdbc;
    }

    List<InstructorCourse> findAll(Integer instructorId, Integer courseId) {
        StringBuilder sql = new StringBuilder(SELECT_INSTRUCTOR_COURSE);
        if (instructorId != null) {
            sql.append(" AND ic.instructor_id = :instructorId");
        }
        if (courseId != null) {
            sql.append(" AND ic.course_id = :courseId");
        }
        sql.append(" ORDER BY c.name, p.surname, p.name");

        var spec = jdbc.sql(sql.toString());
        if (instructorId != null) {
            spec = spec.param("instructorId", instructorId);
        }
        if (courseId != null) {
            spec = spec.param("courseId", courseId);
        }
        return spec.query(InstructorCourse.class).list();
    }

    Optional<InstructorCourse> findById(int instructorId, int courseId) {
        return jdbc.sql(SELECT_INSTRUCTOR_COURSE
                + " AND ic.instructor_id = :instructorId AND ic.course_id = :courseId")
                .param("instructorId", instructorId)
                .param("courseId", courseId)
                .query(InstructorCourse.class)
                .optional();
    }

    boolean insert(int instructorId, int courseId) {
        int inserted = jdbc.sql("""
                INSERT INTO instructor_course (instructor_id, course_id)
                SELECT :instructorId, :courseId
                WHERE EXISTS (
                    SELECT 1
                    FROM instructor i
                    JOIN person p ON p.id = i.person_id
                    WHERE i.id = :instructorId AND p.deleted_at IS NULL
                )
                  AND EXISTS (
                    SELECT 1
                    FROM course
                    WHERE id = :courseId AND deleted_at IS NULL
                )
                """)
                .param("instructorId", instructorId)
                .param("courseId", courseId)
                .update();
        return inserted > 0;
    }

    boolean deleteById(int instructorId, int courseId) {
        int deleted = jdbc.sql("""
                DELETE FROM instructor_course
                WHERE instructor_id = :instructorId AND course_id = :courseId
                """)
                .param("instructorId", instructorId)
                .param("courseId", courseId)
                .update();
        return deleted > 0;
    }
}
