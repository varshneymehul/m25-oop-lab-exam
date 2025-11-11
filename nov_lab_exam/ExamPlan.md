# Multi-Threading Exam Plan: Movie Theater Booking System

## Overview
This exam will test students' understanding of Java multi-threading concepts including Runnable, run(), start(), join(), wait(), notifyAll(), notify(), and synchronized blocks through a movie theater seat booking system.

## Exam Structure (Following Mid-Semester Pattern)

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
- **Booking Request**: Student requests a seat, which needs approval
- **Multiple Threads**: 
  - Student threads: Book and cancel seats
  - Approver threads: Approve pending bookings
- **Synchronization**: Prevent race conditions, ensure thread-safe operations

### Domain Constraints
- Total seats: Fixed number (e.g., 100 seats numbered 1-100)
- Seat states: AVAILABLE → BOOKED (after approval) → CANCELLED (if cancelled)
- Booking workflow: Request → Pending → Approved/Rejected
- Multiple students can request simultaneously
- Multiple approvers can approve simultaneously
- No double-booking: A seat can only be booked by one student
- Cancellation: Only booked seats can be cancelled

## Thread Types to Implement

### 1. StudentBookingThread (Runnable)
- **Purpose**: Students trying to book seats
- **Behavior**: 
  - Request a specific seat number
  - Wait for approval (using wait/notify)
  - Handle booking confirmation/rejection
- **Concepts**: synchronized blocks, wait(), notifyAll()

### 2. StudentCancellationThread (Runnable)
- **Purpose**: Students cancelling their booked seats
- **Behavior**:
  - Cancel a previously booked seat
  - Release the seat back to available pool
- **Concepts**: synchronized blocks, notifyAll()

### 3. ApproverThread (Runnable)
- **Purpose**: Staff/Approvers processing and approving pending bookings
- **Behavior**:
  - Process pending booking requests
  - Approve or reject based on seat availability
  - Notify waiting student threads
- **Concepts**: synchronized blocks, notifyAll(), wait()

## Student Tasks (run() method implementations)

### Task 1: StudentBookingThread.run()
- **Objective**: Implement booking request logic
- **Requirements**:
  - Check if seat is available
  - Add booking request to pending queue
  - Wait for approval (wait())
  - Handle notification and check booking status
- **Concepts**: synchronized block, wait(), proper exception handling
- **Marks**: ~10 marks
- **Time**: 15 minutes

### Task 2: StudentCancellationThread.run()
- **Objective**: Implement seat cancellation logic
- **Requirements**:
  - Verify seat is booked by the requesting student
  - Mark seat as cancelled/available
  - Notify waiting threads (notifyAll())
- **Concepts**: synchronized block, notifyAll()
- **Marks**: ~8 marks
- **Time**: 10 minutes

### Task 3: ApproverThread.run()
- **Objective**: Implement booking approval logic
- **Requirements**:
  - Process pending booking requests
  - Check seat availability
  - Approve or reject requests
  - Notify waiting student threads (notifyAll())
- **Concepts**: synchronized block, wait(), notifyAll()
- **Marks**: ~12 marks
- **Time**: 15 minutes

### Task 4: Synchronized Helper Methods (Optional)
- **Objective**: Implement thread-safe helper methods
- **Requirements**:
  - `requestBooking(int seatNumber, String studentId)` - synchronized
  - `cancelBooking(int seatNumber, String studentId)` - synchronized
  - `approveBooking(int seatNumber)` - synchronized
- **Concepts**: synchronized methods/blocks
- **Marks**: ~10 marks
- **Time**: 12 minutes

## Data Structures Needed

### Already Provided (Students don't implement)
- `Map<Integer, SeatStatus> seats` - Seat number to status mapping
- `Queue<BookingRequest> pendingRequests` - Queue of pending bookings
- `Map<Integer, String> seatToStudent` - Track which student booked which seat
- `Object lock` - Synchronization lock object

### Classes/Enums to Provide
- `SeatStatus` enum: AVAILABLE, BOOKED, CANCELLED
- `BookingRequest` class: seatNumber, studentId, timestamp, status (PENDING, APPROVED, REJECTED)
- `TheaterBookingService` main class

## Main Method Structure

### Demo Scenario
1. Initialize theater with 100 seats (all AVAILABLE)
2. Create multiple StudentBookingThread instances
3. Create multiple ApproverThread instances
4. Start all threads
5. Use join() to wait for threads to complete
6. Display final seat status and statistics

## Key Synchronization Points

1. **Seat Booking**: 
   - Check availability (synchronized)
   - Add to pending queue (synchronized)
   - Wait for approval (wait())
   - Update seat status (synchronized)

2. **Seat Cancellation**:
   - Verify ownership (synchronized)
   - Update seat status (synchronized)
   - Notify waiting threads (notifyAll())

3. **Booking Approval**:
   - Process pending requests (synchronized)
   - Check availability (synchronized)
   - Update seat status (synchronized)
   - Notify waiting students (notifyAll())

## Test Cases/Scenarios

1. **Concurrent Booking**: Multiple students try to book same seat
2. **Booking and Cancellation**: Student books then cancels
3. **Approval Process**: Approver processes and approves pending requests
4. **Race Condition Prevention**: Ensure no double-booking
5. **Thread Coordination**: Proper wait/notify usage
6. **Edge Cases**: Booking non-existent seat, cancelling unbooked seat

## Marking Scheme Breakdown

- **Task 1 (StudentBookingThread.run())**: 10 marks
  - Synchronization: 3 marks
  - Wait logic: 3 marks
  - Request handling: 2 marks
  - Exception handling: 2 marks

- **Task 2 (StudentCancellationThread.run())**: 8 marks
  - Synchronization: 3 marks
  - Ownership verification: 2 marks
  - Notify logic: 2 marks
  - Status update: 1 mark

- **Task 3 (ApproverThread.run())**: 12 marks
  - Synchronization: 4 marks
  - Request processing: 3 marks
  - Approval logic: 3 marks
  - Notify logic: 2 marks

- **Task 4 (Helper Methods)**: 10 marks
  - Method 1: 3 marks
  - Method 2: 3 marks
  - Method 3: 4 marks

- **Compilation & Correctness**: 5 marks (bonus for working solution)

**Total: ~45-50 marks** (can be adjusted to match 75-80 total)

## Additional Considerations

### What Students Should NOT Implement
- Main method (provided)
- Data structure initialization
- Thread creation and management (start(), join())
- SeatStatus enum
- BookingRequest class structure
- Theater initialization

### What Students MUST Implement
- run() methods for all thread types
- Synchronized blocks/methods
- wait() and notifyAll() calls
- Proper exception handling (InterruptedException)
- Thread-safe state updates

### Learning Objectives
1. Understand Runnable interface and run() method
2. Use synchronized blocks to prevent race conditions
3. Implement producer-consumer pattern (students produce requests, approvers consume)
4. Use wait() and notifyAll() for thread coordination
5. Handle InterruptedException properly
6. Ensure thread-safe access to shared resources

## File Structure

```
nov_lab_exam/
├── ProblemDescription.md    # Detailed problem description
└── TheaterBookingService.java  # Complete code with Student Tasks
```

## Next Steps for Implementation

1. Create ProblemDescription.md with detailed task descriptions
2. Create TheaterBookingService.java skeleton with:
   - All classes and enums
   - Data structures
   - Thread class declarations with empty run() methods
   - Main method with demo scenario
   - Helper methods (some implemented, some as Student Tasks)
3. Add inline comments marking "Student Task" sections
4. Include test scenarios in main method
5. Add mark breakdowns in comments (similar to mid-semester exam)

