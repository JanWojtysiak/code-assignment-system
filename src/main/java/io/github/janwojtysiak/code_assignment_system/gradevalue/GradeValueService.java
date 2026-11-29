package io.github.janwojtysiak.code_assignment_system.gradevalue;
import java.util.List;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
@Service
@Transactional(readOnly = true)
class GradeValueService {

    private final JdbcClient jdbc;

    GradeValueService(JdbcClient jdbc) {
        this.jdbc = jdbc;
    }

    List<GradeValue> getAll() {
        return jdbc.sql("SELECT id, value, name FROM grade_value ORDER BY value")
                .query(GradeValue.class)
                .list();
    }
}
