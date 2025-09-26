package inventorySystem;

import java.sql.*;
import java.util.Scanner;

public class InventoryApp {
    static String DB_URL = "jdbc:postgresql://localhost:5432/inventorydb";
    static String DB_USER = "postgres";
    static String DB_PASSWORD = "afanyu";

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        int choice;

        do {
            System.out.println("\n===== Inventory Menu =====");
            System.out.println("1. List Products");
            System.out.println("2. Add Product");
            System.out.println("3. Update Product");
            System.out.println("4. Delete Product");
            System.out.println("5. Exit");
            System.out.print("Enter choice: ");
            choice = scanner.nextInt();
            scanner.nextLine(); // consume newline

            switch (choice) {
                case 1 -> listProducts();
                case 2 -> {
                    System.out.print("Name: ");
                    String name = scanner.nextLine();
                    System.out.print("Quantity: ");
                    int qty = scanner.nextInt();
                    System.out.print("Price: ");
                    double price = scanner.nextDouble();
                    addProduct(name, qty, price);
                }
                case 3 -> {
                    System.out.print("Product ID to update: ");
                    int id = scanner.nextInt();
                    System.out.print("New Quantity: ");
                    int qty = scanner.nextInt();
                    System.out.print("New Price: ");
                    double price = scanner.nextDouble();
                    updateProduct(id, qty, price);
                }
                case 4 -> {
                    System.out.print("Product ID to delete: ");
                    int id = scanner.nextInt();
                    deleteProduct(id);
                }
                case 5 -> System.out.println("Exiting...");
                default -> System.out.println("Invalid choice!");
            }

        } while (choice != 5);

        scanner.close();

    }

    ///  this section we use it to see all the available products in our database
    private static void listProducts() {
        String sql = "SELECT p.product_id, p.name, p.quantity, p.price, c.name AS category_name, s.name AS supplier_name " +
                "FROM products p " +
                "LEFT JOIN categories c ON p.category_id = c.category_id " +
                "LEFT JOIN suppliers s ON p.supplier_id = s.supplier_id " +
                "ORDER BY p.product_id";

        try (Connection conn = DriverManager.getConnection(DB_URL, DB_USER, DB_PASSWORD);
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            System.out.println("=== Inventory Products ===");
            while (rs.next()) {
                System.out.printf("%d | %s | Qty: %d | Price: %.2f | Category: %s | Supplier: %s%n",
                        rs.getInt("product_id"),
                        rs.getString("name"),
                        rs.getInt("quantity"),
                        rs.getDouble("price"),
                        rs.getString("category_name"),
                        rs.getString("supplier_name"));
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    ///  this section will be used to add a new product

    private static void addProduct(String name, int quantity, double price){
        String sql = "INSERT INTO products (name, quantity, price) VALUES (?, ?, ?)";

        try( Connection conn = DriverManager.getConnection(DB_URL, DB_USER, DB_PASSWORD);
        PreparedStatement preparedStatement = conn.prepareStatement(sql)){

            preparedStatement.setString(1, name);
            preparedStatement.setInt(2,quantity);
            preparedStatement.setDouble(3, price);

            int rows = preparedStatement.executeUpdate();
            if (rows > 0) System.out.println("Rows added successfully!");

        } catch (SQLException e) {
           e.printStackTrace();
        }
    }

    ///  this section we will be writing the sections for updating a product
    private static void updateProduct( int productId, int quantity, double price){
        String sql = "UPDATE products SET quantity = ?, price = ? WHERE product_id = ?";

        try(Connection conn = DriverManager.getConnection(DB_URL, DB_USER, DB_PASSWORD);
        PreparedStatement preparedStatement = conn.prepareStatement(sql)){
            preparedStatement.setInt(1, quantity);
            preparedStatement.setDouble(2, price);
            preparedStatement.setInt(3, productId);

            int rows = preparedStatement.executeUpdate();
            if (rows > 0) System.out.println("Product updated successfully");
            else System.out.println("Update failed! sorry");
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    ///  this section is to delete a product
    private static void deleteProduct(int productId){
        String sql = "DELETE FROM products WHERE product_id = ?";

        try(Connection conn = DriverManager.getConnection(DB_URL, DB_USER, DB_PASSWORD);
        PreparedStatement preparedStatement = conn.prepareStatement(sql)) {
            preparedStatement.setInt(1, productId);

            int rows = preparedStatement.executeUpdate();
            if (rows > 0) System.out.println("Product deleted successfully!!");
            else System.out.println("Product deletion failed...");
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }


}
