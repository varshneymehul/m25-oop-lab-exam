/**
 * PLEASE DO NOT FORGET TO FILL IN THE FOLLOWING FIELDS:
 * Name:
 * ID Number:
 * Lab Number:
 * System Number:
*/
import java.util.ArrayList;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.Queue;
import java.util.HashMap;

enum SeatStatus {
  AVAILABLE, BOOKED
}

enum RequestStatus {
  PENDING, APPROVED, REJECTED
}

class Student {
  private String studentId;
  private String name;

  public Student(String studentId, String name) {
    this.studentId = studentId;
    this.name = name;
  }

  public String getStudentId() { return studentId; }
  public String getName() { return name; }

  public void setStudentId(String studentId) { this.studentId = studentId; }
  public void setName(String name) { this.name = name; }

  public String toString() {
    return "Student{id='" + studentId + "', name='" + name + "'}";
  }

  public boolean equals(Object o) {
    if (this == o) return true;
    if (o == null || getClass() != o.getClass()) return false;
    Student student = (Student) o;
    return studentId != null ? studentId.equals(student.studentId) : student.studentId == null;
  }

  public int hashCode() {
    return studentId != null ? studentId.hashCode() : 0;
  }
}

class Seat {
  private int seatNumber;
  private SeatStatus status;
  private Student bookedBy;  // null if AVAILABLE

  public Seat(int seatNumber) {
    this.seatNumber = seatNumber;
    this.status = SeatStatus.AVAILABLE;
    this.bookedBy = null;
  }

  public int getSeatNumber() { return seatNumber; }
  public SeatStatus getStatus() { return status; }
  public Student getBookedBy() { return bookedBy; }

  public void setStatus(SeatStatus status) { this.status = status; }
  public void setBookedBy(Student bookedBy) { this.bookedBy = bookedBy; }

  public String toString() {
    return "Seat{number=" + seatNumber + ", status=" + status + 
           ", bookedBy=" + (bookedBy != null ? bookedBy.getStudentId() : "null") + "}";
  }
}

class BookingRequest {
  private int seatNumber;
  private Student student;
  private RequestStatus status;
  private long timestamp;

  public BookingRequest(int seatNumber, Student student) {
    this.seatNumber = seatNumber;
    this.student = student;
    this.status = RequestStatus.PENDING;
    this.timestamp = System.currentTimeMillis();
  }

  public int getSeatNumber() { return seatNumber; }
  public Student getStudent() { return student; }
  public RequestStatus getStatus() { return status; }
  public long getTimestamp() { return timestamp; }

  public void setStatus(RequestStatus status) { this.status = status; }

  public String toString() {
    return "BookingRequest{seatNumber=" + seatNumber + 
           ", student=" + (student != null ? student.getStudentId() : "null") +
           ", status=" + status + "}";
  }
}

public class TheaterBookingService {
  private final List<Seat> seats;
  private final Map<Integer, Seat> seatMap;
  private final Queue<BookingRequest> pendingRequests;
  private final Object lock;  // Synchronization lock for wait/notify
  private volatile boolean shouldContinue;  // Flag to control agent threads

  /**
   * Student Task 1: Constructor for TheaterBookingService
   * 
   * This constructor initializes the theater booking service with the specified number of seats.
   * - Initialize the seats list as a new ArrayList 
   * - Initialize the seatMap as a new HashMap
   * - Initialize the pendingRequests queue as a new LinkedList
   * - Initialize the lock as a new Object (for synchronization)
   * - Set shouldContinue to true
   * - Loop from 1 to totalSeats (inclusive) to initialize all seats:
   *   - For each seat number i, create a new Seat object with seat number i
   *   - Add the seat to the seats list
   *   - Add the seat to the seatMap with key i (seat number) and value the Seat object
   * 
   * Expected Time for completion: 10 minutes
   * [Total 10 marks]
   * 3 marks for successful compilation of this constructor (awarded only if the constructor is correctly implemented completely and logically)
   * 3 marks for correct initialization of data structures (seats, seatMap, pendingRequests, lock, shouldContinue) [Test Case 1.1]
   * 4 marks for correct seat creation and addition to both seats list and seatMap [Test Case 1.2]
   */
  public TheaterBookingService(int totalSeats) {
    // Student implementation
    this.seats = new ArrayList<>();
    this.seatMap = new HashMap<>();
    this.pendingRequests = new LinkedList<>();
    this.lock = new Object();
    this.shouldContinue = true;

    // Initialize all seats
    for (int i = 1; i <= totalSeats; i++) {
      Seat seat = new Seat(i);
      seats.add(seat);
      seatMap.put(i, seat);
    }
  }

