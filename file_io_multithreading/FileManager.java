/**
 * PLEASE DO NOT FORGET TO FILL IN THE FOLLOWING FIELDS:
 * Name:
 * ID Number:
 * Lab Number:
 * System Number:
*/
import java.io.FileInputStream;
import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;
import java.io.*;

public class FileManager {
  private final String filePath;
  private final Object lock;  // Synchronization lock for file operations

  public FileManager(String filePath) {
    this.filePath = filePath;
    this.lock = new Object();
  }

  public String getFilePath() { return filePath; }
  public Object getLock() { return lock; }

  /**
   * Student Task 1: Implement appendToFile method
   * 
   * This method appends a new line to the file in a thread-safe manner.
   * - Use synchronized block with the lock object to wrap all file operations
   * - Within the synchronized block, do the following:
   *   - Read all existing lines from the file.
   *     - Use try catch block for file reading
   *     - This method should work even if the file doesn't exist yet. In this case, the file should be created and contents should be added to it.
   *   - Append the new data line to the existing file contents.
   *   - Write the entire file contents back to the file.
   *    - Use try catch block for file writing
   * Expected Time for completion: 12 minutes
   * [Total 12 marks]
   * 3 marks for successful compilation of this method (awarded only if the method is correctly implemented - logically)
   * 2 marks for correct synchronized block usage [Test Case 2.1]
   * 3 marks for correct file reading logic [Test Case 2.2]
   * 4 marks for correct append operation and file writing logic [Test Case 2.3]
   */
  public void appendToFile(String data) {
    // Student implementation
    synchronized (lock) {
      List<String> lines = new ArrayList<>();
      
      // Read existing file contents
      try (Scanner scanner = new Scanner(new FileInputStream(filePath))) {
        while (scanner.hasNextLine()) {
          lines.add(scanner.nextLine());
        }
      } catch (IOException e) {
        // File doesn't exist yet or error reading - start with empty list
        // FileWriter will create the file if it doesn't exist
      }
      
      // Append new data
      lines.add(data);
      
      // Write all lines back to file
      try (PrintWriter writer = new PrintWriter(new FileWriter(filePath))) {
        for (String line : lines) {
          writer.println(line);
        }
      } catch (IOException e) {
        System.out.println("Error writing to file: " + e.getMessage());
      }
    }
  }

  /**
   * Student Task 2: Implement deleteFromFile method
   * 
   * This method deletes the first occurrence of a line matching the given string from the file in a thread-safe manner.
   * - Use synchronized block with the lock object to wrap all file operations
   * - Within the synchronized block, do the following:
   *   - Read all existing lines from the file
   *     - Use try catch block for file reading
   *     - If the file doesn't exist, return early as there's nothing to delete
   *   - Remove the first occurrence of the line matching lineToDelete from the file contents.
   *   - Write the remaining file contents back to the file.
   *     - Use try catch block for file writing
   * Expected Time for completion: 12 minutes
   * [Total 12 marks]
   * 3 marks for successful compilation of this method (awarded only if the method is correctly implemented - logically)
   * 2 marks for correct synchronized block usage [Test Case 3.1]
   * 3 marks for correct file reading logic [Test Case 3.2]
   * 4 marks for correct delete operation (removing matching line) and file writing logic [Test Case 3.3]
   */
  public void deleteFromFile(String lineToDelete) {
    // Student implementation
    synchronized (lock) {
      List<String> lines = new ArrayList<>();
      
      // Read existing file contents
      try (Scanner scanner = new Scanner(new FileInputStream(filePath))) {
        while (scanner.hasNextLine()) {
          lines.add(scanner.nextLine());
        }
      } catch (IOException e) {
        // File doesn't exist yet or error reading - nothing to delete, so return early
        return;
      }
      
      // Remove the first occurrence of the matching line
      lines.remove(lineToDelete);
      
      // Write all remaining lines back to file
      try (PrintWriter writer = new PrintWriter(new FileWriter(filePath))) {
        for (String line : lines) {
          writer.println(line);
        }
      } catch (IOException e) {
        System.out.println("Error writing to file: " + e.getMessage());
      }
    }
  }

