package io.github.janwojtysiak.code_assignment_system.student;

import java.util.List;
import java.util.Optional;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import io.github.janwojtysiak.code_assignment_system.error.ApiErrors.BadRequestException;
import io.github.janwojtysiak.code_assignment_system.error.ApiErrors.ConflictException;
import io.github.janwojtysiak.code_assignment_system.error.ApiErrors.NotFoundException;


@Service
@Transactional(readOnly = true)
class StudentService {
    private final StudentRepository repository;
    StudentService(StudentRepository repository) {
        this.repository = repository;
    }

    List<Student> getAll() {
        return repository.findAll();
    }

    Student getById(int id)
    {
        return repository.findById(id)
                .orElseThrow(() -> new NotFoundException("Student", id));
    }
    @Transactional
    Student create(int personId) {
        try {
            return repository.insert(personId)
                    .map(this::getById)
                    .orElseThrow(() -> new BadRequestException("Person", personId));
        } catch (DuplicateKeyException e) {
            throw new ConflictException("Person " + personId + " is already a student");
        }
    }

    @Transactional
    void delete(int id) {
        boolean deleted;
        try {
            deleted = repository.deleteById(id);
        } catch (DataIntegrityViolationException e) {
            throw new ConflictException("Student", id);
        }
        if (!deleted) {
            throw new NotFoundException("Student", id);
        }
    }
}