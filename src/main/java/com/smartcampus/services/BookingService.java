package com.smartcampus.services;

import com.smartcampus.db.DBConnection;
import com.smartcampus.models.Booking;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class BookingService {

    private static final String INSERT_BOOKING =
            "INSERT INTO bookings (user_id, resource_id, start_time, end_time, status) VALUES (?, ?, ?, ?, ?)";
    private static final String UPDATE_AVAILABILITY =
            "UPDATE resources SET available_quantity = available_quantity - 1 WHERE id = ? AND available_quantity > 0";
    private static final String SELECT_BY_USER =
            "SELECT id, user_id, resource_id, start_time, end_time, status FROM bookings WHERE user_id = ? ORDER BY start_time DESC";

    public boolean createBooking(int userId, int resourceId, LocalDateTime startTime,
                                 LocalDateTime endTime, String status) {
        try (Connection connection = DBConnection.getConnection()) {
            connection.setAutoCommit(false);
            try {
                try (PreparedStatement availabilityStmt = connection.prepareStatement(UPDATE_AVAILABILITY)) {
                    availabilityStmt.setInt(1, resourceId);
                    if (availabilityStmt.executeUpdate() == 0) {
                        connection.rollback();
                        return false;
                    }
                }

                try (PreparedStatement bookingStmt = connection.prepareStatement(INSERT_BOOKING)) {
                    bookingStmt.setInt(1, userId);
                    bookingStmt.setInt(2, resourceId);
                    bookingStmt.setTimestamp(3, Timestamp.valueOf(startTime));
                    bookingStmt.setTimestamp(4, Timestamp.valueOf(endTime));
                    bookingStmt.setString(5, status);
                    bookingStmt.executeUpdate();
                }

                connection.commit();
                return true;
            } catch (SQLException e) {
                connection.rollback();
                throw e;
            } finally {
                connection.setAutoCommit(true);
            }
        } catch (SQLException e) {
            throw new IllegalStateException("Failed to create booking", e);
        }
    }

    public List<Booking> getBookingsForUser(int userId) {
        List<Booking> bookings = new ArrayList<>();
        try (Connection connection = DBConnection.getConnection();
             PreparedStatement stmt = connection.prepareStatement(SELECT_BY_USER)) {
            stmt.setInt(1, userId);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    bookings.add(new Booking(
                            rs.getInt("id"),
                            rs.getInt("user_id"),
                            rs.getInt("resource_id"),
                            rs.getTimestamp("start_time").toLocalDateTime(),
                            rs.getTimestamp("end_time").toLocalDateTime(),
                            rs.getString("status")
                    ));
                }
            }
        } catch (SQLException e) {
            throw new IllegalStateException("Failed to fetch bookings for user " + userId, e);
        }
        return bookings;
    }
}