  /**
   * Student Task 3: Implement displayFileContents method
   * 
   * This method displays the contents of the file in a thread-safe manner.
   * - Use synchronized block with the lock object to wrap all file operations
   * - Within the synchronized block, do the following:
   *   - Read all lines from the file
   *     - Use try catch block for file reading
   *     - Print the entire file line by line
   * - If the file doesn't exist or file is empty, print nothing
   * 
   * Expected Time for completion: 6 minutes
   * [Total 6 marks]
   * 3 marks for successful compilation of this method (awarded only if the method is correctly implemented - logically)
   * 3 marks for correct file reading and display logic [Test Case 4.1]
   */
  public void displayFileContents() {
    // Student implementation
    synchronized (lock) {
      try (Scanner scanner = new Scanner(new FileInputStream(filePath))) {
        while (scanner.hasNextLine()) {
          String line = scanner.nextLine();
          System.out.println(line);
        }
      } catch (IOException e) {
        // File doesn't exist or error reading - treat as empty
      }
    }
  }

  // ===== Thread Classes =====

  public static class AppendThread implements Runnable {
    private final FileManager fileManager;
    private final String threadId;
    private final String[] dataToAppend;

    public AppendThread(FileManager fileManager, String threadId, String[] dataToAppend) {
      this.fileManager = fileManager;
      this.threadId = threadId;
      this.dataToAppend = dataToAppend;
    }

    /**
     * Student Task 4: Implement append thread logic
     * 
     * This method implements the run() method for a thread that appends data to the file.
     * - Loop through each string in the dataToAppend array and append it to the file using FileManager's appendToFile method.
     * 
     * Expected Time for completion: 5 minutes
     * [Total 5 marks]
     * 2 marks for successful compilation of this method (awarded only if the method is correctly implemented - logically)
     * 3 marks for correct loop and appendToFile() calls [Test Case 5.1]
     */
    public void run() {
      // Student implementation
      for (String data : dataToAppend) {
        fileManager.appendToFile(data);
      }
    }
  }

  public static class DeleteThread implements Runnable {
    private final FileManager fileManager;
    private final String threadId;
    private final String[] linesToDelete;

    public DeleteThread(FileManager fileManager, String threadId, String[] linesToDelete) {
      this.fileManager = fileManager;
      this.threadId = threadId;
      this.linesToDelete = linesToDelete;
    }

    /**
     * Student Task 5: Implement delete thread logic
     * 
     * This method implements the run() method for a thread that deletes lines from the file.
     * - Loop through each string in the linesToDelete array and delete it from the file using FileManager's deleteFromFile method.
     * 
     * Expected Time for completion: 5 minutes
     * [Total 5 marks]
     * 2 marks for successful compilation of this method (awarded only if the method is correctly implemented - logically)
     * 3 marks for correct loop and deleteFromFile() calls [Test Case 6.1]
     */
    public void run() {
      // Student implementation
      for (String line : linesToDelete) {
        fileManager.deleteFromFile(line);
      }
    }
  }

  // ===== Driver class for testing =====
  public static void main(String[] args) {
    String testFilePath = "test_file.txt";

    FileManager fileManager = new FileManager(testFilePath);

    System.out.println("=== Starting Thread-Safe File Operations Test ===\n");

    // Create append threads
    System.out.println("[Main] Creating append threads...");
    Thread appendThread1 = new Thread(new AppendThread(fileManager, "A1", 
        new String[]{"Entry 1", "Entry 2", "Entry 3"}));
    Thread appendThread2 = new Thread(new AppendThread(fileManager, "A2", 
        new String[]{"Entry 4", "Entry 5", "Entry 6"}));
    Thread appendThread3 = new Thread(new AppendThread(fileManager, "A3", 
        new String[]{"Entry 7", "Entry 8"}));

    // Create delete threads
    System.out.println("[Main] Creating delete threads...");
    Thread deleteThread1 = new Thread(new DeleteThread(fileManager, "D1", 
        new String[]{"Entry 2", "Entry 5"}));
    Thread deleteThread2 = new Thread(new DeleteThread(fileManager, "D2", 
        new String[]{"Entry 1"}));

    // Start all threads
    System.out.println("[Main] Starting all threads...\n");
    appendThread1.start();
    appendThread2.start();
    appendThread3.start();
    
    // Small delay before starting delete threads
    try {
      Thread.sleep(200);
    } catch (InterruptedException e) {
      e.printStackTrace();
    }
    
    deleteThread1.start();
    deleteThread2.start();

    // Wait for all threads to complete
    System.out.println("[Main] Waiting for all threads to complete...");
    try {
      appendThread1.join();
      appendThread2.join();
      appendThread3.join();
      deleteThread1.join();
      deleteThread2.join();
    } catch (InterruptedException e) {
      e.printStackTrace();
    }
    System.out.println("[Main] All threads completed\n");

    // Display final file contents
    fileManager.displayFileContents();

    System.out.println("=== Test Completed ===");
  }
}

