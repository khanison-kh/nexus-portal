package com.edt;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.Statement;

public class DbDump {
    public static void main(String[] args) {
        String url = "jdbc:postgresql://localhost:5432/edt";
        String user = "admin";
        String password = "admin";

        try (Connection conn = DriverManager.getConnection(url, user, password);
                Statement stmt = conn.createStatement();
                ResultSet rs = stmt
                        .executeQuery("SELECT id, first_name, last_name, user_id FROM edt_person LIMIT 20")) {

            System.out.println("--- TEACHERS DUMP ---");
            while (rs.next()) {
                System.out.printf("Person: %s %s | UserID: %s\n",
                        rs.getString("first_name"), rs.getString("last_name"), rs.getString("user_id"));
            }
        } catch (Exception e) {
            System.out.println("ERROR: " + e.getMessage());
        }
    }
}
