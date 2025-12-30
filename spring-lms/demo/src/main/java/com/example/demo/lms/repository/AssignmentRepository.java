package com.example.demo.lms.repository;

import com.example.demo.lms.entity.relational.Assignment;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AssignmentRepository extends JpaRepository<Assignment, Long> {
}