  public List<Seat> getSeats() { return seats; }
  public Queue<BookingRequest> getPendingRequests() { return pendingRequests; }
  public Map<Integer, Seat> getSeatMap() { return seatMap; }
  public Object getLock() { return lock; }
  public boolean getShouldContinue() { return shouldContinue; }
  public void setShouldContinue(boolean shouldContinue) { this.shouldContinue = shouldContinue; }

  // ===== Thread Classes =====

  public static class StudentBookingThread implements Runnable {
    private final TheaterBookingService service;
    private final Student student;
    private final int seatNumber;

    public StudentBookingThread(TheaterBookingService service, Student student, int seatNumber) {
      this.service = service;
      this.student = student;
      this.seatNumber = seatNumber;
    }

    /**
     * Student Task 2: Implement student booking thread logic
     * 
     * This method implements the run() method for a student thread that requests a seat booking.
     * - Use synchronized block to wrap all operations. Within the synchronized block, do the following:
     *   - Create a new BookingRequest with the seatNumber and student
     *   - Add the request to the pendingRequests queue
     *   - Notify all the waiting threads (agents) that a new request is available
     *   - While the request status is still PENDING, wait on the lock.
     *   - Handle InterruptedException properly.
     * Expected Time for completion: 15 minutes
     * [Total 15 marks]
     * 5 marks for successful compilation of this method (awarded only if the method is correctly implemented - logically)
     * 3 marks for correct synchronized block usage [Test Case 2.1]
     * 3 marks for correct request creation and addition to pendingRequests queue [Test Case 2.2]
     * 4 marks for correct wait() logic in loop with status checking and exception handling [Test Case 2.3]
     */
    public void run() {
      // Student implementation
      System.out.println("[Student " + student.getStudentId() + "] Starting booking request for seat " + seatNumber);
      Object lock = service.getLock();
      synchronized (lock) {
        BookingRequest myRequest = new BookingRequest(seatNumber, student);
        service.getPendingRequests().add(myRequest);
        System.out.println("[Student " + student.getStudentId() + "] Added request for seat " + seatNumber + " to queue. Queue size: " + service.getPendingRequests().size());
        lock.notifyAll(); // Notify agents that a new request is available
        
        while (myRequest.getStatus() == RequestStatus.PENDING) {
          try {
            System.out.println("[Student " + student.getStudentId() + "] Waiting for request to be processed...");
            lock.wait();
            System.out.println("[Student " + student.getStudentId() + "] Woke up. Request status: " + myRequest.getStatus());
          } 
          catch (InterruptedException e) {
            System.out.println("Student booking thread interrupted: " + e.getMessage());
            Thread.currentThread().interrupt();
            break;
          }
        }
        System.out.println("[Student " + student.getStudentId() + "] Booking request completed. Status: " + myRequest.getStatus());
      }
    }
  }

  public static class StudentCancellationThread implements Runnable {
    private final TheaterBookingService service;
    private final Student student;
    private final int seatNumber;

    public StudentCancellationThread(TheaterBookingService service, Student student, int seatNumber) {
      this.service = service;
      this.student = student;
      this.seatNumber = seatNumber;
    }

    /**
     * Student Task 3: Implement student cancellation thread logic
     * 
     * This method implements the run() method for a student thread that cancels a seat booking.
     * - Use synchronized block to wrap operations. Within the synchronized block, do the following:
     *   - Get the seat from the seatMap.
     *   - Set the seat status to AVAILABLE and the bookedBy field to null (so it can be rebooked)
     *   - Notify all the waiting threads
     * 
     * Expected Time for completion: 10 minutes
     * [Total 10 marks]
     * 3 marks for successful compilation of this method (awarded only if the method is correctly implemented - logically)
     * 3 marks for correct synchronized block usage [Test Case 3.1]
     * 4 marks for correct seat status update, bookedBy field reset and notification to other threads [Test Case 3.2]
     */
    public void run() {
      // Student implementation
      System.out.println("[Cancellation] Student " + student.getStudentId() + " cancelling seat " + seatNumber);
      Object lock = service.getLock();
      synchronized (lock) {
        Seat seat = service.getSeatMap().get(seatNumber);
        System.out.println("[Cancellation] Seat " + seatNumber + " current status: " + seat.getStatus());
        seat.setStatus(SeatStatus.AVAILABLE);
        seat.setBookedBy(null);
        System.out.println("[Cancellation] Seat " + seatNumber + " set to AVAILABLE. Notifying all threads.");
        lock.notifyAll();
      }
      System.out.println("[Cancellation] Cancellation completed for seat " + seatNumber);
    }
  }

