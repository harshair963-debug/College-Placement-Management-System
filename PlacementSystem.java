
import java.util.*;
import java.sql.*;
import java.io.*;
import java.net.*;

import com.sun.net.httpserver.*;
import com.google.gson.Gson;

// ==========================================
// CUSTOM EXCEPTIONS
// ==========================================

class PlacementException extends Exception {
    PlacementException(String message) {
        super(message);
    }
}

class LowCGPAException extends PlacementException {
    LowCGPAException(String message) {
        super(message);
    }
}

// ==========================================
// ABSTRACT PERSON CLASS
// ==========================================

abstract class Person {
    private String name;

    Person(String name) {
        this.name = name;
    }

    String getName() {
        return name;
    }

    abstract void displayInfo();
    abstract void calculatePercentage();
}

// ==========================================
// JOB CLASS
// ==========================================

class Job {
    String company;
    String role;
    String requiredSkill;
    String requiredInterest;
    double minCgpa;

    Job(String company, String role, double minCgpa,
        String requiredSkill, String requiredInterest) {

        this.company = company;
        this.role = role;
        this.minCgpa = minCgpa;
        this.requiredSkill = requiredSkill;
        this.requiredInterest = requiredInterest;
    }

    void displayJob() {
        System.out.println("\n--- COMPANY DETAILS ---");
        System.out.println("Company: " + company);
        System.out.println("Role: " + role);
        System.out.println("Minimum CGPA: " + minCgpa);
        System.out.println("Required Skill: " + requiredSkill);
        System.out.println("Required Interest: " + requiredInterest);
    }
}

// ==========================================
// STUDENT CLASS
// ==========================================

class Student extends Person {

    double cgpa;
    String branch;
    String skill;
    String interest;

    private boolean placed = false;
    private String placedCompany = "";
    private int taskCount = 0;

    Student(String name, double cgpa, String branch,
            String skill, String interest) {

        super(name);
        this.cgpa = cgpa;
        this.branch = branch;
        this.skill = skill;
        this.interest = interest;
    }

    void checkCGPA(double minimum) throws PlacementException {

        if (cgpa < minimum) {
            throw new LowCGPAException(
                "CGPA is below the required minimum."
            );
        }
    }

    boolean isEligible(Job job) {

        try {
            checkCGPA(job.minCgpa);

        } catch (LowCGPAException e) {
            System.out.println(e.getMessage());
            return false;

        } catch (PlacementException e) {
            return false;

        } finally {
            System.out.println("Eligibility checking completed.");
        }

        return skill.equalsIgnoreCase(job.requiredSkill)
            && interest.equalsIgnoreCase(job.requiredInterest);
    }

    synchronized void recordTask(String task) {
        taskCount++;

        System.out.println(task + " for " + getName());
        System.out.println("Tasks completed: " + taskCount);
    }

    synchronized void markPlaced(String company) {
        placed = true;
        placedCompany = company;
    }

    synchronized boolean isPlaced() {
        return placed;
    }

    @Override
    void displayInfo() {

        System.out.println("\n--- STUDENT DETAILS ---");
        System.out.println("Name: " + getName());
        System.out.println("CGPA: " + cgpa);
        System.out.println("Branch: " + branch);
        System.out.println("Skill: " + skill);
        System.out.println("Interest: " + interest);

        if (placed) {
            System.out.println(
                "Placement Status: Placed at " + placedCompany
            );
        } else {
            System.out.println("Placement Status: Not Placed");
        }
    }

    @Override
    void calculatePercentage() {
        // Not required for an individual student.
    }
}

// ==========================================
// THREAD CLASS
// ==========================================

class ApplicationThread extends Thread {

    Student student;

    ApplicationThread(Student student) {
        this.student = student;
    }

    @Override
    public void run() {

        student.recordTask("Application processing started");

        try {
            Thread.sleep(500);

        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }

        Thread.yield();

        System.out.println("Application processing finished.");
    }
}

