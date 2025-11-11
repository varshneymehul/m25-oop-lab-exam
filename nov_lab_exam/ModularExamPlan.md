# Modular Multi-Threading Exam Plan: Movie Theater Booking System

## Overview
This exam tests students' understanding of both **Object-Oriented Programming** and **Java Multi-Threading** concepts. Students will implement helper methods for booking operations and thread run() methods that call these helpers, creating a modular design.

## Exam Structure

### Basic Information
- **Max Marks**: 75-80 marks
- **Max Time**: 90 minutes
- **Closed Book Test**
- **Single Java file**: `TheaterBookingService.java`
- **Problem Description**: `ProblemDescription.md`

## Domain: Movie Theater Booking System

### Core Concepts
- **Theater**: Has a fixed number of seats (e.g., 100 seats numbered 1-100)
- **Seats**: Can be in states: AVAILABLE, BOOKED, CANCELLED
- **Students**: Request bookings and cancel seats
- **BookingAgents**: Process and approve pending booking requests
- **Multiple Threads**: Concurrent booking/cancellation by students, concurrent approval by agents
- **Synchronization**: Prevent race conditions, ensure thread-safe operations

### Domain Constraints
- Total seats: Fixed number (e.g., 100 seats numbered 1-100)
- Seat states: AVAILABLE → BOOKED (after approval) → CANCELLED (if cancelled)
- Booking workflow: Request → Pending → Approved/Rejected
- Multiple students can request simultaneously
- Multiple booking agents can approve simultaneously
- No double-booking: A seat can only be booked by one student
- Cancellation: Only booked seats can be cancelled by the owner

## Class Structure

### Classes Provided (Students don't implement structure, only getters/setters if needed)

#### 1. Student Class
```java
class Student {
    private String studentId;
    private String name;
    // Constructor, getters, setters provided
}
```

#### 2. Seat Class
```java
class Seat {
    private int seatNumber;
    private SeatStatus status;
    private Student bookedBy;  // null if AVAILABLE
    // Constructor, getters, setters provided
}
```

#### 3. SeatStatus Enum
```java
enum SeatStatus {
    AVAILABLE, BOOKED, CANCELLED
}
```

#### 4. BookingRequest Class
```java
class BookingRequest {
    private int seatNumber;
    private Student student;
    private RequestStatus status;  // PENDING, APPROVED, REJECTED
    private long timestamp;
    // Constructor, getters, setters provided
}
```

#### 5. RequestStatus Enum
```java
enum RequestStatus {
    PENDING, APPROVED, REJECTED
}
```

#### 6. TheaterBookingService Class (Main Class)
- Contains data structures
- Contains helper methods (students implement)
- Contains thread classes (students implement run() methods)

## Data Structures in TheaterBookingService

### Provided (Students don't initialize, but use)
- `List<Seat> seats` - All seats in the theater
- `Queue<BookingRequest> pendingRequests` - Queue of pending booking requests
- `Map<Integer, Seat> seatMap` - Quick lookup: seatNumber -> Seat object
- `Object lock` - Synchronization lock object for wait/notify

## Student Tasks Breakdown

### Part A: Helper Methods (OOP - Business Logic)
Students implement helper methods that manage the booking system state. These methods are NOT synchronized - synchronization is handled in the run() methods that call them.

#### Task 1: requestBooking(int seatNumber, Student student)
- **Purpose**: Add a booking request to the pending queue
- **Requirements**:
  - Validate seat number exists
  - Create BookingRequest with PENDING status
  - Add to pendingRequests queue
  - Return boolean: true if request added successfully, false otherwise
- **Synchronization**: Method is NOT synchronized (synchronization handled in calling run() method)
- **Marks**: 8 marks
- **Time**: 10 minutes

#### Task 2: cancelBooking(int seatNumber, Student student)
- **Purpose**: Cancel a booked seat (only if booked by the requesting student)
- **Requirements**:
  - Validate seat number exists
  - Check if seat is BOOKED
  - Verify student owns the booking
  - Update seat status to CANCELLED
  - Clear bookedBy field
  - Notify waiting threads (notifyAll() on lock object)
  - Return boolean: true if cancelled, false otherwise
- **Synchronization**: Method is NOT synchronized (synchronization handled in calling run() method)
- **Note**: notifyAll() must be called on the lock object, so this method should be called from within a synchronized(lock) block
- **Marks**: 10 marks
- **Time**: 12 minutes

