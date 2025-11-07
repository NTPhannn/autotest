package com.doan.Utils;

import java.sql.*;


public class DBUtils {
    private static final String URL = "jdbc:mysql://localhost:3306/gara";
    private static final String USER = "root";
    private static final String PASSWORD = "";

    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL, USER, PASSWORD);
    }

    public static void deleteTestData(String prefix) {
        String sql = "DELETE FROM tbl_services WHERE job_no LIKE ?";
        try (Connection conn = getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, prefix + "%");
            int deleted = stmt.executeUpdate();
            System.out.println("🧹 Đã xóa " + deleted + " bản ghi test có prefix " + prefix);
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}
