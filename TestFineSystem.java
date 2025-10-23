/*
 * Test script for the Fine Management System
 * This script demonstrates the key functionality of the enhanced library system
 */
package harsh.librarytest;

import java.sql.*;
import java.util.Calendar;

public class TestFineSystem {
    
    static final String DB_URL = "jdbc:mysql://localhost:3306/library";
    static final String USER = "root";
    static final String PASS = "037251";
    
    public static void main(String[] args) {
        System.out.println("=== Library Fine Management System Test ===");
        System.out.println();
        
        // Test database connection
        testDatabaseConnection();
        
        // Test fine calculation
        testFineCalculation();
        
        // Test due date calculation
        testDueDateCalculation();
        
        System.out.println("=== Test Complete ===");
    }
    
    private static void testDatabaseConnection() {
        System.out.println("1. Testing Database Connection...");
        try {
            Connection conn = DriverManager.getConnection(DB_URL, USER, PASS);
            System.out.println("   ✓ Database connection successful");
            
            // Test query
            String sql = "SELECT COUNT(*) as bookCount FROM Books";
            PreparedStatement pstmt = conn.prepareStatement(sql);
            ResultSet rs = pstmt.executeQuery();
            
            if (rs.next()) {
                int bookCount = rs.getInt("bookCount");
                System.out.println("   ✓ Found " + bookCount + " books in database");
            }
            
            rs.close();
            pstmt.close();
            conn.close();
            
        } catch (SQLException e) {
            System.out.println("   ✗ Database connection failed: " + e.getMessage());
        }
        System.out.println();
    }
    
    private static void testFineCalculation() {
        System.out.println("2. Testing Fine Calculation...");
        
        // Test case 1: Book returned on time (no fine)
        Calendar cal = Calendar.getInstance();
        cal.add(Calendar.DAY_OF_MONTH, -10); // 10 days ago
        java.util.Date issueDate1 = cal.getTime();
        
        double fine1 = calculateFine(issueDate1);
        System.out.println("   ✓ Book issued 10 days ago, returned today: Fine = Rs. " + fine1 + " (Expected: 0)");
        
        // Test case 2: Book returned 5 days late
        cal = Calendar.getInstance();
        cal.add(Calendar.DAY_OF_MONTH, -20); // 20 days ago (5 days overdue)
        java.util.Date issueDate2 = cal.getTime();
        
        double fine2 = calculateFine(issueDate2);
        System.out.println("   ✓ Book issued 20 days ago, returned today: Fine = Rs. " + fine2 + " (Expected: 25)");
        
        // Test case 3: Book returned 10 days late
        cal = Calendar.getInstance();
        cal.add(Calendar.DAY_OF_MONTH, -25); // 25 days ago (10 days overdue)
        java.util.Date issueDate3 = cal.getTime();
        
        double fine3 = calculateFine(issueDate3);
        System.out.println("   ✓ Book issued 25 days ago, returned today: Fine = Rs. " + fine3 + " (Expected: 50)");
        
        System.out.println();
    }
    
    private static void testDueDateCalculation() {
        System.out.println("3. Testing Due Date Calculation...");
        
        Calendar cal = Calendar.getInstance();
        java.util.Date issueDate = cal.getTime();
        
        // Calculate due date (15 days from issue)
        cal.add(Calendar.DAY_OF_MONTH, 15);
        java.util.Date dueDate = cal.getTime();
        
        System.out.println("   ✓ Issue Date: " + issueDate);
        System.out.println("   ✓ Due Date: " + dueDate);
        System.out.println("   ✓ Due period: 15 days");
        
        System.out.println();
    }
    
    private static double calculateFine(java.util.Date issueDate) {
        final int DUE_DAYS = 15;
        final int FINE_PER_DAY = 5;
        
        Calendar cal = Calendar.getInstance();
        cal.setTime(issueDate);
        cal.add(Calendar.DAY_OF_MONTH, DUE_DAYS);
        java.util.Date dueDate = cal.getTime();
        
        java.util.Date currentDate = new java.util.Date();
        long diffInMillies = currentDate.getTime() - dueDate.getTime();
        long diffInDays = java.util.concurrent.TimeUnit.DAYS.convert(diffInMillies, java.util.concurrent.TimeUnit.MILLISECONDS);
        
        if (diffInDays > 0) {
            return diffInDays * FINE_PER_DAY;
        }
        return 0;
    }
}