#### Task 3: getSeatAvailability(int seatNumber)
- **Purpose**: Check if a seat is available for booking
- **Requirements**:
  - Validate seat number exists
  - Return SeatStatus of the seat
  - Return null if seat doesn't exist
- **Synchronization**: Method is NOT synchronized (synchronization handled in calling run() method)
- **Marks**: 6 marks
- **Time**: 7 minutes

#### Task 4: approveBooking(int seatNumber)
- **Purpose**: Approve a pending booking request for a seat
- **Requirements**:
  - Find the request in pendingRequests queue
  - Check if seat is AVAILABLE
  - Update seat status to BOOKED
  - Set seat's bookedBy field
  - Update request status to APPROVED
  - Notify waiting threads (notifyAll() on lock object)
  - Return boolean: true if approved, false otherwise
- **Synchronization**: Method is NOT synchronized (synchronization handled in calling run() method)
- **Note**: notifyAll() must be called on the lock object, so this method should be called from within a synchronized(lock) block
- **Marks**: 12 marks
- **Time**: 15 minutes

#### Task 5: rejectBooking(int seatNumber)
- **Purpose**: Reject a pending booking request
- **Requirements**:
  - Find the request in pendingRequests queue
  - Update request status to REJECTED
  - Notify waiting threads (notifyAll() on lock object)
  - Return boolean: true if rejected, false otherwise
- **Synchronization**: Method is NOT synchronized (synchronization handled in calling run() method)
- **Note**: notifyAll() must be called on the lock object, so this method should be called from within a synchronized(lock) block
- **Marks**: 6 marks
- **Time**: 7 minutes

### Part B: Thread run() Methods (Multi-Threading)
Students implement run() methods that use synchronized blocks to wrap helper method calls and handle thread coordination with wait/notify.

#### Task 6: StudentBookingThread.run()
- **Purpose**: Student thread requesting a seat booking
- **Requirements**:
  - Use synchronized(lock) block to wrap all operations
  - Call requestBooking() helper method (within synchronized block)
  - Wait for approval (wait() on lock)
  - Check request status periodically in a loop
  - Handle InterruptedException
  - Print booking result when notified
- **Concepts**: synchronized block, wait(), exception handling, proper synchronization scope
- **Marks**: 12 marks
- **Time**: 15 minutes

#### Task 7: StudentCancellationThread.run()
- **Purpose**: Student thread cancelling a booked seat
- **Requirements**:
  - Use synchronized(lock) block to wrap operations
  - Call cancelBooking() helper method (within synchronized block)
  - Print cancellation result
- **Concepts**: synchronized block, proper synchronization scope
- **Marks**: 6 marks
- **Time**: 7 minutes

#### Task 8: BookingAgentThread.run()
- **Purpose**: Booking agent thread processing pending requests
- **Requirements**:
  - Loop while there are pending requests or thread should continue
  - Use synchronized(lock) block to wrap all operations
  - Wait if no pending requests (wait() on lock)
  - Process requests from queue
  - Call approveBooking() or rejectBooking() based on availability (within synchronized block)
  - Handle InterruptedException
- **Concepts**: synchronized block, wait(), notifyAll(), producer-consumer pattern, proper synchronization scope
- **Marks**: 14 marks
- **Time**: 18 minutes

## Detailed Task Descriptions

### Task 1: requestBooking(int seatNumber, Student student)
```java
/**
 * Student Task 1: Request a booking for a seat
 * - Validate seat number (must be between 1 and totalSeats)
 * - Create BookingRequest with PENDING status
 * - Add to pendingRequests queue
 * - Return true if successful, false if seat invalid
 * - Note: This method is NOT synchronized. Synchronization is handled in the calling run() method.
 */
public boolean requestBooking(int seatNumber, Student student) {
    // Student implementation
}
```

### Task 2: cancelBooking(int seatNumber, Student student)
```java
/**
 * Student Task 2: Cancel a booked seat
 * - Validate seat number
 * - Check if seat is BOOKED
 * - Verify student owns the booking
 * - Update seat status to CANCELLED
 * - Clear bookedBy field
 * - Call notifyAll() on lock object (lock.notifyAll())
 * - Return true if cancelled, false otherwise
 * - Note: This method is NOT synchronized. Must be called from within synchronized(lock) block.
 */
public boolean cancelBooking(int seatNumber, Student student) {
    // Student implementation
}
```

