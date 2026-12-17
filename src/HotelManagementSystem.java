import java.sql.*;
import java.util.Scanner;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.math.BigDecimal;

public class HotelManagementSystem {

    static Scanner sc = new Scanner(System.in);

    static String url = "jdbc:mysql://localhost:3306/hotel";
    static String user = "root";
    static String password = System.getenv("DB_PASSWORD");


    static Connection con;
    static String currentRole;
    static String currentUsername;

    public static void main(String[] args) {

        try {
            con = DriverManager.getConnection(url, user, password);

            System.out.println("\n+======================================+");
            System.out.println("|        WELCOME TO HAVEN DESK         |");
            System.out.println("|       Hotel Management System        |");
            System.out.println("+======================================+");
            System.out.println("Database connected successfully.");

            initializeUserTable();
            if (!login()) {
                System.out.println("Too many invalid login attempts. Program closed.");
                return;
            }

            if (isAdmin()) {
                adminLoginOptions();
            }

            int choice;

            do {
                System.out.println("\n========== HAVEN DESK | MENU ==========");
                System.out.println("Welcome, " + currentUsername + " (" + currentRole + ")");
                System.out.println("---------------------------------------");
                if (isAdmin()) {
                    System.out.println("1. Add Room");
                    System.out.println("2. View All Rooms");
                }
                System.out.println("3. View Available Rooms");
                System.out.println("4. Register Guest");
                if (isAdmin()) System.out.println("5. View Guests");
                System.out.println("6. Book Room");
                if (isAdmin()) System.out.println("7. View Bookings");
                System.out.println("8. Check In");
                System.out.println("9. Check Out and Generate Bill");
                if (isAdmin()) {
                    System.out.println("10. View Payments");
                    System.out.println("11. Hotel Report");
                    System.out.println("12. Add Staff Member");
                    System.out.println("14. View Attendance History");
                    System.out.println("15. View Staff Details");
                    System.out.println("16. Update Staff Details");
                    System.out.println("17. Delete Staff Member");
                    System.out.println("18. Change Reception Password");
                }
                System.out.println("13. Staff Entry / Exit");
                System.out.println("0. Exit");

                System.out.print("Enter your choice: ");
                choice = sc.nextInt();
                sc.nextLine();

                try {
                    switch (choice) {
                        case 1:
                            if (!requireAdmin()) break;
                            addRoom();
                            break;
                        case 2:
                            if (!requireAdmin()) break;
                            viewRooms();
                            break;
                        case 3:
                            availableRooms();
                            break;
                        case 4:
                            registerGuest();
                            break;
                        case 5:
                            if (!requireAdmin()) break;
                            viewGuests();
                            break;
                        case 6:
                            bookRoom();
                            break;
                        case 7:
                            if (!requireAdmin()) break;
                            viewBookings();
                            break;
                        case 8:
                            checkIn();
                            break;
                        case 9:
                            checkOut();
                            break;
                        case 10:
                            if (!requireAdmin()) break;
                            viewPayments();
                            break;
                        case 11:
                            if (!requireAdmin()) break;
                            hotelReport();
                            break;
                        case 12:
                            if (!requireAdmin()) break;
                            addStaffMember();
                            break;
                        case 13:
                            staffAttendance();
                            break;
                        case 14:
                            if (!requireAdmin()) break;
                            viewAttendance();
                            break;
                        case 15:
                            if (!requireAdmin()) break;
                            viewStaffDetails();
                            break;
                        case 16:
                            if (!requireAdmin()) break;
                            updateStaffDetails();
                            break;
                        case 17:
                            if (!requireAdmin()) break;
                            deleteStaffMember();
                            break;
                        case 18:
                            if (!requireAdmin()) break;
                            changeReceptionPassword();
                            break;
                        case 0:
                            System.out.println("Thank you!");
                            break;
                        default:
                            System.out.println("Invalid Choice!");
                    }
                } catch (Exception e) {
                    System.out.println("Error: " + e.getMessage());
                }

            } while (choice != 0);

            con.close();
            sc.close();

        } catch (SQLException e) {
            System.out.println(e.getMessage());
        }
    }

