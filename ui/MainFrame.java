package ui;

import exception.DuplicateStudentException;
import exception.InvalidMarksException;
import model.Student;
import service.StudentService;
import thread.AutoSaveThread;
import util.FileHandler;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class MainFrame extends JFrame {
    private StudentService studentService;
    private AutoSaveThread autoSaveThread;

    // UI Components
    private JTextField txtId, txtName, txtSearchId;
    private JSpinner spinnerMarks;
    private DefaultTableModel tableModel;
    private JTable studentTable;
    private JLabel lblStats;

    public MainFrame() {
        studentService = new StudentService();
        
        // Start auto-save background thread
        autoSaveThread = new AutoSaveThread(studentService);
        autoSaveThread.start();

        // Setup Main Frame
        setTitle("Student Management System");
        setSize(800, 600);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(10, 10));

        initUI();
        refreshTable();
        
        // Add hook to save on exist just in case
        addWindowListener(new java.awt.event.WindowAdapter() {
            @Override
            public void windowClosing(java.awt.event.WindowEvent windowEvent) {
                FileHandler.saveStudentsToFile(studentService.getStudentsForSave());
            }
        });
    }

    private void initUI() {
        // --- TOP PANEL: Stats and Actions ---
        JPanel topPanel = new JPanel(new BorderLayout());
        topPanel.setBorder(new EmptyBorder(10, 10, 10, 10));

        lblStats = new JLabel("Total: 0 | Average: 0.0 | Topper: None");
        lblStats.setFont(new Font("Arial", Font.BOLD, 14));
        topPanel.add(lblStats, BorderLayout.WEST);

        JPanel searchPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        txtSearchId = new JTextField(10);
        JButton btnSearch = new JButton("Search (ID)");
        JButton btnShowAll = new JButton("Show All");
        JButton btnDelete = new JButton("Delete Sub-ID");
        
        searchPanel.add(new JLabel("ID:"));
        searchPanel.add(txtSearchId);
        searchPanel.add(btnSearch);
        searchPanel.add(btnDelete);
        searchPanel.add(btnShowAll);
        topPanel.add(searchPanel, BorderLayout.EAST);

        add(topPanel, BorderLayout.NORTH);

        // --- CENTER PANEL: Table ---
        String[] columns = {"ID", "Name", "Marks", "Grade"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false; // read-only table
            }
        };
        studentTable = new JTable(tableModel);
        studentTable.setRowHeight(25);
        studentTable.getTableHeader().setFont(new Font("Arial", Font.BOLD, 12));
        
        JScrollPane scrollPane = new JScrollPane(studentTable);
        scrollPane.setBorder(new EmptyBorder(0, 10, 0, 10));
        add(scrollPane, BorderLayout.CENTER);

        // --- BOTTOM PANEL: Add Form ---
        JPanel bottomPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 10));
        bottomPanel.setBorder(new EmptyBorder(10, 10, 10, 10));
        bottomPanel.setBackground(new Color(240, 240, 240));

        bottomPanel.add(new JLabel("ID:"));
        txtId = new JTextField(5);
        bottomPanel.add(txtId);

        bottomPanel.add(new JLabel("Name:"));
        txtName = new JTextField(15);
        bottomPanel.add(txtName);

        bottomPanel.add(new JLabel("Marks:"));
        SpinnerNumberModel model = new SpinnerNumberModel(0, 0, 100, 1);
        spinnerMarks = new JSpinner(model);
        bottomPanel.add(spinnerMarks);

        JButton btnAdd = new JButton("Add Student");
        btnAdd.setBackground(new Color(76, 175, 80));
        btnAdd.setForeground(Color.WHITE);
        bottomPanel.add(btnAdd);

        add(bottomPanel, BorderLayout.SOUTH);

        // --- EVENT LISTENERS ---
        btnAdd.addActionListener(e -> handleAddStudent());
        btnSearch.addActionListener(e -> handleSearchStudent());
        btnShowAll.addActionListener(e -> refreshTable());
        btnDelete.addActionListener(e -> handleDeleteStudent());
    }

    private void handleAddStudent() {
        try {
            int id = Integer.parseInt(txtId.getText().trim());
            String name = txtName.getText().trim();
            int marks = (Integer) spinnerMarks.getValue();

            if (name.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Name cannot be empty.", "Validation Error", JOptionPane.WARNING_MESSAGE);
                return;
            }

            Student student = new Student(id, name, marks);
            studentService.addStudent(student);
            
            // Clear inputs
            txtId.setText("");
            txtName.setText("");
            spinnerMarks.setValue(0);
            
            refreshTable();
            JOptionPane.showMessageDialog(this, "Student added successfully!", "Success", JOptionPane.INFORMATION_MESSAGE);

        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Please enter a valid numeric ID.", "Input Error", JOptionPane.ERROR_MESSAGE);
        } catch (InvalidMarksException | DuplicateStudentException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Input Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void handleSearchStudent() {
        try {
            int id = Integer.parseInt(txtSearchId.getText().trim());
            Student student = studentService.searchStudentById(id);
            
            if (student != null) {
                // Clear table and show only searched student
                tableModel.setRowCount(0);
                addStudentToTable(student);
            } else {
                JOptionPane.showMessageDialog(this, "Student with ID " + id + " not found.", "Not Found", JOptionPane.INFORMATION_MESSAGE);
            }
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Please enter a valid numeric Search ID.", "Input Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void handleDeleteStudent() {
        try {
            int id = Integer.parseInt(txtSearchId.getText().trim());
            Student existing = studentService.searchStudentById(id);
            
            if (existing != null) {
                int confirm = JOptionPane.showConfirmDialog(this, "Are you sure you want to delete " + existing.getName() + "?", "Confirm Delete", JOptionPane.YES_NO_OPTION);
                if (confirm == JOptionPane.YES_OPTION) {
                    studentService.deleteStudent(id);
                    refreshTable();
                    JOptionPane.showMessageDialog(this, "Student deleted successfully.", "Success", JOptionPane.INFORMATION_MESSAGE);
                }
            } else {
                JOptionPane.showMessageDialog(this, "Student with ID " + id + " not found.", "Not Found", JOptionPane.INFORMATION_MESSAGE);
            }
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Please enter a valid numeric ID to delete.", "Input Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void refreshTable() {
        tableModel.setRowCount(0); // clear existing data
        
        // Display students sorted by marks as an optional enhancement included
        List<Student> students = studentService.getStudentsSortedByMarks();
        for (Student s : students) {
            addStudentToTable(s);
        }
        
        updateStats();
    }

    private void addStudentToTable(Student student) {
        Object[] rowData = {
                student.getId(),
                student.getName(),
                student.getMarks(),
                student.getGrade()
        };
        tableModel.addRow(rowData);
    }
    
    private void updateStats() {
        double avg = studentService.calculateAverageMarks();
        Student topper = studentService.getTopper();
        String topperName = (topper != null) ? topper.getName() + " (" + topper.getMarks() + ")" : "None";
        int total = studentService.getAllStudents().size();
        
        lblStats.setText(String.format("Total: %d | Average: %.2f | Topper: %s", total, avg, topperName));
    }
}
