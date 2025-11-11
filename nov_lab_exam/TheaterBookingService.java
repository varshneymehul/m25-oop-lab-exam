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
  AVAILABLE, BOOKED, CANCELLED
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
  private Student bookedBy;  // null if AVAILABLE or CANCELLED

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
   * Expected Time for completion: 8 minutes
   * [Total 10 marks]
   * 2 marks for successful compilation of this constructor (awarded only if the constructor is correctly implemented completely and logically)
   * 2 marks for correct initialization of data structures (seats, seatMap, pendingRequests, lock, shouldContinue) [Test Case 1.1]
   * 3 marks for correct loop structure (from 1 to totalSeats inclusive) [Test Case 1.2]
   * 3 marks for correct seat creation and addition to both seats list and seatMap [Test Case 1.3]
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

  /**
   * Student Task 2: Request a booking for a seat
   * 
   * This method adds a booking request to the pending queue.
   * - Validate that seatNumber is between 1 and total number of seats (inclusive)
   * - If seatNumber is invalid, return false
   * - Create a new BookingRequest with the given seatNumber and student, status should be PENDING
   * - Add the request to the pendingRequests queue
   * - Return true if the request was successfully added
   * 
   * Note: This method is NOT synchronized. Synchronization is handled in the calling run() method.
   * 
   * Expected Time for completion: 10 minutes
   * [Total 8 marks]
   * 2 marks for successful compilation of this method (awarded only if the method is correctly implemented completely and logically)
   * 2 marks for correct validation of seat number [Test Case 2.1]
   * 2 marks for correct creation of BookingRequest with PENDING status [Test Case 2.2]
   * 2 marks for correct addition to pendingRequests queue [Test Case 2.3]
   */
  public boolean requestBooking(int seatNumber, Student student) {
    // Student implementation
    if (seatNumber < 1 || seatNumber > seats.size()) {
      return false;
    }
    BookingRequest request = new BookingRequest(seatNumber, student);
    pendingRequests.add(request);
    return true;
  }

  /**
   * Student Task 3: Cancel a booked seat
   * 
   * This method cancels a seat booking if it belongs to the requesting student.
   * - Validate that seatNumber is between 1 and total number of seats (inclusive)
   * - If seatNumber is invalid, return false
   * - Get the seat from seatMap using seatNumber
   * - Check if the seat status is BOOKED
   * - Verify that the seat is booked by the given student (check bookedBy field)
   * - If verification fails, return false
   * - Update seat status to CANCELLED
   * - Clear the bookedBy field (set to null)
   * - Return true if cancellation was successful
   * 
   * Note: This method is NOT synchronized. Must be called from within synchronized(lock) block.
   * The caller should call notifyAll() on the lock after this method if cancellation was successful.
   * 
   * Expected Time for completion: 12 minutes
   * [Total 10 marks]
   * 2 marks for successful compilation of this method (awarded only if the method is correctly implemented - logically)
   * 2 marks for correct validation of seat number [Test Case 3.1]
   * 3 marks for correct verification of booking ownership [Test Case 3.2]
   * 5 marks for correct status update and clearing bookedBy field [Test Case 3.3]
   */
  public boolean cancelBooking(int seatNumber, Student student) {
    // Student implementation
    if (seatNumber < 1 || seatNumber > seats.size()) {
      return false;
    }
    Seat seat = seatMap.get(seatNumber);
    if (seat == null) {
      return false;
    }
    if (seat.getStatus() != SeatStatus.BOOKED) {
      return false;
    }
    if (seat.getBookedBy() == null || !seat.getBookedBy().equals(student)) {
      return false;
    }
    seat.setStatus(SeatStatus.CANCELLED);
    seat.setBookedBy(null);
    return true;
  }

  /**
   * Student Task 4: Get seat availability status
   * 
   * This method returns the current status of a seat.
   * - Validate that seatNumber is between 1 and total number of seats (inclusive)
   * - If seatNumber is invalid, return null
   * - Get the seat from seatMap using seatNumber
   * - Return the seat's status (SeatStatus enum)
   * 
   * Note: This method is NOT synchronized. Synchronization is handled in the calling run() method.
   * 
   * Expected Time for completion: 7 minutes
   * [Total 6 marks]
   * 2 marks for successful compilation of this method (awarded only if the method is correctly implemented - logically)
   * 2 marks for correct validation of seat number [Test Case 4.1]
   * 2 marks for correct retrieval and return of seat status [Test Case 4.2]
   */
  public SeatStatus getSeatAvailability(int seatNumber) {
    // Student implementation
    if (seatNumber < 1 || seatNumber > seats.size()) {
      return null;
    }
    Seat seat = seatMap.get(seatNumber);
    if (seat == null) {
      return null;
    }
    return seat.getStatus();
  }

  /**
   * Student Task 5: Approve a pending booking request
   * 
   * This method approves a pending booking request.
   * - The request parameter should have PENDING status (caller should verify this)
   * - Get the seat from seatMap using the request's seatNumber
   * - Check if the seat status is AVAILABLE
   * - If seat is not AVAILABLE, return false
   * - Update seat status to BOOKED
   * - Set seat's bookedBy field to the student from the request
   * - Update the request status to APPROVED
   * - Return true if approval was successful
   * 
   * Note: This method is NOT synchronized. Must be called from within synchronized(lock) block.
   * The caller should call notifyAll() on the lock after this method if approval was successful.
   * 
   * Expected Time for completion: 15 minutes
   * [Total 12 marks]
   * 3 marks for successful compilation of this method (awarded only if the method is correctly implemented - logically)
   * 2 marks for correct parameter validation [Test Case 5.1]
   * 2 marks for correct availability check [Test Case 5.2]
   * 5 marks for correct status updates (seat and request) [Test Case 5.3]
   */
  public boolean approveBooking(BookingRequest request) {
    // Student implementation
    if (request == null || request.getStatus() != RequestStatus.PENDING) {
      return false;
    }
    Seat seat = seatMap.get(request.getSeatNumber());
    if (seat == null) {
      return false;
    }
    if (seat.getStatus() != SeatStatus.AVAILABLE) {
      return false;
    }
    seat.setStatus(SeatStatus.BOOKED);
    seat.setBookedBy(request.getStudent());
    request.setStatus(RequestStatus.APPROVED);
    return true;
  }

  /**
   * Student Task 6: Reject a pending booking request
   * 
   * This method rejects a pending booking request.
   * - The request parameter should have PENDING status (caller should verify this)
   * - Update the request status to REJECTED
   * - Return true if rejection was successful
   * 
   * Note: This method is NOT synchronized. Must be called from within synchronized(lock) block.
   * The caller should call notifyAll() on the lock after this method if rejection was successful.
   * 
   * Expected Time for completion: 7 minutes
   * [Total 6 marks]
   * 2 marks for successful compilation of this method (awarded only if the method is correctly implemented - logically)
   * 2 marks for correct parameter validation [Test Case 6.1]
   * 2 marks for correct status update [Test Case 6.2]
   */
  public boolean rejectBooking(BookingRequest request) {
    // Student implementation
    if (request == null || request.getStatus() != RequestStatus.PENDING) {
      return false;
    }
    request.setStatus(RequestStatus.REJECTED);
    return true;
  }

  /**
   * Student Task 7: Get booking request for a student and seat
   * 
   * This method finds and returns a booking request that matches the given seatNumber and student.
   * - Iterate through the pendingRequests queue
   * - Find a BookingRequest where:
   *   - The seatNumber matches the given seatNumber
   *   - The student matches the given student (use equals() method)
   *   - The status is PENDING
   * - Return the matching BookingRequest if found, otherwise return null
   * 
   * Note: This method is NOT synchronized. Synchronization is handled in the calling run() method.
   * 
   * Expected Time for completion: 7 minutes
   * [Total 6 marks]
   * 2 marks for successful compilation of this method (awarded only if the method is correctly implemented - logically)
   * 2 marks for correct iteration through pendingRequests queue [Test Case 7.1]
   * 2 marks for correct matching logic (seatNumber, student, status) [Test Case 7.2]
   */
  public BookingRequest getBookingRequest(int seatNumber, Student student) {
    // Student implementation
    for (BookingRequest req : pendingRequests) {
      if (req.getSeatNumber() == seatNumber && 
          req.getStudent().equals(student) && 
          req.getStatus() == RequestStatus.PENDING) {
        return req;
      }
    }
    return null;
  }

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
     * Student Task 8: Implement student booking thread logic
     * 
     * This method implements the run() method for a student thread that requests a seat booking.
     * - Use synchronized(lock) block to wrap all operations (lock is obtained via service.getLock())
     * - Call requestBooking() helper method with seatNumber and student (within synchronized block)
     * - Call getBookingRequest() helper method to find the BookingRequest that matches this seatNumber and student
     * - Wait for approval in a loop:
     *   - While the request status is still PENDING, call lock.wait()
   *   - Handle InterruptedException properly (you can print a message or break from loop)
     * - After being notified, check the request status
     * - Print the booking result: "Student [studentId] booking for seat [seatNumber]: [APPROVED/REJECTED]"
     * 
     * Expected Time for completion: 12 minutes
     * [Total 10 marks]
     * 2 marks for successful compilation of this method (awarded only if the method is correctly implemented - logically)
     * 2 marks for correct synchronized block usage [Test Case 8.1]
     * 2 marks for correct helper method calls (requestBooking and getBookingRequest) [Test Case 8.2]
     * 3 marks for correct wait() logic in loop with status checking [Test Case 8.3]
     * 2 marks for correct exception handling [Test Case 8.4]
     * 1 mark for correct output message [Test Case 8.5]
     */
    public void run() {
      // Student implementation
      Object lock = service.getLock();
      synchronized (lock) {
        service.requestBooking(seatNumber, student);
        
        BookingRequest myRequest = service.getBookingRequest(seatNumber, student);
        
        if (myRequest != null) {
          while (myRequest.getStatus() == RequestStatus.PENDING) {
            try {
              lock.wait();
            } catch (InterruptedException e) {
              System.out.println("Thread interrupted: " + e.getMessage());
              break;
            }
          }
          
          String result = myRequest.getStatus() == RequestStatus.APPROVED ? "APPROVED" : "REJECTED";
          System.out.println("Student " + student.getStudentId() + 
                           " booking for seat " + seatNumber + ": " + result);
        }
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
     * Student Task 9: Implement student cancellation thread logic
     * 
     * This method implements the run() method for a student thread that cancels a seat booking.
     * - Use synchronized(lock) block to wrap operations (lock is obtained via service.getLock())
     * - Call cancelBooking() helper method with seatNumber and student (within synchronized block)
     * - If cancellation was successful, call lock.notifyAll() to notify waiting threads
     * - Print the cancellation result: "Student [studentId] cancellation for seat [seatNumber]: [SUCCESS/FAILED]"
     *   (SUCCESS if cancelBooking returns true, FAILED otherwise)
     * 
     * Expected Time for completion: 7 minutes
     * [Total 6 marks]
     * 2 marks for successful compilation of this method (awarded only if the method is correctly implemented - logically)
     * 2 marks for correct synchronized block usage [Test Case 9.1]
     * 2 marks for correct helper method call, notifyAll() call, and result handling [Test Case 9.2]
     * 1 mark for correct output message [Test Case 9.3]
     */
    public void run() {
      // Student implementation
      Object lock = service.getLock();
      synchronized (lock) {
        boolean success = service.cancelBooking(seatNumber, student);
        if (success) {
          lock.notifyAll();
        }
        String result = success ? "SUCCESS" : "FAILED";
        System.out.println("Student " + student.getStudentId() + 
                         " cancellation for seat " + seatNumber + ": " + result);
      }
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
     * Student Task 9: Implement booking agent thread logic
     * 
     * This method implements the run() method for a booking agent thread that processes pending requests.
     * - Loop while shouldContinue is true OR pendingRequests queue is not empty
     *   (use service.getShouldContinue() and service.getPendingRequests().isEmpty())
     * - Use synchronized(lock) block to wrap all operations inside the loop (lock is obtained via service.getLock())
     * - Inside synchronized block:
     *   - If pendingRequests is empty and shouldContinue is true, wait: lock.wait()
     *   - Handle InterruptedException properly (you can print a message and break from loop)
     *   - Process requests: Iterate through pendingRequests queue
     *   - For each request with PENDING status:
     *     - Get the seat availability using getSeatAvailability() helper method
     *     - If seat is AVAILABLE, call approveBooking(request) helper method, then call lock.notifyAll()
     *     - Otherwise, call rejectBooking(request) helper method, then call lock.notifyAll()
     *   - After processing, break from the inner loop (to re-check the while condition)
     * - Print: "Agent [agentId] finished processing"
     * 
     * Expected Time for completion: 18 minutes
     * [Total 14 marks]
     * 3 marks for successful compilation of this method (awarded only if the method is correctly implemented - logically)
     * 2 marks for correct loop structure [Test Case 9.1]
     * 3 marks for correct synchronized block usage [Test Case 9.2]
     * 3 marks for correct wait() logic when no requests [Test Case 9.3]
     * 3 marks for correct request processing logic (approve/reject) [Test Case 9.4]
     * 2 marks for correct exception handling [Test Case 9.5]
     * 1 mark for correct output message [Test Case 9.6]
     */
    public void run() {
      // Student implementation
      Object lock = service.getLock();
      while (service.getShouldContinue() || !service.getPendingRequests().isEmpty()) {
        synchronized (lock) {
          while (service.getPendingRequests().isEmpty() && service.getShouldContinue()) {
            try {
              lock.wait();
            } catch (InterruptedException e) {
              System.out.println("Agent thread interrupted: " + e.getMessage());
              return;
            }
          }
          
          // Process pending requests
          Queue<BookingRequest> requests = service.getPendingRequests();
          List<BookingRequest> toProcess = new ArrayList<>();
          for (BookingRequest req : requests) {
            if (req.getStatus() == RequestStatus.PENDING) {
              toProcess.add(req);
            }
          }
          
          for (BookingRequest req : toProcess) {
            SeatStatus availability = service.getSeatAvailability(req.getSeatNumber());
            if (availability == SeatStatus.AVAILABLE) {
              if (service.approveBooking(req)) {
                lock.notifyAll();
              }
            } else {
              if (service.rejectBooking(req)) {
                lock.notifyAll();
              }
            }
          }
        }
        
        // Small delay to prevent tight loop
        try {
          Thread.sleep(10);
        } catch (InterruptedException e) {
          break;
        }
      }
      System.out.println("Agent " + agentId + " finished processing");
    }
  }

  // ===== Helper method for displaying theater status =====
  public void displayTheaterStatus() {
    System.out.println("\n=== Theater Status ===");
    int available = 0, booked = 0, cancelled = 0;
    for (Seat seat : seats) {
      if (seat.getStatus() == SeatStatus.AVAILABLE) available++;
      else if (seat.getStatus() == SeatStatus.BOOKED) booked++;
      else if (seat.getStatus() == SeatStatus.CANCELLED) cancelled++;
    }
    System.out.println("Total Seats: " + seats.size());
    System.out.println("Available: " + available);
    System.out.println("Booked: " + booked);
    System.out.println("Cancelled: " + cancelled);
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
    Thread agent1 = new Thread(new BookingAgentThread(service, "Agent1"));
    Thread agent2 = new Thread(new BookingAgentThread(service, "Agent2"));

    // Create student booking threads
    Thread t1 = new Thread(new StudentBookingThread(service, s1, 1));
    Thread t2 = new Thread(new StudentBookingThread(service, s2, 2));
    Thread t3 = new Thread(new StudentBookingThread(service, s3, 1)); // Same seat as t1
    Thread t4 = new Thread(new StudentBookingThread(service, s1, 5));

    // Start agent threads first
    agent1.start();
    agent2.start();

    // Small delay to let agents start
    try {
      Thread.sleep(100);
    } catch (InterruptedException e) {
      e.printStackTrace();
    }

    // Start student booking threads
    t1.start();
    t2.start();
    t3.start();
    t4.start();

    // Wait for booking threads to complete
    try {
      t1.join();
      t2.join();
      t3.join();
      t4.join();
    } catch (InterruptedException e) {
      e.printStackTrace();
    }

    // Stop agent threads
    service.setShouldContinue(false);
    synchronized (service.getLock()) {
      service.getLock().notifyAll();
    }

    // Wait for agent threads to complete
    try {
      agent1.join();
      agent2.join();
    } catch (InterruptedException e) {
      e.printStackTrace();
    }

    // Test cancellation
    System.out.println("\n=== Testing Cancellation ===");
    Thread cancel1 = new Thread(new StudentCancellationThread(service, s1, 1));
    cancel1.start();
    try {
      cancel1.join();
    } catch (InterruptedException e) {
      e.printStackTrace();
    }

    // Display final status
    service.displayTheaterStatus();
  }
}

