package io.github.janwojtysiak.code_assignment_system.instructorcourse;

public record InstructorCourse(
        int instructorId,
        String instructorName,
        String instructorSurname,
        String instructorEmail,
        int courseId,
        String courseName) {}
