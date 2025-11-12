package com.smartcampus.services;

import com.smartcampus.db.DBConnection;
import com.smartcampus.models.Resource;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class ResourceService {

    private static final String SELECT_ALL =
            "SELECT id, name, description, total_quantity, available_quantity FROM resources ORDER BY name";
    private static final String SELECT_AVAILABLE =
            "SELECT id, name, description, total_quantity, available_quantity FROM resources WHERE available_quantity > 0 ORDER BY name";
    private static final String INSERT_RESOURCE =
            "INSERT INTO resources (name, description, total_quantity, available_quantity) VALUES (?, ?, ?, ?)";
    private static final String UPDATE_RESOURCE =
            "UPDATE resources SET name = ?, description = ?, total_quantity = ?, available_quantity = ? WHERE id = ?";
    private static final String DELETE_RESOURCE =
            "DELETE FROM resources WHERE id = ?";
    private static final String SELECT_RESOURCE =
            "SELECT id, name, description, total_quantity, available_quantity FROM resources WHERE id = ?";

    public List<Resource> getAllResources() {
        return fetchResources(SELECT_ALL);
    }

    public List<Resource> getAvailableResources() {
        return fetchResources(SELECT_AVAILABLE);
    }

    public Optional<Resource> getResourceById(int resourceId) {
        try (Connection connection = DBConnection.getConnection();
             PreparedStatement stmt = connection.prepareStatement(SELECT_RESOURCE)) {
            stmt.setInt(1, resourceId);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapResource(rs));
                }
            }
        } catch (SQLException e) {
            throw new IllegalStateException("Failed to retrieve resource with id " + resourceId, e);
        }
        return Optional.empty();
    }

    public int createResource(String name, String description, int totalQuantity, int availableQuantity) {
        try (Connection connection = DBConnection.getConnection();
             PreparedStatement stmt = connection.prepareStatement(INSERT_RESOURCE, Statement.RETURN_GENERATED_KEYS)) {

            stmt.setString(1, name);
            stmt.setString(2, description);
            stmt.setInt(3, totalQuantity);
            stmt.setInt(4, availableQuantity);
            stmt.executeUpdate();

            try (ResultSet keys = stmt.getGeneratedKeys()) {
                if (keys.next()) {
                    return keys.getInt(1);
                }
            }
            throw new IllegalStateException("Failed to retrieve generated key for resource");
        } catch (SQLException e) {
            throw new IllegalStateException("Failed to create resource", e);
        }
    }

    public boolean updateResource(int id, String name, String description, int totalQuantity, int availableQuantity) {
        try (Connection connection = DBConnection.getConnection();
             PreparedStatement stmt = connection.prepareStatement(UPDATE_RESOURCE)) {
            stmt.setString(1, name);
            stmt.setString(2, description);
            stmt.setInt(3, totalQuantity);
            stmt.setInt(4, availableQuantity);
            stmt.setInt(5, id);
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new IllegalStateException("Failed to update resource with id " + id, e);
        }
    }

    public boolean deleteResource(int id) {
        try (Connection connection = DBConnection.getConnection();
             PreparedStatement stmt = connection.prepareStatement(DELETE_RESOURCE)) {
            stmt.setInt(1, id);
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new IllegalStateException("Failed to delete resource with id " + id, e);
        }
    }

    private List<Resource> fetchResources(String query) {
        List<Resource> resources = new ArrayList<>();
        try (Connection connection = DBConnection.getConnection();
             PreparedStatement stmt = connection.prepareStatement(query);
             ResultSet rs = stmt.executeQuery()) {
            while (rs.next()) {
                resources.add(mapResource(rs));
            }
        } catch (SQLException e) {
            throw new IllegalStateException("Failed to fetch resources", e);
        }
        return resources;
    }

    private Resource mapResource(ResultSet rs) throws SQLException {
        return new Resource(
                rs.getInt("id"),
                rs.getString("name"),
                rs.getString("description"),
                rs.getInt("total_quantity"),
                rs.getInt("available_quantity")
        );
    }
}