    static void initializeUserTable() throws SQLException {
        String createTable = "CREATE TABLE IF NOT EXISTS hotel_users (" +
                "username VARCHAR(50) PRIMARY KEY, " +
                "password VARCHAR(100) NOT NULL, " +
                "role ENUM('STAFF', 'ADMIN') NOT NULL)";

        try (Statement st = con.createStatement()) {
            st.executeUpdate(createTable);
            st.executeUpdate("CREATE TABLE IF NOT EXISTS staff_members (" +
                    "staff_id INT AUTO_INCREMENT PRIMARY KEY, name VARCHAR(100) NOT NULL, " +
                    "job_role VARCHAR(100) NOT NULL, phone VARCHAR(30), " +
                    "salary DECIMAL(12,2), address VARCHAR(255)) ENGINE=InnoDB");
            st.executeUpdate("CREATE TABLE IF NOT EXISTS staff_attendance (" +
                    "attendance_id INT AUTO_INCREMENT PRIMARY KEY, staff_id INT NOT NULL, " +
                    "entry_time DATETIME NOT NULL, exit_time DATETIME NULL, " +
                    "FOREIGN KEY (staff_id) REFERENCES staff_members(staff_id)) ENGINE=InnoDB");
            st.executeUpdate("INSERT IGNORE INTO hotel_users VALUES " +
                    "('staff', 'staff123', 'STAFF'), " +
                    "('admin', 'admin123', 'ADMIN')");
        }
    }