// ==========================================
// RUNNABLE INTERFACE
// ==========================================

class InterviewPreparation implements Runnable {

    Student student;

    InterviewPreparation(Student student) {
        this.student = student;
    }

    @Override
    public void run() {

        student.recordTask("Interview preparation started");

        try {
            Thread.sleep(500);

        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }

        System.out.println("Interview preparation finished.");
    }
}

// ==========================================
// DATABASE MANAGER
// Uses DBConnection.java
// ==========================================

class DatabaseManager {

    public static Connection getConnection() throws SQLException {
        return DBConnection.getConnection();
    }

    // Insert student
    public static int saveStudent(Student s) throws SQLException {

        String sql = """
            INSERT INTO students
            (name, cgpa, branch, skill, interest)
            VALUES (?, ?, ?, ?, ?)
            """;

        try (Connection con = getConnection();
             PreparedStatement ps = con.prepareStatement(
                 sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setString(1, s.getName());
            ps.setDouble(2, s.cgpa);
            ps.setString(3, s.branch);
            ps.setString(4, s.skill);
            ps.setString(5, s.interest);

            ps.executeUpdate();

            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) {
                    return rs.getInt(1);
                }
            }
        }

        throw new SQLException("Student ID was not generated.");
    }

    // Insert job
    public static int saveJob(Job job) throws SQLException {

        String sql = """
            INSERT INTO jobs
            (company, role, min_cgpa, required_skill, required_interest)
            VALUES (?, ?, ?, ?, ?)
            """;

        try (Connection con = getConnection();
             PreparedStatement ps = con.prepareStatement(
                 sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setString(1, job.company);
            ps.setString(2, job.role);
            ps.setDouble(3, job.minCgpa);
            ps.setString(4, job.requiredSkill);
            ps.setString(5, job.requiredInterest);

            ps.executeUpdate();

            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) {
                    return rs.getInt(1);
                }
            }
        }

        throw new SQLException("Job ID was not generated.");
    }

    // Save application
    public static void saveApplication(
            int studentId, int jobId) throws SQLException {

        String sql = """
            INSERT INTO applications
            (student_id, job_id, status)
            VALUES (?, ?, 'APPLIED')
            """;

        try (Connection con = getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, studentId);
            ps.setInt(2, jobId);

            ps.executeUpdate();
        }
    }

    // Update interview result
    public static void updateResult(
            int studentId, int jobId,
            boolean selected) throws SQLException {

        String sql = """
            UPDATE applications
            SET status = ?
            WHERE student_id = ? AND job_id = ?
            """;

        try (Connection con = getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(
                1, selected ? "PLACED" : "REJECTED"
            );

            ps.setInt(2, studentId);
            ps.setInt(3, jobId);

            ps.executeUpdate();
        }
    }
}

// ==========================================
// REST API
// ==========================================

class PlacementAPI {

    private static final Gson gson = new Gson();

    static void startServer() throws IOException {

        HttpServer server = HttpServer.create(
            new InetSocketAddress(8080), 0
        );

        server.createContext(
            "/api/students",
            exchange -> handleRequest(exchange, "students")
        );

        server.createContext(
            "/api/jobs",
            exchange -> handleRequest(exchange, "jobs")
        );

        server.createContext(
            "/api/applications",
            exchange -> handleRequest(exchange, "applications")
        );

        server.setExecutor(null);
        server.start();

        System.out.println(
            "REST API running at http://localhost:8080"
        );
    }

