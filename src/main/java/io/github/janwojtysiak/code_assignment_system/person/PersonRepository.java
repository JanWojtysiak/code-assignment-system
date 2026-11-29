package io.github.janwojtysiak.code_assignment_system.person;

import java.util.List;
import java.util.Optional;

import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

@Repository
class PersonRepository {

    private static final String SELECT_PERSON = """
            SELECT id, name, surname, email, github
            FROM person
            WHERE deleted_at IS NULL
            """;

    private final JdbcClient jdbc;

    PersonRepository(JdbcClient jdbc) {
        this.jdbc = jdbc;
    }

    List<Person> findAlBySurname() {
        return jdbc.sql(SELECT_PERSON + " ORDER BY surname, name")
                .query(Person.class)
                .list();
    }

    List<Person> findAlByName() {
    return jdbc.sql(SELECT_PERSON + " ORDER BY name, surname")
            .query(Person.class)
            .list();
    }

    Optional<Person> findById(int id) {
        return jdbc.sql(SELECT_PERSON + " AND id = :id")
                .param("id", id)
                .query(Person.class)
                .optional();
    }

    int insert(String name, String surname, String email, String passwordHash, String github) {
        return jdbc.sql("""
                INSERT INTO person (name, surname, email, password, github)
                VALUES (:name, :surname, :email, :password, :github)
                RETURNING id
                """)
                .param("name", name)
                .param("surname", surname)
                .param("email", email)
                .param("password", passwordHash)
                .param("github", github)
                .query(Integer.class)
                .single();
    }

    boolean update(int id, String name, String surname, String email, String passwordHash, String github) {
        int updated = jdbc.sql("""
                UPDATE person
                SET name = :name,
                    surname = :surname,
                    email = :email,
                    password = COALESCE(:password, password),
                    github = :github
                WHERE id = :id AND deleted_at IS NULL
                """)
                .param("id", id)
                .param("name", name)
                .param("surname", surname)
                .param("email", email)
                .param("password", passwordHash)
                .param("github", github)
                .update();
        return updated > 0;
    }

    boolean softDeleteById(int id) {
        int deleted = jdbc.sql("""
                UPDATE person
                SET deleted_at = now()
                WHERE id = :id AND deleted_at IS NULL
                """)
                .param("id", id)
                .update();
        return deleted > 0;
    }
}
