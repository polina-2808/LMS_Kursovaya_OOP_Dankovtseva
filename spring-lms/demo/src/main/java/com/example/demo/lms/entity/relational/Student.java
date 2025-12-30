package com.example.demo.lms.entity.relational;

import jakarta.persistence.*;
import java.time.LocalDate;
// Сущность "Студент" для отображения на таблицу БД
@Entity
@Table(name = "students")// Указывает имя таблицы в БД
public class Student {
    @Id//первичный ключ
    @GeneratedValue(strategy = GenerationType.IDENTITY)// Автоинкремент в БД
    private Long id;

    private String firstName;
    private String lastName;
    private String email;
    private String phoneNumber;
    private String patronymic;
    private LocalDate dateOfBirth;
    private LocalDate enrollmentDate;

    public Student() {}// Конструктор по умолчанию
//геттеры и сеттеры
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getFirstName() { return firstName; }
    public void setFirstName(String firstName) { this.firstName = firstName; }

    public String getLastName() { return lastName; }
    public void setLastName(String lastName) { this.lastName = lastName; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getPhoneNumber() { return phoneNumber; }
    public void setPhoneNumber(String phoneNumber) { this.phoneNumber = phoneNumber; }

    public String getPatronymic() { return patronymic; }
    public void setPatronymic(String patronymic) { this.patronymic = patronymic; }

    public LocalDate getDateOfBirth() { return dateOfBirth; }
    public void setDateOfBirth(LocalDate dateOfBirth) { this.dateOfBirth = dateOfBirth; }

    public LocalDate getEnrollmentDate() { return enrollmentDate; }
    public void setEnrollmentDate(LocalDate enrollmentDate) { this.enrollmentDate = enrollmentDate; }
}
