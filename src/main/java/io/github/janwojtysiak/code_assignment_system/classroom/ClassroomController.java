package io.github.janwojtysiak.code_assignment_system.classroom;

import java.net.URI;
import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

@RestController
@RequestMapping("/api/classrooms")
class ClassroomController {

    private final ClassroomService service;

    ClassroomController(ClassroomService service) {
        this.service = service;
    }

    record CreateClassroomRequest(@NotNull Integer courseId, @NotNull @Positive Integer groupNumber) {}

    record UpdateClassroomRequest(@NotNull @Positive Integer groupNumber) {}

    @GetMapping
    List<Classroom> getAll() {
        return service.getAll();
    }

    @GetMapping("/{id}")
    Classroom getById(@PathVariable int id) {
        return service.getById(id);
    }

    @PostMapping
    ResponseEntity<Classroom> create(@Valid @RequestBody CreateClassroomRequest request) {
        Classroom classroom = service.create(request.courseId(), request.groupNumber());
        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(classroom.id())
                .toUri();
        return ResponseEntity.created(location).body(classroom);
    }

    @PutMapping("/{id}")
    Classroom update(@PathVariable int id, @Valid @RequestBody UpdateClassroomRequest request) {
        return service.update(id, request.groupNumber());
    }

    @DeleteMapping("/{id}")
    ResponseEntity<Void> delete(@PathVariable int id) {
        service.delete(id);
        return ResponseEntity.noContent().build();
    }
}
