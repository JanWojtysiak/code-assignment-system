package io.github.janwojtysiak.code_assignment_system.instructorcourse;

import java.util.List;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import io.github.janwojtysiak.code_assignment_system.error.ApiErrors.BadRequestException;
import io.github.janwojtysiak.code_assignment_system.error.ApiErrors.ConflictException;
import io.github.janwojtysiak.code_assignment_system.error.ApiErrors.NotFoundException;

@Service
@Transactional(readOnly = true)
class InstructorCourseService {

    private final InstructorCourseRepository repository;

    InstructorCourseService(InstructorCourseRepository repository) {
        this.repository = repository;
    }

    List<InstructorCourse> getAll(Integer instructorId, Integer courseId) {
        return repository.findAll(instructorId, courseId);
    }

    InstructorCourse getById(int instructorId, int courseId) {
        return repository.findById(instructorId, courseId)
                .orElseThrow(() -> new NotFoundException(
                        "InstructorCourse (" + instructorId + ", " + courseId + ") not found"));
    }

    @Transactional
    InstructorCourse create(int instructorId, int courseId) {
        boolean inserted;
        try {
            inserted = repository.insert(instructorId, courseId);
        } catch (DuplicateKeyException e) {
            throw new ConflictException(
                    "Instructor " + instructorId + " is already assigned to course " + courseId);
        }
        if (!inserted) {
            throw new BadRequestException(
                    "Instructor " + instructorId + " or course " + courseId + " does not exist");
        }
        return getById(instructorId, courseId);
    }

    @Transactional
    void delete(int instructorId, int courseId) {
        boolean deleted;
        try {
            deleted = repository.deleteById(instructorId, courseId);
        } catch (DataIntegrityViolationException e) {
            throw new ConflictException(
                    "Instructor " + instructorId + " is still assigned to classrooms in course " + courseId);
        }
        if (!deleted) {
            throw new NotFoundException(
                    "InstructorCourse (" + instructorId + ", " + courseId + ") not found");
        }
    }
}
