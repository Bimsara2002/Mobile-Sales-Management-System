package com.mobilesales.dao;

import com.mobilesales.db.DBConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

public class AuthDAO {

    public boolean login(String username, String password) {
        String sql = "SELECT user_id FROM staff_user " +
                     "WHERE username=? AND password=? AND status='ACTIVE'";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, username);
            ps.setString(2, password);

            try (ResultSet rs = ps.executeQuery()) {
                return rs.next(); // true if user exists
            }

        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }
}