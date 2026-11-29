package io.github.janwojtysiak.code_assignment_system.person;

import java.util.List;

import org.springframework.dao.DuplicateKeyException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import io.github.janwojtysiak.code_assignment_system.error.ApiErrors.ConflictException;
import io.github.janwojtysiak.code_assignment_system.error.ApiErrors.NotFoundException;

@Service
@Transactional(readOnly = true)
class PersonService {

    private static ConflictException duplicate() {
        return new ConflictException("Email or GitHub login is already in use");
    }

    private final PersonRepository repository;
    private final PasswordEncoder passwordEncoder;

    PersonService(PersonRepository repository, PasswordEncoder passwordEncoder) {
        this.repository = repository;
        this.passwordEncoder = passwordEncoder;
    }

    List<Person> getAll() {
        return repository.findAll();
    }

    Person getById(int id) {
        return repository.findById(id).orElseThrow(() -> new NotFoundException("Person", id));
    }

    @Transactional
    Person create(String name, String surname, String email, String password, String github) {
        int id;
        try {
            id = repository.insert(name, surname, email, passwordEncoder.encode(password), github);
        } catch (DuplicateKeyException e) {
            throw duplicate();
        }
        return getById(id);
    }

    /** A null password keeps the current one. */
    @Transactional
    Person update(int id, String name, String surname, String email, String password, String github) {
        String passwordHash = password == null ? null : passwordEncoder.encode(password);
        boolean updated;
        try {
            updated = repository.update(id, name, surname, email, passwordHash, github);
        } catch (DuplicateKeyException e) {
            throw duplicate();
        }
        if (!updated) {
            throw new NotFoundException("Person", id);
        }
        return getById(id);
    }

    @Transactional
    void delete(int id) {
        if (!repository.softDeleteById(id)) {
            throw new NotFoundException("Person", id);
        }
    }
}
