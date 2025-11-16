# CS F213 OOP Lab Exam 2025-2026 [BITS Pilani]

## Theater Seat Booking System

This programming task models a multi-threaded theater seat booking system where students request seat bookings and booking agents process these requests concurrently. You are given a complete starter code with all classes and methods declared. Your job is to implement the methods marked as `Student Task` in code comments.

### Overview

The application simulates a theater booking system with the following components:
- **Seats**: Each seat can be in `AVAILABLE` or `BOOKED` status
- **Students**: Create booking requests for specific seats
- **Booking Agents**: Process pending booking requests concurrently
- **Thread Synchronization**: Uses `synchronized` blocks with `wait()` and `notifyAll()` for proper thread coordination

### Overview

- **SeatStatus**: Enum with values `AVAILABLE` and `BOOKED`
- **RequestStatus**: Enum with values `PENDING`, `APPROVED`, and `REJECTED`
- **Student**: Represents a student with studentId and name
- **Seat**: Represents a theater seat with seat number, status, and the student who booked it
- **BookingRequest**: Represents a booking request with seat number, student, status, and timestamp

### Classes

#### TheaterBookingService
Main service class that manages seats and booking requests. Contains:
- List of all seats
- Map for quick seat lookup by seat number
- Queue of pending booking requests
- Synchronization lock for thread coordination
- Flag to control agent thread lifecycle

#### StudentBookingThread
Thread class for students requesting seat bookings. Students create booking requests and wait for agents to process them.

#### StudentCancellationThread
Thread class for students cancelling their seat bookings. Cancels a booked seat and makes it available again.

#### BookingAgentThread
Thread class for booking agents that process pending booking requests. Agents continuously process requests until told to stop.

### Your Tasks

Implement only those methods where we have mentioned `Student Task` in the comments. Do not change method signatures or add new fields. Follow the detailed instructions in the code comments for each task.

There are 4 `Student Task` methods in total:

**1) TheaterBookingService(int totalSeats)** — Constructor
- Initialize all data structures (seats list, seatMap, pendingRequests queue, lock, shouldContinue flag)
- Create and initialize all seats from 1 to totalSeats
- Add each seat to both the seats list and seatMap

**2) StudentBookingThread.run()** — Student booking thread logic
- Create a BookingRequest and add it to the pendingRequests queue
- Wait for the request to be processed (status changes from PENDING)
- Use synchronized blocks and wait properly with exception handling

**3) StudentCancellationThread.run()** — Student cancellation thread logic
- Get the seat from seatMap
- Set seat status to AVAILABLE and bookedBy to null
- Notify all waiting threads

**4) BookingAgentThread.run()** — Booking agent thread logic
- Continuously process pending requests while shouldContinue is true or queue is not empty
- Wait when queue is empty and shouldContinue is true
- Process each PENDING request: approve if seat is AVAILABLE, reject otherwise
- Remove processed requests from the queue
- Notify waiting threads after processing
- Handle InterruptedException properly

### Constraints

- Use only standard Java (no external libraries)
- Do not add new fields or change method/class signatures
- Properly handle thread synchronization using synchronized blocks
- Handle InterruptedException appropriately

### How to Run

From the project root:
```
javac TheaterBookingService.java
java TheaterBookingService
```

You will see methods annotated as `Student Task` left for you to implement. For each such method, follow the descriptions above and the inline comments in code, then run `TheaterBookingService` to verify the behavior.

