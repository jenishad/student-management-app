package com.example.student_app;

import java.util.List;

import org.springframework.stereotype.Service;

@Service
public class StudentService {

    private final StudentRepository repository;

    public StudentService(StudentRepository repository) {
        this.repository = repository;
    }

    public List<Student> getAllStudents() {
        return repository.findAll();
    }

    public void saveStudent(Student student) {
        repository.save(student);
    }

    public Student getStudentById(Long id) {
        return repository.findById(id).orElseThrow();
    }

    public void deleteStudent(Long id) {
        repository.deleteById(id);
    }
}