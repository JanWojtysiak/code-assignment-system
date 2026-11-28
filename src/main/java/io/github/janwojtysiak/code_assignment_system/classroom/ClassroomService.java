package io.github.janwojtysiak.code_assignment_system.classroom;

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
class ClassroomService {

    private static ConflictException duplicateGroupNumber(int groupNumber) {
    return new ConflictException("Group number " + groupNumber + " already exists in this course");
    }
    private final ClassroomRepository repository;

    ClassroomService(ClassroomRepository repository) {
        this.repository = repository;
    }

    List<Classroom> getAll() {
        return repository.findAll();
    }

    Classroom getById(int id) {
        return repository.findById(id).orElseThrow(() -> new NotFoundException("Classroom", id));
    }

    @Transactional
    Classroom create(int courseId, int groupNumber) {
        Optional<Integer> id;
        try {
            id = repository.insert(courseId, groupNumber);
        } catch (DuplicateKeyException e) {
            throw duplicateGroupNumber(groupNumber);
        }
        return getById(id.orElseThrow(() -> new BadRequestException("Course", courseId)));
    }

    @Transactional
    Classroom update(int id, int groupNumber) {
        boolean updated;
        try {
            updated = repository.update(id, groupNumber);
        } catch (DuplicateKeyException e) {
            throw duplicateGroupNumber(groupNumber);
        }
        if (!updated) {
            throw new NotFoundException("Classroom", id);
        }
        return getById(id);
    }

    @Transactional
    void delete(int id) {
        boolean deleted;
        try {
            deleted = repository.deleteById(id);
        } catch (DataIntegrityViolationException e) {
            throw new ConflictException("Classroom", id);
        }
        if (!deleted) {
            throw new NotFoundException("Classroom", id);
        }
    }

}