    static void handleRequest(
            HttpExchange exchange, String table) throws IOException {

        String method = exchange.getRequestMethod();

        try {

            // GET: Fetch records
            if ("GET".equalsIgnoreCase(method)) {

                String sql = "SELECT * FROM " + table;

                List<Map<String, Object>> records =
                    new ArrayList<>();

                try (Connection con = DatabaseManager.getConnection();
                     Statement st = con.createStatement();
                     ResultSet rs = st.executeQuery(sql)) {

                    ResultSetMetaData meta = rs.getMetaData();

                    while (rs.next()) {

                        Map<String, Object> row =
                            new LinkedHashMap<>();

                        for (int i = 1;
                             i <= meta.getColumnCount(); i++) {

                            row.put(
                                meta.getColumnLabel(i),
                                rs.getObject(i)
                            );
                        }

                        records.add(row);
                    }
                }

                sendResponse(
                    exchange, 200, gson.toJson(records)
                );
                return;
            }

            // POST: Add application
            if ("POST".equalsIgnoreCase(method)
                    && "applications".equals(table)) {

                Map<String, Object> data;

                try (Reader reader = new InputStreamReader(
                        exchange.getRequestBody(),
                        java.nio.charset.StandardCharsets.UTF_8)) {

                    data = gson.fromJson(reader, Map.class);
                }

                if (data == null
                        || !(data.get("student_id") instanceof Number)
                        || !(data.get("job_id") instanceof Number)) {

                    sendResponse(exchange, 400,
                        "{\"error\":\"student_id and job_id are required\"}");
                    return;
                }

                int studentId =
                    ((Number) data.get("student_id")).intValue();

                int jobId =
                    ((Number) data.get("job_id")).intValue();

                if (studentId <= 0 || jobId <= 0) {
                    sendResponse(exchange, 400,
                        "{\"error\":\"IDs must be positive numbers\"}");
                    return;
                }

                String sql = """
                    INSERT INTO applications
                    (student_id, job_id, status)
                    VALUES (?, ?, 'APPLIED')
                    """;

                try (Connection con = DatabaseManager.getConnection();
                     PreparedStatement ps = con.prepareStatement(sql)) {

                    ps.setInt(1, studentId);
                    ps.setInt(2, jobId);
                    ps.executeUpdate();
                }

                sendResponse(exchange, 201,
                    "{\"message\":\"Application created successfully\"}");
                return;
            }

            // PUT: Update application status
            if ("PUT".equalsIgnoreCase(method)
                    && "applications".equals(table)) {

                Map<String, Object> data;

                try (Reader reader = new InputStreamReader(
                        exchange.getRequestBody(),
                        java.nio.charset.StandardCharsets.UTF_8)) {

                    data = gson.fromJson(reader, Map.class);
                }

                if (data == null
                        || !(data.get("id") instanceof Number)
                        || !(data.get("status") instanceof String)) {

                    sendResponse(exchange, 400,
                        "{\"error\":\"id and status are required\"}");
                    return;
                }

                int id = ((Number) data.get("id")).intValue();

                String status = (String) data.get("status");

                if (id <= 0
                        || !Arrays.asList(
                            "APPLIED", "PLACED", "REJECTED"
                        ).contains(status)) {

                    sendResponse(exchange, 400,
                        "{\"error\":\"Invalid ID or status\"}");
                    return;
                }

                String sql =
                    "UPDATE applications SET status = ? WHERE id = ?";

                try (Connection con = DatabaseManager.getConnection();
                     PreparedStatement ps = con.prepareStatement(sql)) {

                    ps.setString(1, status);
                    ps.setInt(2, id);

                    int updated = ps.executeUpdate();

                    if (updated == 0) {
                        sendResponse(exchange, 404,
                            "{\"error\":\"Application not found\"}");
                        return;
                    }
                }

                sendResponse(exchange, 200,
                    "{\"message\":\"Application status updated\"}");
                return;
            }

            // DELETE: Delete application
            if ("DELETE".equalsIgnoreCase(method)
                    && "applications".equals(table)) {

                String query =
                    exchange.getRequestURI().getQuery();

                if (query == null
                        || !query.matches("id=[0-9]+")) {

                    sendResponse(exchange, 400,
                        "{\"error\":\"Provide a valid application id\"}");
                    return;
                }

                int id = Integer.parseInt(
                    query.substring(3)
                );

                String sql =
                    "DELETE FROM applications WHERE id = ?";

                try (Connection con = DatabaseManager.getConnection();
                     PreparedStatement ps = con.prepareStatement(sql)) {

                    ps.setInt(1, id);

                    int deleted = ps.executeUpdate();

                    if (deleted == 0) {
                        sendResponse(exchange, 404,
                            "{\"error\":\"Application not found\"}");
                        return;
                    }
                }

                sendResponse(exchange, 200,
                    "{\"message\":\"Application deleted successfully\"}");
                return;
            }

            // Unsupported method
            sendResponse(exchange, 405,
                "{\"error\":\"Method not allowed for this endpoint\"}");

        } catch (SQLException e) {

            e.printStackTrace();

            sendResponse(exchange, 500,
                "{\"error\":\"Database operation failed\"}");

        } catch (Exception e) {

            e.printStackTrace();

            sendResponse(exchange, 400,
                "{\"error\":\"Invalid request data\"}");
        }
    }

