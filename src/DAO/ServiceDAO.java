/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package DAO;

/**
 *
 * @author Kael
 */
import Database.DBConnection;
import interfaces.Searchable;
import model.Service;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class ServiceDAO implements Searchable {

    // Retrieve all active services
    public List<Service> getAllServices() {

        List<Service> services = new ArrayList<>();

        String sql = """
            SELECT
                s.service_id,
                s.service_name,
                c.category_name,
                s.price,
                s.description,
                s.location,
                s.rating,
                s.is_featured,
                u.user_id,
                u.full_name
            FROM services s
            JOIN categories c
                ON s.category_id = c.category_id
            JOIN users u
                ON s.provider_id = u.user_id
            WHERE s.is_active = TRUE
            """;

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement =
                     connection.prepareStatement(sql);
             ResultSet result = statement.executeQuery()) {

            while (result.next()) {

                Service service = new Service(
                    result.getInt("service_id"),
                    result.getString("service_name"),
                    result.getString("category_name"),
                    result.getDouble("price"),
                    result.getString("description"),
                    result.getString("location"),
                    result.getDouble("rating"),
                    result.getBoolean("is_featured"),
                    result.getInt("user_id"),
                    result.getString("full_name")
                );

                services.add(service);
            }

        } catch (SQLException e) {
            System.out.println("Error retrieving services!");
            e.printStackTrace();
        }

        return services;
    }

    // Search services using a keyword
    @Override
    public List<Service> search(String keyword) {

        List<Service> services = new ArrayList<>();

        String sql = """
            SELECT
                s.service_id,
                s.service_name,
                c.category_name,
                s.price,
                s.description,
                s.location,
                s.rating,
                s.is_featured,
                u.user_id,
                u.full_name
            FROM services s
            JOIN categories c
                ON s.category_id = c.category_id
            JOIN users u
                ON s.provider_id = u.user_id
            WHERE s.is_active = TRUE
            AND (
                s.service_name LIKE ?
                OR c.category_name LIKE ?
                OR s.description LIKE ?
                OR s.location LIKE ?
                OR u.full_name LIKE ?
            )
            """;

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement =
                     connection.prepareStatement(sql)) {

            String searchValue = "%" + keyword + "%";

            for (int i = 1; i <= 5; i++) {
                statement.setString(i, searchValue);
            }

            try (ResultSet result = statement.executeQuery()) {

                while (result.next()) {

                    Service service = new Service(
                        result.getInt("service_id"),
                        result.getString("service_name"),
                        result.getString("category_name"),
                        result.getDouble("price"),
                        result.getString("description"),
                        result.getString("location"),
                        result.getDouble("rating"),
                        result.getBoolean("is_featured"),
                        result.getInt("user_id"),
                        result.getString("full_name")
                    );

                    services.add(service);
                }
            }

        } catch (SQLException e) {
            System.out.println("Error searching services!");
            e.printStackTrace();
        }

        return services;
    }
}
