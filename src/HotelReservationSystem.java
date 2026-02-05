import java.sql.*;
import java.util.Scanner;

public class HotelReservationSystem {
    private static final String url = "jdbc:mysql://localhost:3306/hotel_db";
    private static final String username = "root";
    private static final String password = "password";

    public static void main(String[] args) throws ClassNotFoundException, SQLException, InterruptedException {

        Class.forName("com.mysql.cj.jdbc.Driver");
        Connection connection = DriverManager.getConnection(url, username, password);
        Scanner scanner;
        while (true) {
            System.out.println("HOTEL MANAGEMENT SYSTEM");
            scanner = new Scanner(System.in);
            System.out.println("1. Reserve a room");
            System.out.println("2. View Reservations");
            System.out.println("3. Get Room No.");
            System.out.println("4. Update Details");
            System.out.println("5. Delete Reservation");
            System.out.println("6. Exit");

            System.out.println("Choose an option: ");
            int choice = scanner.nextInt();

            switch (choice) {
                case 1 : {
                    reserveRoom(connection, scanner);
                    break;
                }

                case 2 : {
                    viewReservations(connection);
                    break;
                }

                case 3 : {
                    getRoomNumber(connection, scanner);
                    break;
                }

                case 4 : {
                    updateDetails(connection, scanner);
                    break;
                }

                case 5 : {
                    deleteReservation(connection, scanner);
                    break;
                }

                case 6 : {
                    exit();
                    return;
                }

                default : System.out.println("Invalid Choice");
            }
        }
    }

    private static void reserveRoom(Connection connection, Scanner scanner) throws SQLException {

        scanner.nextLine();

        System.out.println("Enter Guest Name: ");
        String guestName = scanner.nextLine();

        System.out.println("Enter Room Number: ");
        int roomNo = scanner.nextInt();
        scanner.nextLine();

        System.out.println("Enter Contact Number: ");
        String contact = scanner.nextLine();

        String query = "INSERT INTO reservations (guest_name, room_number, contact) VALUES ('"
                + guestName + "', "
                + roomNo + ", '"
                + contact + "')";

        Statement st = connection.createStatement();
        int rowsAffected = st.executeUpdate(query);

        System.out.println(rowsAffected > 0 ? "Reservation Successful" : "Reservation Failed!!!");
    }


    private static void viewReservations(Connection connection) throws SQLException {

        String sql = "SELECT reservation_id, guest_name, room_number, contact, reservation_date FROM reservations";
        Statement st = connection.createStatement();
        ResultSet rs = st.executeQuery(sql);

        System.out.println("+---------------+----------------+-------------+----------------+---------------------+");
        System.out.printf("| %-13s | %-14s | %-11s | %-14s | %-19s |%n",
                "Reservation ID", "Guest Name", "Room Number", "Contact", "Reservation Time");
        System.out.println("+---------------+----------------+-------------+----------------+---------------------+");

        boolean found = false;

        while (rs.next()) {
            found = true;

            System.out.printf("| %-13d | %-14s | %-11d | %-14s | %-19s |%n",
                    rs.getInt("reservation_id"),
                    rs.getString("guest_name"),
                    rs.getInt("room_number"),
                    rs.getString("contact"),
                    rs.getString("reservation_date")
            );
        }

        System.out.println("+---------------+----------------+-------------+----------------+---------------------+");

        if (!found) {
            System.out.println("No reservations found.");
        }
    }


    private static void getRoomNumber(Connection connection, Scanner scanner) throws SQLException {

        System.out.println("Enter Reservation ID: ");
        int reservationId = scanner.nextInt();
        scanner.nextLine(); // IMPORTANT

        System.out.println("Enter Guest Name: ");
        String guestName = scanner.nextLine().trim();

        String query = "SELECT room_number FROM reservations "
                + "WHERE reservation_id = " + reservationId
                + " AND guest_name = '" + guestName + "'";

        Statement st = connection.createStatement();
        ResultSet rs = st.executeQuery(query);

        if (rs.next()) {
            int roomNumber = rs.getInt("room_number");
            System.out.println("Room Number for Reservation ID " + reservationId +
                    " and Guest " + guestName + " is " + roomNumber);
        } else {
            System.out.println("Reservation not found for the given ID and Guest name.");
        }
    }


    private static void updateDetails(Connection connection, Scanner scanner) throws SQLException {

        System.out.println("Enter reservation ID to update: ");
        int reservationId = scanner.nextInt();
        scanner.nextLine();

        if (!reservationExists(connection, reservationId)) {
            System.out.println("Reservation not found for the given ID.");
            return;
        }

        System.out.println("Enter new guest name: ");
        String newGuestName = scanner.nextLine();

        System.out.println("Enter new room number: ");
        int newRoomNumber = scanner.nextInt();
        scanner.nextLine();

        System.out.println("Enter new contact number: ");
        String newContact = scanner.nextLine();

        String query = "UPDATE reservations SET "
                + "guest_name = '" + newGuestName + "', "
                + "room_number = " + newRoomNumber + ", "
                + "contact = '" + newContact + "' "
                + "WHERE reservation_id = " + reservationId;

        Statement st = connection.createStatement();
        int affectedRows = st.executeUpdate(query);

        System.out.println(affectedRows > 0
                ? "Reservation updated Successfully"
                : "Reservation update Failed!!!");
    }


    private static void deleteReservation(Connection connection, Scanner scanner) throws SQLException {
        System.out.println("Enter reservation ID to delete: ");
        int reservationId = scanner.nextInt();
        scanner.nextLine();

        if(!reservationExists(connection, reservationId)){
            System.out.println("Reservation not found for the given ID.");
            return;
        }

        String query = "DELETE FROM reservations WHERE reservation_id = "+ reservationId;
        Statement st = connection.createStatement();

        int affectedRows = st.executeUpdate(query);

        if (affectedRows > 0) {
            System.out.println("Reservation deleted Successful");
        }
        else{
            System.out.println("Reservation deletion Failed!!!");
        }
    }

    private static boolean reservationExists(Connection connection, int reservationId) throws SQLException
    {
        String query = "SELECT reservation_id FROM reservations WHERE reservation_id = "+ reservationId;

        Statement st = connection.createStatement();
        ResultSet rs = st.executeQuery(query);

        boolean next = rs.next();
        return next;

    }

    private static void exit() throws InterruptedException {
        System.out.print("Exiting System");
        int i=5;
        while(i!=0){
            System.out.print(".");
            Thread.sleep(450);
            i--;
        }
        System.out.println();
        System.out.println("Thank You for using Hotel Reservation System!!");
    }
}
