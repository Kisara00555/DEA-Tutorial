package com.nsbm.service;

import com.nsbm.dto.StudentDTO;
import com.nsbm.entity.Student;
import com.nsbm.repository.StudentRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Service
@RequiredArgsConstructor
@Transactional
public class StudentService {

    private final StudentRepository studentRepository;

    /**
     * Get all students with pagination and sorting
     */
    public Page<Student> getAllStudents(Pageable pageable) {
        return studentRepository.findAll(pageable);
    }

    /**
     * Get student by ID
     */
    public Optional<Student> getStudentById(Long id) {
        return studentRepository.findById(id);
    }

    /**
     * Get student by email
     */
    public Optional<Student> getStudentByEmail(String email) {
        return studentRepository.findByEmail(email);
    }

    /**
     * Search students by name with pagination
     */
    public Page<Student> searchByName(String name, Pageable pageable) {
        return studentRepository.findByNameContainingIgnoreCase(name, pageable);
    }

    /**
     * Get students by batch with pagination
     */
    public Page<Student> getStudentsByBatch(String batch, Pageable pageable) {
        return studentRepository.findByBatch(batch, pageable);
    }

    /**
     * Get students with minimum GPA
     */
    public Page<Student> getStudentsByMinGpa(Double minGpa, Pageable pageable) {
        return studentRepository.findByMinimumGpa(minGpa, pageable);
    }

    /**
     * Create new student
     */
    public Student createStudent(StudentDTO studentDTO) {
        // Check if email already exists
        if (studentRepository.findByEmail(studentDTO.getEmail()).isPresent()) {
            throw new IllegalArgumentException("Email already exists");
        }

        Student student = Student.builder()
                .name(studentDTO.getName())
                .email(studentDTO.getEmail())
                .batch(studentDTO.getBatch())
                .gpa(studentDTO.getGpa())
                .build();

        return studentRepository.save(student);
    }

    /**
     * Update existing student
     */
    public Student updateStudent(Long id, StudentDTO studentDTO) {
        Student student = studentRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Student not found"));

        // Check if new email is unique (if different from current)
        if (!student.getEmail().equals(studentDTO.getEmail()) &&
                studentRepository.findByEmail(studentDTO.getEmail()).isPresent()) {
            throw new IllegalArgumentException("Email already exists");
        }

        student.setName(studentDTO.getName());
        student.setEmail(studentDTO.getEmail());
        student.setBatch(studentDTO.getBatch());
        student.setGpa(studentDTO.getGpa());

        return studentRepository.save(student);
    }

    /**
     * Delete student by ID
     */
    public void deleteStudent(Long id) {
        if (!studentRepository.existsById(id)) {
            throw new IllegalArgumentException("Student not found");
        }
        studentRepository.deleteById(id);
    }
}