### Task 3: getSeatAvailability(int seatNumber)
```java
/**
 * Student Task 3: Get seat availability status
 * - Validate seat number
 * - Return SeatStatus (AVAILABLE, BOOKED, CANCELLED)
 * - Return null if seat doesn't exist
 * - Note: This method is NOT synchronized. Synchronization is handled in the calling run() method.
 */
public SeatStatus getSeatAvailability(int seatNumber) {
    // Student implementation
}
```

### Task 4: approveBooking(int seatNumber)
```java
/**
 * Student Task 4: Approve a pending booking request
 * - Find request in pendingRequests for the seat
 * - Check if seat is AVAILABLE
 * - Update seat status to BOOKED
 * - Set seat's bookedBy field
 * - Update request status to APPROVED
 * - Call notifyAll() on lock object (lock.notifyAll())
 * - Return true if approved, false otherwise
 * - Note: This method is NOT synchronized. Must be called from within synchronized(lock) block.
 */
public boolean approveBooking(int seatNumber) {
    // Student implementation
}
```

### Task 5: rejectBooking(int seatNumber)
```java
/**
 * Student Task 5: Reject a pending booking request
 * - Find request in pendingRequests for the seat
 * - Update request status to REJECTED
 * - Call notifyAll() on lock object (lock.notifyAll())
 * - Return true if rejected, false otherwise
 * - Note: This method is NOT synchronized. Must be called from within synchronized(lock) block.
 */
public boolean rejectBooking(int seatNumber) {
    // Student implementation
}
```

### Task 6: StudentBookingThread.run()
```java
/**
 * Student Task 6: Implement student booking thread logic
 * - Use synchronized(lock) block to wrap all operations
 * - Call requestBooking() helper method (within synchronized block)
 * - Wait for approval (lock.wait())
 * - Check request status in a loop while waiting
 * - Handle InterruptedException properly
 * - Print booking result when notified
 */
public void run() {
    synchronized (lock) {
        // Student implementation
        // Call requestBooking() here
        // Wait and check status in loop
        // Handle notification
    }
}
```

### Task 7: StudentCancellationThread.run()
```java
/**
 * Student Task 7: Implement student cancellation thread logic
 * - Use synchronized(lock) block to wrap operations
 * - Call cancelBooking() helper method (within synchronized block)
 * - Print cancellation result
 */
public void run() {
    synchronized (lock) {
        // Student implementation
        // Call cancelBooking() here
        // Print result
    }
}
```

### Task 8: BookingAgentThread.run()
```java
/**
 * Student Task 8: Implement booking agent thread logic
 * - Loop while should continue or pending requests exist
 * - Use synchronized(lock) block to wrap all operations
 * - Wait if no pending requests (lock.wait())
 * - Process requests from pendingRequests queue
 * - Call approveBooking() or rejectBooking() based on availability (within synchronized block)
 * - Handle InterruptedException properly
 */
public void run() {
    while (shouldContinue || !pendingRequests.isEmpty()) {
        synchronized (lock) {
            // Student implementation
            // Wait if no requests
            // Process requests
            // Call approveBooking() or rejectBooking()
        }
    }
}
```

## Marking Scheme

### Part A: Helper Methods (42 marks)
- **Task 1 (requestBooking)**: 8 marks
  - Validation: 2 marks
  - Request creation: 3 marks
  - Queue management: 3 marks

- **Task 2 (cancelBooking)**: 10 marks
  - Validation: 2 marks
  - Ownership check: 3 marks
  - Status update: 3 marks
  - Notify logic: 2 marks (lock.notifyAll())

- **Task 3 (getSeatAvailability)**: 6 marks
  - Validation: 2 marks
  - Status retrieval: 4 marks

- **Task 4 (approveBooking)**: 12 marks
  - Request lookup: 3 marks
  - Availability check: 2 marks
  - Status updates: 4 marks
  - Notify logic: 3 marks (lock.notifyAll())

- **Task 5 (rejectBooking)**: 6 marks
  - Request lookup: 2 marks
  - Status update: 2 marks
  - Notify logic: 2 marks (lock.notifyAll())

### Part B: Thread Methods (27 marks)
- **Task 6 (StudentBookingThread.run())**: 12 marks
  - Synchronized block: 3 marks (synchronized(lock))
  - Helper method call: 2 marks (within synchronized block)
  - Wait logic: 3 marks (lock.wait() in loop)
  - Status checking: 2 marks (check request status)
  - Exception handling: 2 marks (InterruptedException)

- **Task 7 (StudentCancellationThread.run())**: 6 marks
  - Synchronized block: 2 marks (synchronized(lock))
  - Helper method call: 2 marks (within synchronized block)
  - Result handling: 2 marks

