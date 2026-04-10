package util;

import model.Student;
import java.io.*;
import java.util.ArrayList;
import java.util.List;

public class FileHandler {
    private static final String FILE_NAME = "students.txt";

    public static void saveStudentsToFile(List<Student> students) {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(FILE_NAME))) {
            for (Student student : students) {
                // Formatting as CSV
                writer.write(student.getId() + "," + student.getName() + "," + student.getMarks());
                writer.newLine();
            }
        } catch (IOException e) {
            System.err.println("Error saving students to file: " + e.getMessage());
        }
    }

    public static List<Student> loadStudentsFromFile() {
        List<Student> students = new ArrayList<>();
        File file = new File(FILE_NAME);
        
        if (!file.exists()) {
            return students; // return empty list if file doesn't exist yet
        }

        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = reader.readLine()) != null) {
                String[] parts = line.split(",");
                if (parts.length == 3) {
                    try {
                        int id = Integer.parseInt(parts[0].trim());
                        String name = parts[1].trim();
                        int marks = Integer.parseInt(parts[2].trim());
                        students.add(new Student(id, name, marks));
                    } catch (NumberFormatException e) {
                        System.err.println("Error parsing student data: " + line);
                    }
                }
            }
        } catch (IOException e) {
            System.err.println("Error loading students from file: " + e.getMessage());
        }
        
        return students;
    }
}
