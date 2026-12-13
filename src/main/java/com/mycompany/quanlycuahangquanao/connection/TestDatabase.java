
package com.mycompany.quanlycuahangquanao.connection;

import java.sql.Connection;

public class TestDatabase {

    public static void main(String[] args) {
        try (Connection conn = DatabaseConnection.getConnection()) {
            System.out.println("================================");
            System.out.println("KET NOI SQL SERVER THANH CONG!");
            System.out.println("Database: " + conn.getCatalog());
            System.out.println("================================");
        } catch (Exception e) {
            System.out.println("KET NOI THAT BAI!");
            e.printStackTrace();
        }
    }
}