- **Task 8 (BookingAgentThread.run())**: 14 marks
  - Loop structure: 2 marks
  - Synchronized block: 3 marks (synchronized(lock))
  - Wait logic: 3 marks (lock.wait() when no requests)
  - Request processing: 3 marks (process queue, call helpers)
  - Exception handling: 3 marks (InterruptedException)

**Total: 74 marks** (can add 1-6 marks for compilation/bonus to reach 75-80)

## What Students Should NOT Implement

- Main method (provided)
- Class structures (Student, Seat, BookingRequest, enums)
- Getter and setter methods
- Data structure initialization
- Thread creation and management (start(), join())
- Theater initialization
- Lock object creation

## What Students MUST Implement

- All 5 helper methods (Tasks 1-5) - business logic only (NOT synchronized)
- All 3 run() methods (Tasks 6-8) - with synchronized blocks wrapping helper calls
- Proper use of synchronized blocks (synchronized(lock))
- Proper use of wait() and notifyAll() on lock object
- Exception handling for InterruptedException
- Thread-safe state updates (all within synchronized blocks)

## Learning Objectives

1. **OOP Concepts**:
   - Work with multiple classes (Student, Seat, BookingRequest)
   - Understand class relationships
   - Use enums effectively

2. **Multi-Threading Concepts**:
   - Implement Runnable interface
   - Use synchronized blocks (not methods) for thread coordination
   - Coordinate threads with wait() and notifyAll() on lock objects
   - Handle InterruptedException
   - Prevent race conditions by proper synchronization scope
   - Understand when to synchronize (at call site vs method level)

3. **Design Patterns**:
   - Producer-Consumer pattern (students produce requests, agents consume)
   - Modular design (threads call helper methods)

4. **Best Practices**:
   - Thread-safe method design
   - Proper synchronization scope
   - Clear separation of concerns (helpers vs threads)

## Main Method Structure

```java
public static void main(String[] args) {
    TheaterBookingService service = new TheaterBookingService(100); // 100 seats
    
    // Create students
    Student s1 = new Student("S001", "Alice");
    Student s2 = new Student("S002", "Bob");
    // ... more students
    
    // Create threads
    Thread t1 = new Thread(new StudentBookingThread(service, s1, 5));
    Thread t2 = new Thread(new StudentBookingThread(service, s2, 10));
    Thread t3 = new Thread(new StudentCancellationThread(service, s1, 5));
    Thread agent1 = new Thread(new BookingAgentThread(service, "Agent1"));
    Thread agent2 = new Thread(new BookingAgentThread(service, "Agent2"));
    
    // Start threads
    t1.start();
    t2.start();
    // ... start all threads
    
    // Wait for completion
    try {
        t1.join();
        t2.join();
        // ... join all threads
    } catch (InterruptedException e) {
        e.printStackTrace();
    }
    
    // Display final state
    service.displayTheaterStatus();
}
```

## Test Scenarios

1. **Concurrent Booking**: Multiple students try to book same seat
2. **Booking and Cancellation**: Student books then cancels
3. **Agent Processing**: Multiple agents process pending requests
4. **Race Condition Prevention**: Ensure no double-booking
5. **Thread Coordination**: Proper wait/notify usage
6. **Edge Cases**: 
   - Booking non-existent seat
   - Cancelling unbooked seat
   - Cancelling seat booked by another student
   - Approving when seat already booked

## File Structure

```
nov_lab_exam/
├── ProblemDescription.md           # Detailed problem description
└── TheaterBookingService.java      # Complete code with Student Tasks
```

## Advantages of This Modular Design

1. **Separation of Concerns**: Helper methods handle business logic, threads handle coordination
2. **Testability**: Helper methods can be tested independently
3. **Reusability**: Helper methods can be called from different contexts
4. **Maintainability**: Clear structure, easier to understand and modify
5. **Educational Value**: Tests both OOP and multithreading concepts
6. **Real-world Relevance**: Mirrors actual software design patterns

## Next Steps for Implementation

1. Create ProblemDescription.md with detailed task descriptions
2. Create TheaterBookingService.java skeleton with:
   - All class definitions (Student, Seat, BookingRequest, enums)
   - TheaterBookingService class with data structures
   - Helper method declarations (empty, marked as Student Tasks)
   - Thread class declarations with empty run() methods
   - Main method with demo scenario
3. Add inline comments marking "Student Task" sections
4. Include mark breakdowns in comments (similar to mid-semester exam)
5. Add comprehensive test scenarios in main method

