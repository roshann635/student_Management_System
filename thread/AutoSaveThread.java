package thread;

import service.StudentService;
import util.FileHandler;

public class AutoSaveThread extends Thread {
    private StudentService studentService;
    private volatile boolean running = true;

    public AutoSaveThread(StudentService studentService) {
        this.studentService = studentService;
        // Allows the JVM to exit when the main window is closed
        setDaemon(true); 
    }

    @Override
    public void run() {
        while (running) {
            try {
                // Save periodically every 10 seconds
                Thread.sleep(10000);
                
                System.out.println("[AutoSave] Saving student data to file...");
                FileHandler.saveStudentsToFile(studentService.getStudentsForSave());
                System.out.println("[AutoSave] Save complete.");
                
            } catch (InterruptedException e) {
                System.out.println("AutoSaveThread interrupted.");
                running = false;
            }
        }
    }
    
    public void stopThread() {
        running = false;
        interrupt();
    }
}
