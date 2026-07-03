import java.sql.*;
import java.util.Scanner;

public class Main {
    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        double totalBill = 0.0;

        try {
            // 1. Database Connection
            Class.forName("com.mysql.cj.jdbc.Driver");
            Connection con = DriverManager.getConnection("jdbc:mysql://localhost:3306/bookstore", "root", "root");

            System.out.println("--- Welcome to Kavi Book Store ---");

            int choice = 0;
            while (choice != 2) {
                System.out.print("\n====== MAIN MENU ======\n1. Start Shopping\n2. Exit & Bill\nEnter choice: ");
                choice = sc.nextInt();

                switch (choice) {
                    case 1:
                        // STEP 1: Saare Authors dikhao (Ekdum Basic Query)
                        String authorQuery = "SELECT * FROM authors";
                        PreparedStatement pst1 = con.prepareStatement(authorQuery);
                        ResultSet rs1 = pst1.executeQuery();

                        System.out.println("\n--- Available Authors ---");
                        while (rs1.next()) {
                            System.out.println(rs1.getInt("author_id") + ". " + rs1.getString("author_name"));
                        }

                        System.out.print("\nSelect Author ID: ");
                        int authorId = sc.nextInt();

                        // STEP 2: Selected Author ki Saare Books dikhao
                        String bookQuery = "SELECT book_id, title, price FROM books WHERE author_id = ?";
                        PreparedStatement pst2 = con.prepareStatement(bookQuery);
                        pst2.setInt(1, authorId);
                        ResultSet rs2 = pst2.executeQuery();

                        System.out.println("\n--- Available Books ---");
                        boolean hasBooks = false;
                        while (rs2.next()) {
                            hasBooks = true;
                            System.out.println("Code: " + rs2.getInt("book_id") + " | " + rs2.getString("title") + " | Price: ₹" + rs2.getDouble("price"));
                        }

                        // Validation: Agar galat Author ID dali jiske paas koi book nahi hai
                        if (!hasBooks) {
                            System.out.println("\n[❌] Error: Wrong number selected! No books found for this Author ID.");
                            break;
                        }

                        // STEP 3: Book select karke buy karo
                        System.out.print("\nEnter Book Code to Buy: ");
                        int bookCode = sc.nextInt();

                        String priceQuery = "SELECT title, price FROM books WHERE book_id = ? AND author_id = ?";
                        PreparedStatement pst3 = con.prepareStatement(priceQuery);
                        pst3.setInt(1, bookCode);
                        pst3.setInt(2, authorId);
                        ResultSet rs3 = pst3.executeQuery();

                        if (rs3.next()) {
                            totalBill += rs3.getDouble("price");
                            System.out.println("\n[✔] " + rs3.getString("title") + " added to cart!");
                        } else {
                            System.out.println("\n[❌] Error: Wrong number selected! Book Code mismatch.");
                        }
                        break;

                    case 2:
                        // STEP 4: Checkout & Save Order
                        if (totalBill == 0.0) {
                            System.out.println("Cart is empty!");
                        } else {
                            System.out.println("\n--- Checkout ---\nTotal: ₹" + totalBill);
                            System.out.print("Payment Method (UPI/Cash): ");
                            sc.nextLine(); // Buffer clear
                            String payment = sc.nextLine();

                            String insertQuery = "INSERT INTO orders (payment_method, total_amount) VALUES (?, ?)";
                            PreparedStatement pst4 = con.prepareStatement(insertQuery);
                            pst4.setString(1, payment);
                            pst4.setDouble(2, totalBill);
                            pst4.executeUpdate();

                            System.out.println("\n=================================\nPaid: ₹" + totalBill + " | Status: SUCCESS\n=================================");
                        }
                        break;

                    default:
                        System.out.println("\n[❌] Error: Wrong number selected! Choose 1 or 2.");
                }
            }

        } catch (Exception e) {
            System.out.println("Error: " + e.getMessage());
        }

        System.out.println("\nThank you for visiting!");
        sc.close();
    }
}