    // Send JSON response
    static void sendResponse(
            HttpExchange exchange,
            int status,
            String response) throws IOException {

        exchange.getResponseHeaders().set(
            "Content-Type",
            "application/json; charset=UTF-8"
        );

        byte[] data = response.getBytes(
            java.nio.charset.StandardCharsets.UTF_8
        );

        exchange.sendResponseHeaders(status, data.length);

        try (OutputStream os = exchange.getResponseBody()) {
            os.write(data);
        } finally {
            exchange.close();
        }
    }
}

// ==========================================
// RECRUITER CLASS
// ==========================================

class Recruiter {

    String company;
    String role;

    Recruiter(String company, String role) {
        this.company = company;
        this.role = role;
    }

    void conductInterview(
            Student student,
            Scanner sc,
            int studentId,
            int jobId) {

        System.out.println("\n--- INTERVIEW ---");
        System.out.println(
            "Interview for " + student.getName()
        );

        System.out.print(
            "Enter result (1 = Pass, 0 = Fail): "
        );

        int result = sc.nextInt();

        while (result != 0 && result != 1) {
            System.out.print("Enter only 1 or 0: ");
            result = sc.nextInt();
        }

        if (result == 1) {

            student.markPlaced(company);

            System.out.println(
                student.getName() + " selected by " + company
            );

        } else {

            System.out.println(
                student.getName() + " was not selected."
            );
        }

        if (studentId != -1 && jobId != -1) {

            try {

                DatabaseManager.updateResult(
                    studentId, jobId, result == 1
                );

                System.out.println(
                    "Result saved in database."
                );

            } catch (SQLException e) {

                System.out.println(
                    "Database update failed: " + e.getMessage()
                );
            }
        }
    }
}

// ==========================================
// PLACEMENT PROCESS INTERFACE
// ==========================================

interface PlacementProcess {

    void startProcess();

    void endProcess();
}

// ==========================================
// TPO CLASS
// ==========================================

class TPO extends Person implements PlacementProcess {

    Student student;

    TPO() {
        super("College TPO");
    }

    void addStudent(Student student) {
        this.student = student;
    }

    boolean checkEligibility(Student student, Job job) {

        System.out.println("\n--- ELIGIBILITY CHECK ---");

        if (student.isEligible(job)) {

            System.out.println(
                student.getName() + " is eligible."
            );

            return true;
        }

        System.out.println(
            student.getName() + " is NOT eligible."
        );

        System.out.println(
            "CGPA, skill or interest does not match."
        );

        return false;
    }

    @Override
    public void startProcess() {
        System.out.println(
            "\nTPO started the placement process."
        );
    }

    @Override
    public void endProcess() {
        System.out.println(
            "TPO ended the placement process."
        );
    }