  public static class BookingAgentThread implements Runnable {
    private final TheaterBookingService service;
    private final String agentId;

    public BookingAgentThread(TheaterBookingService service, String agentId) {
      this.service = service;
      this.agentId = agentId;
    }

    /**
     * Student Task 4: Implement booking agent thread logic
     * 
     * This method implements the run() method for a booking agent thread that processes pending requests.
     * - Use synchronized block to wrap all operations.
     * - Within the synchronized block, do the following:
     *   - If pendingRequests is empty and shouldContinue is true, wait on the lock.
     *   - Handle InterruptedException properly.
     *   - Process requests: Iterate through pendingRequests queue and process each request with PENDING status
     *     - Get the seat availability.
     *     - If seat is AVAILABLE, set the seat status to BOOKED and the bookedBy field to the request's student, then set the request status to APPROVED
     *     - Otherwise, set the request status to REJECTED and continue to the next request
     *   - Notify all the waiting threads
     *  - Wrap the synchronized block in a while loop that continues until shouldContinue is false and pendingRequests is empty
     * 
     * Expected Time for completion: 15 minutes
     * [Total 15 marks]
     * 5 marks for successful compilation of this method (awarded only if the method is correctly implemented - logically)
     * 3 marks for correct synchronized block usage [Test Case 4.1]
     * 3 marks for correct wait() logic [Test Case 4.2]
     * 4 marks for correct request processing logic (approve/reject) [Test Case 4.3]
     */
    public void run() {
      // Student implementation
      System.out.println("[Agent " + agentId + "] Started");
      Object lock = service.getLock();
      while (service.getShouldContinue() || !service.getPendingRequests().isEmpty()) {
        synchronized (lock) {
          System.out.println("[Agent " + agentId + "] Entered synchronized block. Queue size: " + service.getPendingRequests().size() + ", shouldContinue: " + service.getShouldContinue());
          
          // Wait while queue is empty and we should continue
          while (service.getPendingRequests().isEmpty() && service.getShouldContinue()) {
            try {
              System.out.println("[Agent " + agentId + "] Queue empty, waiting...");
              lock.wait();
              System.out.println("[Agent " + agentId + "] Woke up. Queue size: " + service.getPendingRequests().size());
            } catch (InterruptedException e) {
              System.out.println("Booking Agent thread interrupted: " + e.getMessage());
              Thread.currentThread().interrupt();
              break;
            }
          }
          
          // Process pending requests
          Queue<BookingRequest> pendingQueue = service.getPendingRequests();
          int processedCount = 0;
          while (!pendingQueue.isEmpty()) {
            BookingRequest req = pendingQueue.poll();
            if (req == null) {
              continue;
            }
            
            // Process this PENDING request
            Seat seat = service.getSeatMap().get(req.getSeatNumber());
            SeatStatus availability = seat.getStatus();
            System.out.println("[Agent " + agentId + "] Processing request: Student " + req.getStudent().getStudentId() + " for seat " + req.getSeatNumber() + " (seat status: " + availability + ")");
            
            if (availability == SeatStatus.AVAILABLE) {
              seat.setStatus(SeatStatus.BOOKED);
              seat.setBookedBy(req.getStudent());
              req.setStatus(RequestStatus.APPROVED);
              System.out.println("[Agent " + agentId + "] APPROVED: Seat " + req.getSeatNumber() + " booked by " + req.getStudent().getStudentId());
            } else {
              req.setStatus(RequestStatus.REJECTED);
              System.out.println("[Agent " + agentId + "] REJECTED: Seat " + req.getSeatNumber() + " not available (status: " + availability + ")");
            }
            processedCount++;
          }
          
          if (processedCount > 0) {
            System.out.println("[Agent " + agentId + "] Processed " + processedCount + " request(s). Notifying all waiting threads.");
          }
          
          // Notify all waiting threads
          lock.notifyAll();
        }
      }
      System.out.println("[Agent " + agentId + "] Finished processing");
    }
  } 

