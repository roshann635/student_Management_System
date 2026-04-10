package service;

import exception.DuplicateStudentException;
import exception.InvalidMarksException;
import model.Student;
import util.FileHandler;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

public class StudentService {
    private List<Student> students;

    public StudentService() {
        this.students = FileHandler.loadStudentsFromFile();
    }

    public void addStudent(Student student) throws InvalidMarksException, DuplicateStudentException {
        if (student.getMarks() < 0 || student.getMarks() > 100) {
            throw new InvalidMarksException("Marks must be between 0 and 100.");
        }
        
        // Lambda expression to check for duplicate ID
        boolean exists = students.stream().anyMatch(s -> s.getId() == student.getId());
        if (exists) {
            throw new DuplicateStudentException("Student with ID " + student.getId() + " already exists.");
        }

        students.add(student);
        // File auto-save will handle persistence, or we could force save here
    }

    public void deleteStudent(int id) {
        // Lambda expression to remove matching ID
        students.removeIf(s -> s.getId() == id);
    }

    public Student searchStudentById(int id) {
        // Optional and Lambda for searching
        return students.stream()
                .filter(s -> s.getId() == id)
                .findFirst()
                .orElse(null);
    }

    public List<Student> getAllStudents() {
        // Return a copy to avoid external modification issues or just sort
        return new ArrayList<>(students);
    }
    
    public List<Student> getStudentsSortedByMarks() {
        // Comparator logic to sort in descending order based on marks
        return students.stream()
                .sorted(Comparator.comparingInt(Student::getMarks).reversed())
                .collect(Collectors.toList());
    }

    public double calculateAverageMarks() {
        if (students.isEmpty()) return 0.0;
        
        return students.stream()
                .mapToInt(Student::getMarks)
                .average()
                .orElse(0.0);
    }

    public Student getTopper() {
        if (students.isEmpty()) return null;
        
        return students.stream()
                .max(Comparator.comparingInt(Student::getMarks))
                .orElse(null);
    }
    
    // Internal method for auto-save thread
    public List<Student> getStudentsForSave() {
        return students;
    }
}
