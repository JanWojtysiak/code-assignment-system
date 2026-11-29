package io.github.janwojtysiak.code_assignment_system.gradevalue;
import java.util.List;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/grade-values")
class GradeValueController {

    private final GradeValueService service;

    GradeValueController(GradeValueService service) {
        this.service = service;
    }

    @GetMapping
    List<GradeValue> getAll() {
        return service.getAll();
    }
}
