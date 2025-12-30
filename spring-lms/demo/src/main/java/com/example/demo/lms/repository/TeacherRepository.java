package com.example.demo.lms.repository;

import com.example.demo.lms.entity.relational.Teacher;
import org.springframework.data.jpa.repository.JpaRepository;

public interface TeacherRepository extends JpaRepository<Teacher, Long> {
}