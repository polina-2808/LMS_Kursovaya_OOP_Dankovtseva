package com.example.demo.lms.service;

import com.example.demo.lms.entity.relational.Assignment;
import java.util.List;

public interface AssignmentService {
    List<Assignment> getAllAssignments();
    Assignment getAssignmentById(Long id);
    Assignment saveAssignment(Assignment assignment);
    void deleteAssignment(Long id);
}
