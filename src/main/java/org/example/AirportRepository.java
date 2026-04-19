package org.example;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class AirportRepository {
    private final String url;
    private final String user;
    private final String password;

    public AirportRepository(String url, String user, String password) {
        this.url = url;
        this.user = user;
        this.password = password;
    }

    public List<Airport> findAll() {
        List<Airport> airports = new ArrayList<>();

        String sql = """
                SELECT airport_code, airport_name, city, longitude, latitude, timezone
                FROM bookings.airports
                """;

        try (Connection connection = DriverManager.getConnection(url, user, password);

             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet resultSet = statement.executeQuery()) {

            while (resultSet.next()) {
                airports.add(
                        new Airport(
                                resultSet.getString("airport_code"),
                                resultSet.getString("airport_name"),
                                resultSet.getString("city"),
                                resultSet.getDouble("longitude"),    //longitude
                                resultSet.getDouble("latitude"),
                                resultSet.getString("timezone")

                        )
                );
            }
        } catch (SQLException e) {
            throw new RuntimeException("Ошибка при чтении списка аиропортов", e);
        }
        return airports;
    }

    public Airport findByCode(String code) {

        String sql = "SELECT airport_code, airport_name, city, longitude, latitude, timezone FROM airports WHERE airport_code = ?";

        try (Connection conn = DriverManager.getConnection(url, user, password);
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, code);

            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                return new Airport(
                        rs.getString("airport_code"),
                        rs.getString("airport_name"),
                        rs.getString("city"),
                        rs.getDouble("longitude"),
                        rs.getDouble("latitude"),
                        rs.getString("timezone")
                );
            }

        } catch (Exception e) {
            throw new RuntimeException(e);
        }

        return null;
    }

    public void save(Airport airport) {

        String sql = "INSERT INTO airports (airport_code, airport_name, city, longitude, latitude, timezone) VALUES (?, ?, ?, ?, ?, ?)";

        try (Connection conn = DriverManager.getConnection(url, user, password);
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, airport.getCode());
            stmt.setString(2, airport.getName());
            stmt.setString(3, airport.getCity());
            stmt.setDouble(4, airport.getLongitude());  //удалить
            stmt.setDouble(5, airport.getLatitude());
            stmt.setString(6, airport.getTimezone());

            stmt.executeUpdate();

        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    public void update(String code, Airport airport) {

        String sql = "UPDATE airports SET airport_name = ?, city = ? WHERE airport_code = ?";

        try (Connection conn = DriverManager.getConnection(url, user, password);
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, airport.getName());
            stmt.setString(2, airport.getCity());
            stmt.setString(3, code);

            int updated = stmt.executeUpdate();

            if (updated == 0) {
                throw new RuntimeException("Not found");
            }

        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    public void delete(String code) {

        String sql = "DELETE FROM airports WHERE airport_code = ?";

        try (Connection conn = DriverManager.getConnection(url, user, password);
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, code);

            int deleted = stmt.executeUpdate();

            if (deleted == 0) {
                throw new RuntimeException("Not found");
            }

        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }
}
