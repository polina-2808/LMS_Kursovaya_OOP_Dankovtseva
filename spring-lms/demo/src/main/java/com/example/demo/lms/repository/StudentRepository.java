package com.example.demo.lms.repository;

import com.example.demo.lms.entity.relational.Student;
import org.springframework.data.jpa.repository.JpaRepository;

public interface StudentRepository extends JpaRepository<Student, Long> {
}
