import javax.swing.plaf.nimbus.State;
import java.sql.*;
import java.util.Scanner;

//TIP To <b>Run</b> code, press <shortcut actionId="Run"/> or
// click the <icon src="AllIcons.Actions.Execute"/> icon in the gutter.
public class Main {

    private static final String url = "jdbc:mysql://localhost:3306/hotel_db";
    private static final String username = "root";
    private static final String password = "Mysql@1234#";
    public static void main(String[] args) throws ClassNotFoundException, SQLException {
        // This try and catch block for Drivers:
       try{
          Class.forName("com.mysql.cj.jdbc.Driver");
           System.out.println("Driver connection successfully!");
       } catch(ClassNotFoundException e){
           System.out.println(e.getMessage());
       }

       // This try and catch block for Database connection:
       try{
           Connection connection = DriverManager.getConnection(url, username, password);
           System.out.println("Database Connection successfully!");
//           Statement statement = connection.createStatement();
           Scanner sc = new Scanner(System.in);
           while(true){
               System.out.println();
               System.out.println("==== HOTEL MANAGEMENT SYSTEM ====");
               System.out.println("1. Reserve a room");
               System.out.println("2. View Reservation");
               System.out.println("3. Get Room Number");
               System.out.println("4. Update Reservation");
               System.out.println("5. Delete Reservation");
               System.out.println("0. Exit");
               System.out.println("Choose an Option: ");
               int choice = sc.nextInt();
               sc.nextLine();
               switch (choice){
                   case 1:
                       reserveRoom(connection, sc);
                       break;
                   case 2:
                       viewReservation(connection);
                       break;
                   case 3:
                       getRoomNumber(connection, sc);
                       break;
                   case 4:
                       updateReservation(connection, sc);
                       break;
                   case 5:
                       deletReservation(connection, sc);
                       break;
                   case 0:
                       exit();
                       sc.close();
                       return;
                   default:
                       System.out.println("Invalid Choice");
               }
           }
       } catch(SQLException e){
           System.out.println(e.getMessage());
       } catch(InterruptedException e){
           throw new RuntimeException(e);
       }
    }

    private static void reserveRoom(Connection connection, Scanner sc){
        System.out.println("Enter Guest Name");
        String guestName = sc.nextLine();
        System.out.println("Enter Room Number");
        int roomNo = sc.nextInt();
        sc.nextLine();
        System.out.println("Enter Contact Number");
        String contactNo = sc.next();

//        String query = "INSERT INTO reservation (guest_name, room_number, contact_number) VALUES(+guestName+, '+roomNo+', '+contactNo+')";
        String query = "INSERT INTO reservation (guest_name, room_number, contact_number) VALUES ('"
                + guestName + "', " + roomNo + ", '" + contactNo + "')";

        try(Statement statement = connection.createStatement()){
            int rowsAffected = statement.executeUpdate(query);
            if(rowsAffected > 0){
                System.out.println("Reservation Successful!");
            } else {
                System.out.println("Reservation failed");
            }
        } catch(SQLException e){
            System.out.println(e.getMessage());
        }
    }

    private static void viewReservation(Connection connection) throws SQLException {
        String query = "SELECT reservation_id, guest_name, room_number, contact_number, reservation_date FROM reservation;";

        try(Statement statement = connection.createStatement()){
            ResultSet result = statement.executeQuery(query);
            System.out.println("Current Reservations");
            System.out.println("+----------------+-------------+----------------+--------------------+-----------------------+");
            System.out.println("| Reservation ID | Guest       | Room Number    | Contact Number     | Reservation Date      |");
            System.out.println("+----------------+-------------+----------------+--------------------+-----------------------+");

            while(result.next()){
                int reservationId = result.getInt("reservation_id");
                String guestName = result.getString("guest_name");
                int roomNumber = result.getInt("room_number");
                String contactNumber = result.getString("contact_number");
                String reservation_date = result.getString("reservation_date").toString();

                System.out.printf("| %-14d | | %-15s | %-13d | | %-20s | %-19s   |\n",
                        reservationId, guestName, roomNumber, contactNumber, reservation_date);

            }
            System.out.println("+----------------+------------+------------+----------------+-----------+---------------------+");
        } catch (SQLException e){
            System.out.println(e.getMessage());
        }
    }

    private static void getRoomNumber(Connection connection, Scanner sc){
        try{
            System.out.println("Enter reservation id");
            int reservationID = sc.nextInt();
            sc.nextLine();
            System.out.println("Enter guest name");
            String guestName = sc.nextLine();

            String query = "SELECT room_number from reservation WHERE reservation_id = "+reservationID+" AND guest_name = '"+guestName+"';";

            try(Statement statement = connection.createStatement()){
               ResultSet result = statement.executeQuery(query);

               if(result.next()){
                   int roomNumber = result.getInt("room_number");
                   System.out.println("Room Number for reservation ID " + reservationID + " and guest " + guestName + " is : " + roomNumber );
               } else {
                   System.out.println("Reservation not found for the given ID and guest name.");
               }
            }
        } catch(SQLException e){
            System.out.println(e.getMessage());
        }
    }

    private static void updateReservation(Connection connection, Scanner sc){
        try{
            System.out.println("Enter Reservation ID to Update");
            int reservationId = sc.nextInt();
            sc.nextLine();

            if(!reservationExist(connection, reservationId)){
                System.out.println("Reservation not found for the given reservationID.");
                return ;
            }

            System.out.println("Enter new guest name");
            String newguestName = sc.nextLine();
            System.out.println("Enter new Room Number");
            int newroomNumber = sc.nextInt();
            sc.nextLine();
            System.out.println("Enter new contact number");
            String newcontactNumber = sc.nextLine();

            String query = "UPDATE reservation SET guest_name = '"+newguestName+"', room_number = "+newroomNumber+", contact_number =  '"+newcontactNumber+"' WHERE reservation_id = "+reservationId+";";

            try(Statement statement = connection.createStatement()){
                int rowaffected = statement.executeUpdate(query);

                if(rowaffected > 0){
                    System.out.println("Reservation Update successfully!");
                } else {
                    System.out.println("Reservation Updation Failed!");
                }
            }

        } catch(SQLException e){
            System.out.println(e.getMessage());
        }
    }

    private static void deletReservation(Connection connection, Scanner sc){
        try{
            System.out.println("Enter Reservation ID");
            int reservationId = sc.nextInt();

            if(!reservationExist(connection, reservationId)){
                System.out.println("Reservation not found for given reservation ID");
                return;
            }

            String query = "DELETE from reservation WHERE reservation_id =" +reservationId;

            try(Statement statement = connection.createStatement()){
               int rowsaffected = statement.executeUpdate(query);

               if(rowsaffected > 0){
                   System.out.println("Reservation deleted successfully");
               } else {
                   System.out.println("Deletion failed!");
               }
            }
        } catch(SQLException e){
            System.out.println(e.getMessage());
        }

    }

    private static boolean reservationExist(Connection connection, int reservationId){
        try{
            String query = "SELECT reservation_id FROM reservation WHERE reservation_id =" +reservationId;

            try(Statement statement = connection.createStatement();
                ResultSet result = statement.executeQuery(query)){

                return result.next();
            }
        } catch(SQLException e){
            e.printStackTrace();
            return false;
        }
    }

    private static void exit() throws InterruptedException{
        System.out.print("Exiting System");
        int i = 5;
        while(i != 0){
            System.out.print(".");
            Thread.sleep(300);
            i--;
        }
        System.out.println();
        System.out.println("Thank you for using hotel reservation system!!!");
    }


}