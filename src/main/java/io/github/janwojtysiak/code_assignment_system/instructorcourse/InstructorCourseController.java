package io.github.janwojtysiak.code_assignment_system.instructorcourse;

import java.net.URI;
import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;

@RestController
@RequestMapping("/api/instructor-courses")
class InstructorCourseController {

    private final InstructorCourseService service;

    InstructorCourseController(InstructorCourseService service) {
        this.service = service;
    }

    record CreateInstructorCourseRequest(@NotNull Integer instructorId, @NotNull Integer courseId) {}

    @GetMapping
    List<InstructorCourse> getAll(
            @RequestParam(required = false) Integer instructorId,
            @RequestParam(required = false) Integer courseId) {
        return service.getAll(instructorId, courseId);
    }

    @GetMapping("/{instructorId}/{courseId}")
    InstructorCourse getById(@PathVariable int instructorId, @PathVariable int courseId) {
        return service.getById(instructorId, courseId);
    }

    @PostMapping
    ResponseEntity<InstructorCourse> create(@Valid @RequestBody CreateInstructorCourseRequest request) {
        InstructorCourse instructorCourse = service.create(request.instructorId(), request.courseId());
        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{instructorId}/{courseId}")
                .buildAndExpand(instructorCourse.instructorId(), instructorCourse.courseId())
                .toUri();
        return ResponseEntity.created(location).body(instructorCourse);
    }

    @DeleteMapping("/{instructorId}/{courseId}")
    ResponseEntity<Void> delete(@PathVariable int instructorId, @PathVariable int courseId) {
        service.delete(instructorId, courseId);
        return ResponseEntity.noContent().build();
    }
}
