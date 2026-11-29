package io.github.janwojtysiak.code_assignment_system.person;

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
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

@RestController
@RequestMapping("/api/people")
class PersonController {

    private final PersonService service;

    PersonController(PersonService service) {
        this.service = service;
    }

    private static String blankToNull(String value) {
        return value == null || value.isBlank() ? null : value.trim();
    }

    private static String capitalizeFirst(String s) {
    if (s == null || s.isEmpty()) return s;
    return s.substring(0, 1).toUpperCase() + s.substring(1);
}
    
    record CreatePersonRequest(
            @NotBlank String name,
            @NotBlank String surname,
            @NotBlank @Email String email,
            @NotBlank @Size(min = 8, max = 72) String password, //BHash bierze tylko 78 bit
            @NotBlank String github) {
    }

    record UpdatePersonRequest(
            @NotBlank String name,
            @NotBlank String surname,
            @NotBlank @Email String email,
            @Size(min = 8, max = 72) String password,
            @NotBlank String github) {
    }

    @GetMapping
    List<Person> getAll() {
        return service.getAll();
    }

    @GetMapping("/{id}")
    Person getById(@PathVariable int id) {
        return service.getById(id);
    }

    @PostMapping
    ResponseEntity<Person> create(@Valid @RequestBody CreatePersonRequest request) {
        Person person = service.create(
                capitalizeFirst(request.name().trim()),
                capitalizeFirst(request.surname().trim()),
                request.email().trim().toLowerCase(),
                request.password(),
                blankToNull(request.github()));
        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(person.id())
                .toUri();
        return ResponseEntity.created(location).body(person);
    }

    @PutMapping("/{id}")
    Person update(@PathVariable int id, @Valid @RequestBody UpdatePersonRequest request) {
        return service.update(
                id,
                request.name().trim(),
                request.surname().trim(),
                request.email().trim().toLowerCase(),
                request.password(),
                blankToNull(request.github()));
    }

    @DeleteMapping("/{id}")
    ResponseEntity<Void> delete(@PathVariable int id) {
        service.delete(id);
        return ResponseEntity.noContent().build();
    }
}
