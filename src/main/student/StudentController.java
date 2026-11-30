package io.github.janwojtysiak.code_assignment_system.student;

import java.net.URI;
import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;

@RestController
@RequestMapping("/api/students")

class StudentController {
    private final StudentService service;

    StudentController(StudentService service) {
        this.service = service;
    }

    @GetMapping
    List<Student> getAll() {
        return service.getAll();
    }

    @GetMapping("/{id}")
    Student getById(@PathVariable int id) {
        return service.getById(id);
    }

    record CreateStudentRequest(@NotNull Integer personId) {}

    @PostMapping
    ResponseEntity<Student> create(@RequestBody @Valid CreateStudentRequest request) {
        Student student = service.create(request.personId());
        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(student.id())
                .toUri();
        return ResponseEntity.created(location).body(student);
    }

    @DeleteMapping("/{id}")
    ResponseEntity<Void> delete(@PathVariable int id) {
        service.delete(id);
        return ResponseEntity.noContent().build();
    }
}