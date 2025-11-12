package com.smartcampus.services;

import com.smartcampus.db.DBConnection;
import com.smartcampus.models.User;
import com.smartcampus.models.UserRole;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Optional;

public class AuthService {

    private static final String AUTH_QUERY =
            "SELECT id, username, password, role FROM users WHERE username = ? AND password = ?";

    public Optional<User> authenticate(String username, String password) {
        try (Connection connection = DBConnection.getConnection();
             PreparedStatement stmt = connection.prepareStatement(AUTH_QUERY)) {

            stmt.setString(1, username);
            stmt.setString(2, password);

            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    UserRole role = UserRole.valueOf(rs.getString("role").toUpperCase());
                    return Optional.of(new User(
                            rs.getInt("id"),
                            rs.getString("username"),
                            rs.getString("password"),
                            role
                    ));
                }
            }
        } catch (SQLException e) {
            throw new IllegalStateException("Authentication failed for user: " + username, e);
        }

        return Optional.empty();
    }
}

