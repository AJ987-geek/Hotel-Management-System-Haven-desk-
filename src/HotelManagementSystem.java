import java.sql.*;
import java.util.Scanner;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

public class HotelManagementSystem {

    static Scanner sc = new Scanner(System.in);

    static String url = "jdbc:mysql://localhost:3306/hotel";
    static String user = "root";
    static String password = System.getenv("DB_PASSWORD");


    static Connection con;

    public static void main(String[] args) {

        try {
            con = DriverManager.getConnection(url, user, password);

            System.out.println("Database Connected Successfully!");

            int choice;

            do {
                System.out.println("\n===== HOTEL MANAGEMENT SYSTEM =====");
                System.out.println("1. Add Room");
                System.out.println("2. View All Rooms");
                System.out.println("3. View Available Rooms");
                System.out.println("4. Register Guest");
                System.out.println("5. View Guests");
                System.out.println("6. Book Room");
                System.out.println("7. View Bookings");
                System.out.println("8. Check In");
                System.out.println("9. Check Out and Generate Bill");
                System.out.println("10. View Payments");
                System.out.println("11. Hotel Report");
                System.out.println("0. Exit");

                System.out.print("Enter your choice: ");
                choice = sc.nextInt();
                sc.nextLine();

                try {
                    switch (choice) {
                        case 1:
                            addRoom();
                            break;
                        case 2:
                            viewRooms();
                            break;
                        case 3:
                            availableRooms();
                            break;
                        case 4:
                            registerGuest();
                            break;
                        case 5:
                            viewGuests();
                            break;
                        case 6:
                            bookRoom();
                            break;
                        case 7:
                            viewBookings();
                            break;
                        case 8:
                            checkIn();
                            break;
                        case 9:
                            checkOut();
                            break;
                        case 10:
                            viewPayments();
                            break;
                        case 11:
                            hotelReport();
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
                "b.check_in, b.check_out, b.status " +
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
                                rs.getString("status")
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
                "SET b.status = 'Checked In', r.status = 'Occupied' " +
                "WHERE b.booking_id = ? AND b.status = 'Reserved' " +
                "AND CURDATE() >= b.check_in " +
                "AND CURDATE() < b.check_out";

        try (PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, bookingId);

            if (ps.executeUpdate() > 0) {
                System.out.println("Check In Successful!");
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
