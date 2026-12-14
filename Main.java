import java.sql.*;
import java.util.Scanner;
public class Main {
    static Scanner sc = new Scanner(System.in);
    static void vehicleEntry() {
        try (Connection con = DBConnection.getConnection()) {
            System.out.print("Enter Vehicle Number: ");
            String number = sc.nextLine().toUpperCase();
            System.out.print("Enter Vehicle Type (Bike/Car): ");
            String type = sc.nextLine();
            String sql = "INSERT INTO vehicles(vehicle_number, vehicle_type) VALUES (?, ?)";
            PreparedStatement ps = con.prepareStatement(sql);
            ps.setString(1, number);
            ps.setString(2, type);
            ps.executeUpdate();
            System.out.println("Vehicle Added Successfully!");
        } catch (Exception e) {
            System.out.println("Error: " + e.getMessage());
        }
    }
    static void viewVehicles() {
        try (Connection con = DBConnection.getConnection()) {
            Statement st = con.createStatement();
            ResultSet rs = st.executeQuery(
                "SELECT * FROM vehicles WHERE status='PARKED'"
            );
            System.out.println("\n--- PARKED VEHICLES ---");
            while (rs.next()) {
                System.out.println("ID: " + rs.getInt("id"));
                System.out.println("Vehicle: " + rs.getString("vehicle_number"));
                System.out.println("Type: " + rs.getString("vehicle_type"));
                System.out.println("Entry: " + rs.getTimestamp("entry_time"));
                System.out.println("-------------------------");
            }
        } catch (Exception e) {
            System.out.println("Error: " + e.getMessage());
        }
    }
    static void vehicleExit() {
        try (Connection con = DBConnection.getConnection()) {
            System.out.print("Enter Vehicle Number: ");
            String number = sc.nextLine().toUpperCase();
            String sql = "SELECT * FROM vehicles WHERE vehicle_number=? AND status='PARKED'";
            PreparedStatement ps = con.prepareStatement(sql);
            ps.setString(1, number);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                int id = rs.getInt("id");
                Timestamp entry = rs.getTimestamp("entry_time");
                long minutes = (System.currentTimeMillis() - entry.getTime()) / 60000;
                long hours = Math.max(1, (minutes + 59) / 60);
                String type = rs.getString("vehicle_type");
                int rate = type.equalsIgnoreCase("Bike") ? 10 : 20;
                long fee = hours * rate;
                String update = "UPDATE vehicles SET exit_time=NOW(), parking_fee=?, status='EXITED' WHERE id=?";
                PreparedStatement ups = con.prepareStatement(update);
                ups.setLong(1, fee);
                ups.setInt(2, id);
                ups.executeUpdate();
                System.out.println("Vehicle Exit Successful!");
                System.out.println("Parking Duration: " + hours + " Hours");
                System.out.println("Parking Fee: Rs." + fee);
            } else {
                System.out.println("Vehicle Not Found!");
            }
        } catch (Exception e) {
            System.out.println("Error: " + e.getMessage());
        }
    }
    static void availableSlots() {
        try (Connection con = DBConnection.getConnection()) {
            Statement st = con.createStatement();
            ResultSet rs = st.executeQuery(
                "SELECT COUNT(*) FROM vehicles WHERE status='PARKED'"
            );
            rs.next();
            int occupied = rs.getInt(1);
            System.out.println("Total Slots: 10");
            System.out.println("Occupied Slots: " + occupied);
            System.out.println("Available Slots: " + (10 - occupied));
        } catch (Exception e) {
            System.out.println("Error: " + e.getMessage());
        }
    }
    public static void main(String[] args) {
        int choice;
        do {
            System.out.println("\n===== VEHICLE PARKING MANAGEMENT =====");
            System.out.println("1. Vehicle Entry");
            System.out.println("2. Vehicle Exit");
            System.out.println("3. View Parked Vehicles");
            System.out.println("4. Available Slots");
            System.out.println("5. Exit");
            System.out.print("Enter Choice: ");
            choice = Integer.parseInt(sc.nextLine());
            switch (choice) {
                case 1:
                    vehicleEntry();
                    break;
                case 2:
                    vehicleExit();
                    break;
                case 3:
                    viewVehicles();
                    break;
                case 4:
                    availableSlots();
                    break;
                case 5:
                    System.out.println("Thank You!");
                    break;
                default:
                    System.out.println("Invalid Choice!");
            }
        } while (choice != 5);
        sc.close();
    }
}