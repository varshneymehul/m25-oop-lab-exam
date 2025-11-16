# CS F213 OOP Lab Exam 2025-2026 [BITS Pilani]

## Thread-Safe File Operations System

This programming task models a multi-threaded file management system where multiple threads can append and delete lines from a shared file concurrently. You are given a complete starter code with all classes and methods declared. Your job is to implement the methods marked as `Student Task` in code comments.

### Overview

The application simulates a shared file system with the following components:
- **FileManager**: Manages a single file with thread-safe operations
- **AppendThread**: Threads that append data to the file
- **DeleteThread**: Threads that delete lines from the file
- **Thread Synchronization**: Uses `synchronized` blocks to ensure only one thread accesses the file at a time

### Classes

#### FileManager
Main service class that manages file operations. Contains:
- File path for the managed file
- Synchronization lock object for thread coordination
- Methods for appending and deleting lines from the file

#### AppendThread
Thread class for appending data to the file. Multiple append threads can run concurrently, but file operations are synchronized to prevent race conditions.

#### DeleteThread
Thread class for deleting lines from the file. Multiple delete threads can run concurrently, but file operations are synchronized to prevent race conditions.

### Your Tasks

Implement only those methods where we have mentioned `Student Task` in the comments. Do not change method signatures or add new fields. Follow the detailed instructions in the code comments for each task.

There are 5 `Student Task` methods in total:

**1) FileManager.appendToFile(String data)** — Append operation
- Use synchronized block with the lock object to wrap all file operations
- Read all existing lines from the file
  - Use try catch block for file reading
  - This method should work even if the file doesn't exist yet. In this case, the file should be created and contents should be added to it
- Append the new data line to the existing file contents
- Write the entire file contents back to the file
  - Use try catch block for file writing

**2) FileManager.deleteFromFile(String lineToDelete)** — Delete operation
- Use synchronized block with the lock object to wrap all file operations
- Read all existing lines from the file
  - Use try catch block for file reading
  - If the file doesn't exist, return early as there's nothing to delete
- Remove the first occurrence of the line matching lineToDelete from the file contents
- Write the remaining file contents back to the file
  - Use try catch block for file writing

**3) FileManager.displayFileContents()** — Display file contents
- Use synchronized block with the lock object to wrap all file operations
- Read all lines from the file
  - Use try catch block for file reading
  - Print the entire file line by line
- If the file doesn't exist or file is empty, print nothing

**4) AppendThread.run()** — Append thread logic
- Loop through each string in the dataToAppend array and append it to the file using FileManager's appendToFile method

**5) DeleteThread.run()** — Delete thread logic
- Loop through each string in the linesToDelete array and delete it from the file using FileManager's deleteFromFile method

### File Operations Pattern

Both append and delete operations follow a read-modify-write pattern:
1. **Read**: Read entire file contents into memory (List<String>)
2. **Modify**: Modify the list (add or remove lines)
3. **Write**: Write the entire list back to the file

This entire process must be wrapped in a synchronized block to ensure atomicity and prevent race conditions.

### Constraints

- Use only standard Java (no external libraries)
- Do not add new fields or change method/class signatures
- Properly handle thread synchronization using synchronized blocks
- Use try catch blocks for file operations
- Handle IOException appropriately

### How to Run

From the project root:
```
javac FileManager.java
java FileManager
```

You will see methods annotated as `Student Task` left for you to implement. For each such method, follow the descriptions above and the inline comments in code, then run `FileManager` to verify the behavior.

The test will create multiple threads that append and delete from a file concurrently. After all threads complete, the final file contents will be displayed. Verify that:
- No data corruption occurred
- All append operations succeeded
- Delete operations removed the correct lines
- File integrity is maintained