  // ===== Helper method for displaying theater status =====
  public void displayTheaterStatus() {
    System.out.println("\n=== Theater Status ===");
    int available = 0, booked = 0;
    for (Seat seat : seats) {
      if (seat.getStatus() == SeatStatus.AVAILABLE) available++;
      else if (seat.getStatus() == SeatStatus.BOOKED) booked++;
    }
    System.out.println("Total Seats: " + seats.size());
    System.out.println("Available: " + available);
    System.out.println("Booked: " + booked);
    System.out.println("Pending Requests: " + pendingRequests.size());
  }

  // ===== Driver class for testing =====
  public static void main(String[] args) {
    TheaterBookingService service = new TheaterBookingService(10); // 10 seats for testing

    // Create students
    Student s1 = new Student("S001", "Alice");
    Student s2 = new Student("S002", "Bob");
    Student s3 = new Student("S003", "Charlie");

    System.out.println("=== Starting Theater Booking System ===\n");

    // Create booking agent threads
    System.out.println("[Main] Creating agent threads...");
    Thread agent1 = new Thread(new BookingAgentThread(service, "Agent1"));
    Thread agent2 = new Thread(new BookingAgentThread(service, "Agent2"));

    // Create student booking threads
    System.out.println("[Main] Creating student booking threads...");
    Thread t1 = new Thread(new StudentBookingThread(service, s1, 1));
    Thread t2 = new Thread(new StudentBookingThread(service, s2, 2));
    Thread t3 = new Thread(new StudentBookingThread(service, s3, 1)); // Same seat as t1
    Thread t4 = new Thread(new StudentBookingThread(service, s1, 5));

    // Start agent threads first
    System.out.println("[Main] Starting agent threads...");
    agent1.start();
    agent2.start();

    // Small delay to let agents start
    System.out.println("[Main] Waiting 100ms for agents to start...");
    try {
      Thread.sleep(100);
    } catch (InterruptedException e) {
      e.printStackTrace();
    }

    // Start student booking threads
    System.out.println("[Main] Starting student booking threads...");
    t1.start();
    t2.start();
    t3.start();
    t4.start();

    // Wait for booking threads to complete
    System.out.println("[Main] Waiting for student booking threads to complete...");
    try {
      t1.join();
      System.out.println("[Main] Thread t1 (Alice, seat 1) completed");
      t2.join();
      System.out.println("[Main] Thread t2 (Bob, seat 2) completed");
      t3.join();
      System.out.println("[Main] Thread t3 (Charlie, seat 1) completed");
      t4.join();
      System.out.println("[Main] Thread t4 (Alice, seat 5) completed");
    } catch (InterruptedException e) {
      e.printStackTrace();
    }
    System.out.println("[Main] All student booking threads completed");

    // Stop agent threads
    System.out.println("[Main] Stopping agent threads (setting shouldContinue=false)...");
    service.setShouldContinue(false);
    synchronized (service.getLock()) {
      System.out.println("[Main] Notifying all threads to wake up agents...");
      service.getLock().notifyAll();
    }

    // Wait for agent threads to complete
    System.out.println("[Main] Waiting for agent threads to complete...");
    try {
      agent1.join();
      System.out.println("[Main] Agent1 thread completed");
      agent2.join();
      System.out.println("[Main] Agent2 thread completed");
    } catch (InterruptedException e) {
      e.printStackTrace();
    }
    System.out.println("[Main] All agent threads completed");

    // Test cancellation
    System.out.println("\n=== Testing Cancellation ===");
    Thread cancel1 = new Thread(new StudentCancellationThread(service, s1, 1));
    cancel1.start();
    try {
      cancel1.join();
      System.out.println("[Main] Cancellation thread completed");
    } catch (InterruptedException e) {
      e.printStackTrace();
    }

    // Display final status
    service.displayTheaterStatus();
  }
}