    @Override
    void calculatePercentage() {

        if (student == null) {
            System.out.println("No students registered.");
            return;
        }

        int placed = student.isPlaced() ? 1 : 0;

        System.out.println("\n--- PLACEMENT REPORT ---");
        System.out.println("Total Students: 1");
        System.out.println("Students Placed: " + placed);

        System.out.println(
            "Placement Percentage: " + (placed * 100.0) + "%"
        );
    }

    @Override
    void displayInfo() {
        System.out.println("TPO: " + getName());
    }
}

// ==========================================
// MAIN CLASS
// ==========================================

public class PlacementSystem {

    public static void main(String[] args) {

        Scanner sc = new Scanner(System.in);

        // Start REST API
        try {

            PlacementAPI.startServer();

        } catch (IOException e) {

            System.out.println(
                "API server failed: " + e.getMessage()
            );
        }

        System.out.println(
            "===== COLLEGE PLACEMENT SYSTEM ====="
        );

        // Student input
        System.out.print("Student name: ");
        String name = sc.nextLine();

        System.out.print("CGPA: ");
        double cgpa = sc.nextDouble();
        sc.nextLine();

        System.out.print("Branch: ");
        String branch = sc.nextLine();

        System.out.print("Main skill: ");
        String skill = sc.nextLine();

        System.out.print("Area of interest: ");
        String interest = sc.nextLine();

        Student student = new Student(
            name, cgpa, branch, skill, interest
        );

        // Save student in database
        int studentId = -1;

        try {

            studentId = DatabaseManager.saveStudent(student);

            System.out.println(
                "Student saved in database."
            );

        } catch (SQLException e) {

            System.out.println(
                "Student database error: " + e.getMessage()
            );
        }

        // Company input
        System.out.println("\nEnter company details");

        System.out.print("Company: ");
        String company = sc.nextLine();

        System.out.print("Job role: ");
        String role = sc.nextLine();

        System.out.print("Minimum CGPA: ");
        double minCgpa = sc.nextDouble();
        sc.nextLine();

        System.out.print("Required skill: ");
        String requiredSkill = sc.nextLine();

        System.out.print("Required interest: ");
        String requiredInterest = sc.nextLine();

        Job job = new Job(
            company,
            role,
            minCgpa,
            requiredSkill,
            requiredInterest
        );

        // Save job in database
        int jobId = -1;

        try {

            jobId = DatabaseManager.saveJob(job);

            System.out.println(
                "Job saved in database."
            );

        } catch (SQLException e) {

            System.out.println(
                "Job database error: " + e.getMessage()
            );
        }

        Recruiter recruiter = new Recruiter(company, role);

        TPO tpo = new TPO();

        tpo.addStudent(student);

        tpo.startProcess();

        student.displayInfo();
        job.displayJob();

        // Eligibility checking
        if (tpo.checkEligibility(student, job)) {

            // Save application
            if (studentId != -1 && jobId != -1) {

                try {

                    DatabaseManager.saveApplication(
                        studentId, jobId
                    );

                    System.out.println(
                        "Application saved successfully."
                    );

                } catch (SQLException e) {

                    System.out.println(
                        "Application error: " + e.getMessage()
                    );
                }
            }

            // Thread class
            ApplicationThread t1 =
                new ApplicationThread(student);

            // Runnable interface
            InterviewPreparation task =
                new InterviewPreparation(student);

            Thread t2 = new Thread(task);

            System.out.println(
                "State before start: " + t1.getState()
            );

            t1.start();
            t2.start();

            try {

                t1.join();
                t2.join();

            } catch (InterruptedException e) {

                Thread.currentThread().interrupt();
            }

            System.out.println(
                "State after join: " + t1.getState()
            );

            // Interview
            recruiter.conductInterview(
                student, sc, studentId, jobId
            );
        }

        // Final result
        System.out.println("\n--- FINAL RESULT ---");

        student.displayInfo();

        tpo.calculatePercentage();

        tpo.endProcess();

        sc.close();
    }
}