    static boolean login() throws SQLException {
        String selectedRole;
        while (true) {
            System.out.println("\n===== WELCOME TO HAVEN DESK =====");
            System.out.println("1. Staff login (reception)");
            System.out.println("2. Admin login");
            System.out.print("Choose login type: ");
            String choice = sc.nextLine().trim();
            if ("1".equals(choice)) {
                selectedRole = "STAFF";
                break;
            } else if ("2".equals(choice)) {
                selectedRole = "ADMIN";
                break;
            }
            System.out.println("Please enter 1 or 2.");
        }
        String sql = selectedRole.equals("STAFF")
                ? "SELECT s.name FROM staff_members s WHERE TRIM(s.name) = ? " +
                  "AND LOWER(TRIM(s.job_role)) = 'receptionist' AND EXISTS " +
                  "(SELECT 1 FROM hotel_users u WHERE u.username = 'staff' AND u.role = 'STAFF' AND BINARY u.password = BINARY ?)"
                : "SELECT username FROM hotel_users WHERE username = ? AND BINARY password = BINARY ? AND role = 'ADMIN'";

        for (int attempt = 1; attempt <= 3; attempt++) {
            System.out.println("\n===== LOGIN (Attempt " + attempt + " of 3) =====");
            System.out.print(selectedRole.equals("STAFF") ? "Receptionist name: " : "Username: ");
            String username = sc.nextLine().trim();
            System.out.print("Password: ");
            String loginPassword = sc.nextLine();

            try (PreparedStatement ps = con.prepareStatement(sql)) {
                ps.setString(1, username);
                ps.setString(2, loginPassword);
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) {
                        currentRole = selectedRole;
                        currentUsername = rs.getString(1);
                        System.out.println("Login successful.");
                        return true;
                    }
                }
            }
            System.out.println("Invalid username or password.");
        }
        return false;
    }

    static boolean isAdmin() {
        return "ADMIN".equals(currentRole);
    }

    static void adminLoginOptions() throws SQLException {
        while (true) {
            System.out.println("\n===== ADMIN OPTIONS =====");
            System.out.println("1. Change password");
            System.out.println("2. Continue to Haven Desk");
            System.out.print("Choose an option: ");
            String choice = sc.nextLine().trim();
            if ("1".equals(choice)) {
                changeAdminPassword();
            } else if ("2".equals(choice)) {
                return;
            } else {
                System.out.println("Please enter 1 or 2.");
            }
        }
    }

    static void changeAdminPassword() throws SQLException {
        if (!requireAdmin()) return;
        System.out.print("Current password: ");
        String oldPassword = sc.nextLine();
        System.out.print("New password (at least 8 characters): ");
        String newPassword = sc.nextLine();
        System.out.print("Confirm new password: ");
        String confirmation = sc.nextLine();

        if (newPassword.length() < 8 || newPassword.length() > 100) {
            System.out.println("Password must be between 8 and 100 characters.");
            return;
        }
        if (!newPassword.equals(confirmation)) {
            System.out.println("Passwords do not match. Password unchanged.");
            return;
        }
        String sql = "UPDATE hotel_users SET password = ? WHERE username = ? " +
                "AND BINARY password = BINARY ? AND role = 'ADMIN'";
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, newPassword);
            ps.setString(2, currentUsername);
            ps.setString(3, oldPassword);
            if (ps.executeUpdate() > 0) {
                System.out.println("Password changed successfully.");
            } else {
                System.out.println("Current password is incorrect or password was unchanged.");
            }
        }
    }

    static void changeReceptionPassword() throws SQLException {
        if (!requireAdmin()) return;
        System.out.print("New shared reception password (8 to 100 characters): ");
        String newPassword = sc.nextLine();
        System.out.print("Confirm new password: ");
        String confirmation = sc.nextLine();
        if (newPassword.length() < 8 || newPassword.length() > 100) {
            System.out.println("Password must be between 8 and 100 characters.");
            return;
        }
        if (!newPassword.equals(confirmation)) {
            System.out.println("Passwords do not match. Password unchanged.");
            return;
        }
        try (PreparedStatement ps = con.prepareStatement(
                "UPDATE hotel_users SET password = ? WHERE username = 'staff' AND role = 'STAFF'")) {
            ps.setString(1, newPassword);
            if (ps.executeUpdate() > 0) {
                System.out.println("Shared reception password changed.");
            } else {
                System.out.println("Password unchanged or reception login not found.");
            }
        }
    }

    static boolean requireAdmin() {
        if (!isAdmin()) {
            System.out.println("Access denied. This option is available only to an admin/manager.");
            return false;
        }
        return true;
    }

    static void addStaffMember() throws SQLException {
        if (!requireAdmin()) return;
        System.out.print("Staff name: ");
        String name = sc.nextLine().trim();
        System.out.print("Job role (e.g. receptionist or cleaner): ");
        String role = sc.nextLine().trim();
        if (name.isEmpty() || role.isEmpty() || name.length() > 100 || role.length() > 100) {
            System.out.println("Name and role are required and must be at most 100 characters.");
            return;
        }
        System.out.print("Phone number: ");
        String phone = sc.nextLine().trim();
        System.out.print("Salary: ");
        String salaryInput = sc.nextLine().trim();
        System.out.print("Address: ");
        String address = sc.nextLine().trim();
        if (phone.isEmpty() || phone.length() > 30 || address.isEmpty() || address.length() > 255) {
            System.out.println("Phone and address are required (maximum 30 and 255 characters).");
            return;
        }
        BigDecimal salary;
        try {
            salary = new BigDecimal(salaryInput);
            if (salary.signum() < 0 || salary.scale() > 2 || salary.compareTo(new BigDecimal("9999999999.99")) > 0) {
                throw new NumberFormatException();
            }
        } catch (NumberFormatException e) {
            System.out.println("Enter a valid non-negative salary with at most two decimal places.");
            return;
        }
        try (PreparedStatement ps = con.prepareStatement(
                "INSERT INTO staff_members (name, job_role, phone, salary, address) VALUES (?, ?, ?, ?, ?)", Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, name);
            ps.setString(2, role);
            ps.setString(3, phone);
            ps.setBigDecimal(4, salary);
            ps.setString(5, address);
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) System.out.println("Staff member added. ID: " + keys.getInt(1));
            }
        }
    }

    static void viewStaffDetails() throws SQLException {
        if (!requireAdmin()) return;
        try (Statement st = con.createStatement(); ResultSet rs = st.executeQuery(
                "SELECT staff_id, name, job_role, phone, salary, address FROM staff_members ORDER BY staff_id")) {
            System.out.println("\n===== STAFF DETAILS =====");
            while (rs.next()) {
                System.out.println(rs.getInt("staff_id") + " | " + rs.getString("name") + " | " +
                        rs.getString("job_role") + " | Phone: " + rs.getString("phone") +
                        " | Salary: " + rs.getBigDecimal("salary") + " | Address: " + rs.getString("address"));
            }
        }
    }

    static int readStaffId() {
        System.out.print("Staff ID: ");
        try {
            int id = Integer.parseInt(sc.nextLine().trim());
            if (id > 0) return id;
        } catch (NumberFormatException ignored) {
            // Report invalid input below.
        }
        System.out.println("Enter a valid positive staff ID.");
        return -1;
    }

    static void updateStaffDetails() throws SQLException {
        if (!requireAdmin()) return;
        int id = readStaffId();
        if (id < 0) return;
        try (PreparedStatement ps = con.prepareStatement("SELECT 1 FROM staff_members WHERE staff_id = ?")) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    System.out.println("Staff member not found.");
                    return;
                }
            }
        }
        System.out.println("Leave a field blank to keep its current value.");
        System.out.print("New name: ");
        String name = sc.nextLine().trim();
        System.out.print("New job role: ");
        String role = sc.nextLine().trim();
        System.out.print("New phone: ");
        String phone = sc.nextLine().trim();
        System.out.print("New salary: ");
        String salaryText = sc.nextLine().trim();
        System.out.print("New address: ");
        String address = sc.nextLine().trim();
        if (name.length() > 100 || role.length() > 100 || phone.length() > 30 || address.length() > 255) {
            System.out.println("A field exceeds its maximum length; no changes saved.");
            return;
        }
        BigDecimal salary = null;
        if (!salaryText.isEmpty()) {
            try {
                salary = new BigDecimal(salaryText);
                if (salary.signum() < 0 || salary.scale() > 2 || salary.compareTo(new BigDecimal("9999999999.99")) > 0) {
                    throw new NumberFormatException();
                }
            } catch (NumberFormatException e) {
                System.out.println("Enter a non-negative salary with at most two decimal places.");
                return;
            }
        }
        String sql = "UPDATE staff_members SET name = COALESCE(?, name), job_role = COALESCE(?, job_role), " +
                "phone = COALESCE(?, phone), salary = COALESCE(?, salary), address = COALESCE(?, address) WHERE staff_id = ?";
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, name.isEmpty() ? null : name);
            ps.setString(2, role.isEmpty() ? null : role);
            ps.setString(3, phone.isEmpty() ? null : phone);
            ps.setBigDecimal(4, salary);
            ps.setString(5, address.isEmpty() ? null : address);
            ps.setInt(6, id);
            System.out.println(ps.executeUpdate() > 0 ? "Staff details updated." : "No changes made or staff member no longer exists.");
        }
    }

    static void deleteStaffMember() throws SQLException {
        if (!requireAdmin()) return;
        int id = readStaffId();
        if (id < 0) return;
        String name;
        try (PreparedStatement ps = con.prepareStatement("SELECT name FROM staff_members WHERE staff_id = ?")) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    System.out.println("Staff member not found.");
                    return;
                }
                name = rs.getString(1);
            }
        }
        System.out.print("Delete " + name + " (ID " + id + ")? Type yes to confirm: ");
        if (!"yes".equalsIgnoreCase(sc.nextLine().trim())) {
            System.out.println("Deletion cancelled.");
            return;
        }
        // Keep attendance history: the foreign key also protects against concurrent entries.
        String sql = "DELETE FROM staff_members WHERE staff_id = ? AND NOT EXISTS " +
                "(SELECT 1 FROM staff_attendance WHERE staff_id = ?)";
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, id);
            ps.setInt(2, id);
            if (ps.executeUpdate() > 0) {
                System.out.println("Staff member deleted.");
            } else {
                System.out.println("Cannot delete: staff member has attendance history or no longer exists.");
            }
        } catch (SQLIntegrityConstraintViolationException e) {
            System.out.println("Cannot delete: staff member has attendance history.");
        }
    }

    static void staffAttendance() throws SQLException {
        System.out.println("\n===== STAFF ENTRY / EXIT =====");
        try (Statement st = con.createStatement(); ResultSet rs = st.executeQuery(
                "SELECT staff_id, name, job_role FROM staff_members ORDER BY name, staff_id")) {
            while (rs.next()) {
                System.out.println(rs.getInt(1) + " | " + rs.getString(2) + " | " + rs.getString(3));
            }
        }
        System.out.print("Staff ID: ");
        String idText = sc.nextLine().trim();
        int staffId;
        try {
            staffId = Integer.parseInt(idText);
        } catch (NumberFormatException e) {
            System.out.println("Invalid staff ID.");
            return;
        }
        System.out.print("Enter 1 for entry or 2 for exit: ");
        String action = sc.nextLine().trim();
        if (!action.equals("1") && !action.equals("2")) {
            System.out.println("Invalid action.");
            return;
        }
        con.setAutoCommit(false);
        try {
            try (PreparedStatement ps = con.prepareStatement("SELECT staff_id FROM staff_members WHERE staff_id = ? FOR UPDATE")) {
                ps.setInt(1, staffId);
                try (ResultSet rs = ps.executeQuery()) {
                    if (!rs.next()) {
                        con.rollback();
                        System.out.println("Staff member not found.");
                        return;
                    }
                }
            }
            Integer openId = null;
            try (PreparedStatement ps = con.prepareStatement(
                    "SELECT attendance_id FROM staff_attendance WHERE staff_id = ? AND exit_time IS NULL FOR UPDATE")) {
                ps.setInt(1, staffId);
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) openId = rs.getInt(1);
                }
            }
            if (action.equals("1") && openId == null) {
                try (PreparedStatement ps = con.prepareStatement(
                        "INSERT INTO staff_attendance (staff_id, entry_time) VALUES (?, NOW())")) {
                    ps.setInt(1, staffId);
                    ps.executeUpdate();
                }
                con.commit();
                System.out.println("Entry recorded.");
            } else if (action.equals("2") && openId != null) {
                try (PreparedStatement ps = con.prepareStatement(
                        "UPDATE staff_attendance SET exit_time = NOW() WHERE attendance_id = ?")) {
                    ps.setInt(1, openId);
                    ps.executeUpdate();
                }
                con.commit();
                System.out.println("Exit recorded.");
            } else {
                con.rollback();
                System.out.println(action.equals("1") ? "Staff member is already inside." : "No open entry found for this staff member.");
            }
        } catch (SQLException e) {
            con.rollback();
            throw e;
        } finally {
            con.setAutoCommit(true);
        }
    }

    static void viewAttendance() throws SQLException {
        if (!requireAdmin()) return;
        String sql = "SELECT s.staff_id, s.name, s.job_role, a.entry_time, a.exit_time " +
                "FROM staff_attendance a JOIN staff_members s ON s.staff_id = a.staff_id " +
                "ORDER BY a.entry_time DESC, a.attendance_id DESC";
        try (Statement st = con.createStatement(); ResultSet rs = st.executeQuery(sql)) {
            System.out.println("\n===== STAFF ATTENDANCE HISTORY =====");
            while (rs.next()) {
                Timestamp exit = rs.getTimestamp("exit_time");
                System.out.println(rs.getInt("staff_id") + " | " + rs.getString("name") + " | " +
                        rs.getString("job_role") + " | Entry: " + rs.getTimestamp("entry_time") +
                        " | Exit: " + (exit == null ? "Still inside" : exit));
            }
        }
    }

    // 1. ADD ROOM

    static void addRoom() throws SQLException {

        System.out.print("Enter Room Number: ");
        int roomId = sc.nextInt();
        sc.nextLine();

        System.out.print("Enter Room Type: ");
        String type = sc.nextLine();

        System.out.print("Enter Price Per Night: ");
        double price = sc.nextDouble();

        if (price <= 0 || roomId <= 0) {
            System.out.println("Invalid room details!");
            return;
        }

        String sql = "INSERT INTO rooms VALUES (?, ?, ?, 'Available')";

        try (PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, roomId);
            ps.setString(2, type);
            ps.setDouble(3, price);

            ps.executeUpdate();

            System.out.println("Room Added Successfully!");
        }
    }

    // 2. VIEW ALL ROOMS

    static void viewRooms() throws SQLException {

        String sql = "SELECT * FROM rooms";

        try (Statement st = con.createStatement();
             ResultSet rs = st.executeQuery(sql)) {

            System.out.println("\n===== ALL ROOMS =====");

            while (rs.next()) {

                System.out.println(
                        rs.getInt("room_id") + " | " +
                                rs.getString("room_type") + " | Rs. " +
                                rs.getDouble("price") + " | " +
                                rs.getString("status")
                );
            }
        }
    }

    // 3. VIEW AVAILABLE ROOMS

    static void availableRooms() throws SQLException {

        String sql = "SELECT * FROM rooms WHERE status = 'Available'";

        try (Statement st = con.createStatement();
             ResultSet rs = st.executeQuery(sql)) {

            System.out.println("\n===== AVAILABLE ROOMS =====");

            while (rs.next()) {

                System.out.println(
                        rs.getInt("room_id") + " | " +
                                rs.getString("room_type") + " | Rs. " +
                                rs.getDouble("price")
                );
            }
        }
    }

    // 4. REGISTER GUEST

    static void registerGuest() throws SQLException {

        System.out.print("Enter Guest Name: ");
        String name = sc.nextLine();

        System.out.print("Enter Phone Number: ");
        String phone = sc.nextLine();

        System.out.print("Enter ID Proof: ");
        String idProof = sc.nextLine();

        String sql = "INSERT INTO guests(name, phone, id_proof) VALUES (?, ?, ?)";

        try (PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, name);
            ps.setString(2, phone);
            ps.setString(3, idProof);

            ps.executeUpdate();

            System.out.println("Guest Registered Successfully!");
        }
    }

    // 5. VIEW GUESTS

    static void viewGuests() throws SQLException {

        String sql = "SELECT * FROM guests";

        try (Statement st = con.createStatement();
             ResultSet rs = st.executeQuery(sql)) {

            System.out.println("\n===== GUEST DETAILS =====");

            while (rs.next()) {

                System.out.println(
                        rs.getInt("guest_id") + " | " +
                                rs.getString("name") + " | " +
                                rs.getString("phone") + " | " +
                                rs.getString("id_proof")
                );
            }
        }
    }

    // 6. BOOK ROOM

    static void bookRoom() throws SQLException {

        availableRooms();

        System.out.print("Enter Guest ID: ");
        int guestId = sc.nextInt();

        String guestLookup = "SELECT 1 FROM guests WHERE guest_id = ?";
        try (PreparedStatement ps = con.prepareStatement(guestLookup)) {
            ps.setInt(1, guestId);

            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    System.out.println("Guest ID " + guestId + " does not exist. Add the guest before booking a room.");
                    return;
                }
            }
        }

        System.out.print("Enter Room Number: ");
        int roomId = sc.nextInt();
        sc.nextLine();

        System.out.print("Enter Check In Date (YYYY-MM-DD): ");
        String checkIn = sc.nextLine();

        System.out.print("Enter Check Out Date (YYYY-MM-DD): ");
        String checkOut = sc.nextLine();

        LocalDate start = LocalDate.parse(checkIn);
        LocalDate end = LocalDate.parse(checkOut);

        if (start.isBefore(LocalDate.now()) || !end.isAfter(start)) {
            System.out.println("Invalid Booking Dates!");
            return;
        }

        con.setAutoCommit(false);

        try {

            String update = "UPDATE rooms SET status = 'Reserved' " +
                    "WHERE room_id = ? AND status = 'Available'";

            try (PreparedStatement ps = con.prepareStatement(update)) {

                ps.setInt(1, roomId);

                if (ps.executeUpdate() == 0) {
                    con.rollback();
                    System.out.println("Room Not Available!");
                    return;
                }
            }

            String sql = "INSERT INTO bookings " +
                    "(guest_id, room_id, check_in, check_out, status) " +
                    "VALUES (?, ?, ?, ?, 'Reserved')";

            try (PreparedStatement ps = con.prepareStatement(sql)) {

                ps.setInt(1, guestId);
                ps.setInt(2, roomId);
                ps.setDate(3, Date.valueOf(start));
                ps.setDate(4, Date.valueOf(end));

                ps.executeUpdate();
            }

            con.commit();

            System.out.println("Room Booked Successfully!");

        } catch (SQLException e) {

            con.rollback();
            throw e;

        } finally {

            con.setAutoCommit(true);
        }
    }

    // 7. VIEW BOOKINGS

    static void viewBookings() throws SQLException {

        String sql = "SELECT b.booking_id, g.name, b.room_id, " +
                "b.check_in, b.check_out, b.status, b.actual_check_in, " +
                "CASE WHEN DATE(b.actual_check_in) = b.check_in AND TIME(b.actual_check_in) < '11:00:00' THEN 'Early' " +
                "WHEN b.actual_check_in IS NOT NULL THEN 'Regular' ELSE 'Not checked in' END AS check_in_type " +
                "FROM bookings b JOIN guests g " +
                "ON b.guest_id = g.guest_id";

        try (Statement st = con.createStatement();
             ResultSet rs = st.executeQuery(sql)) {

            System.out.println("\n===== BOOKINGS =====");

            while (rs.next()) {

                System.out.println(
                        rs.getInt("booking_id") + " | " +
                                rs.getString("name") + " | Room: " +
                                rs.getInt("room_id") + " | " +
                                rs.getDate("check_in") + " | " +
                                rs.getDate("check_out") + " | " +
                                rs.getString("status") + " | Actual check-in: " +
                                rs.getTimestamp("actual_check_in") + " | " + rs.getString("check_in_type")
                );
            }
        }
    }

    // 8. CHECK IN

    static void checkIn() throws SQLException {

        System.out.print("Enter Booking ID: ");
        int bookingId = sc.nextInt();

        String sql = "UPDATE bookings b JOIN rooms r " +
                "ON b.room_id = r.room_id " +
                "SET b.status = 'Checked In', b.actual_check_in = NOW(), r.status = 'Occupied' " +
                "WHERE b.booking_id = ? AND b.status = 'Reserved' " +
                "AND CURDATE() >= b.check_in " +
                "AND CURDATE() < b.check_out";

        try (PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, bookingId);

            if (ps.executeUpdate() > 0) {
                System.out.println("Check In Successful! Actual time recorded. Check-ins before 11:00 AM are marked early.");
            } else {
                System.out.println("Invalid Booking or Check In Date!");
            }
        }
    }

    // 9. CHECK OUT AND BILL GENERATION

    static void checkOut() throws SQLException {

        System.out.print("Enter Booking ID: ");
        int bookingId = sc.nextInt();

        con.setAutoCommit(false);

        try {

            String sql = "SELECT b.room_id, b.check_in, b.check_out, " +
                    "r.price, g.name FROM bookings b " +
                    "JOIN rooms r ON b.room_id = r.room_id " +
                    "JOIN guests g ON b.guest_id = g.guest_id " +
                    "WHERE b.booking_id = ? " +
                    "AND b.status = 'Checked In' FOR UPDATE";

            int roomId;
            String name;
            double price;
            long days;

            try (PreparedStatement ps = con.prepareStatement(sql)) {

                ps.setInt(1, bookingId);

                try (ResultSet rs = ps.executeQuery()) {

                    if (!rs.next()) {

                        con.rollback();

                        System.out.println("Invalid Booking!");
                        return;
                    }

                    roomId = rs.getInt("room_id");
                    name = rs.getString("name");
                    price = rs.getDouble("price");

                    LocalDate start = rs.getDate("check_in").toLocalDate();
                    LocalDate end = rs.getDate("check_out").toLocalDate();

                    days = ChronoUnit.DAYS.between(start, end);
                }
            }

            System.out.print("Enter Extra Food/Service Charges: ");
            double extra = sc.nextDouble();

            if (extra < 0) {
                con.rollback();
                System.out.println("Invalid Extra Charges!");
                return;
            }

            double total = (days * price) + extra;

            System.out.println("\n========== HOTEL BILL ==========");
            System.out.println("Guest Name: " + name);
            System.out.println("Room Number: " + roomId);
            System.out.println("Total Nights: " + days);
            System.out.println("Price Per Night: Rs. " + price);
            System.out.println("Room Charges: Rs. " + (days * price));
            System.out.println("Extra Charges: Rs. " + extra);
            System.out.printf("Total Amount: Rs. %.2f%n", total);
            System.out.println("================================");

            System.out.print("Confirm Payment (yes/no): ");
            String confirm = sc.next();

            if (!confirm.equalsIgnoreCase("yes")) {
                con.rollback();
                System.out.println("Checkout Cancelled!");
                return;
            }

            String payment = "INSERT INTO payments " +
                    "(booking_id, amount, pay_date) " +
                    "VALUES (?, ?, CURDATE())";

            try (PreparedStatement ps = con.prepareStatement(payment)) {

                ps.setInt(1, bookingId);
                ps.setDouble(2, total);

                ps.executeUpdate();
            }

            String booking = "UPDATE bookings SET status = 'Checked Out' " +
                    "WHERE booking_id = ?";

            try (PreparedStatement ps = con.prepareStatement(booking)) {

                ps.setInt(1, bookingId);
                ps.executeUpdate();
            }

            String room = "UPDATE rooms SET status = 'Available' " +
                    "WHERE room_id = ?";

            try (PreparedStatement ps = con.prepareStatement(room)) {

                ps.setInt(1, roomId);
                ps.executeUpdate();
            }

            con.commit();

            System.out.println("Payment Successful!");
            System.out.println("Check Out Successful!");

        } catch (Exception e) {

            con.rollback();
            throw e;

        } finally {

            con.setAutoCommit(true);
        }
    }

    // 10. VIEW PAYMENTS

    static void viewPayments() throws SQLException {

        String sql = "SELECT * FROM payments";

        try (Statement st = con.createStatement();
             ResultSet rs = st.executeQuery(sql)) {

            System.out.println("\n===== PAYMENT HISTORY =====");

            while (rs.next()) {

                System.out.println(
                        "Payment ID: " + rs.getInt("payment_id") +
                                " | Booking ID: " + rs.getInt("booking_id") +
                                " | Rs. " + rs.getDouble("amount") +
                                " | " + rs.getDate("pay_date")
                );
            }
        }
    }

    // 11. HOTEL REPORT

    static void hotelReport() throws SQLException {

        try (Statement st = con.createStatement()) {

            System.out.println("\n===== HOTEL REPORT =====");

            try (ResultSet rs = st.executeQuery(
                    "SELECT status, COUNT(*) AS total FROM rooms GROUP BY status")) {

                while (rs.next()) {

                    System.out.println(
                            rs.getString("status") +
                                    " Rooms: " + rs.getInt("total")
                    );
                }
            }

            try (ResultSet rs = st.executeQuery(
                    "SELECT COUNT(*) FROM guests")) {

                if (rs.next()) {
                    System.out.println("Total Guests: " + rs.getInt(1));
                }
            }

            try (ResultSet rs = st.executeQuery(
                    "SELECT COALESCE(SUM(amount), 0) FROM payments")) {

                if (rs.next()) {
                    System.out.println("Total Revenue: Rs. " + rs.getDouble(1));
                }
            }
        }
    }
}
