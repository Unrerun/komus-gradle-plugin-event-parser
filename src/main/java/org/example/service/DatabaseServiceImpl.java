package org.example.service;

import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.example.model.Event;

import java.lang.reflect.Type;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;
import java.util.Map;

/**
 * Реализация сервиса работы с базой данных.
 * Использует H2 in-memory базу данных для хранения событий.
 */
public class DatabaseServiceImpl implements ServiceInterface {
    private static final Logger logger = LogManager.getLogger(DatabaseServiceImpl.class);
    private static final String JDBC_URL = "jdbc:h2:mem:testdb";
    private static final String JDBC_USER = "sa";
    private static final String JDBC_PASSWORD = "";

    private final Connection connection;
    private final Gson gson;
    private final Type payloadType;

    public DatabaseServiceImpl() {
        this.gson = new Gson();
        this.payloadType = new TypeToken<Map<String, Object>>(){}.getType();
        try {
            this.connection = DriverManager.getConnection(JDBC_URL, JDBC_USER, JDBC_PASSWORD);
            initializeDatabase();
            logger.info("Database connection established");
        } catch (SQLException e) {
            logger.error("Error initializing database", e);
            throw new RuntimeException("Ошибка при инициализации базы данных", e);
        }
    }

    private void initializeDatabase() throws SQLException {
        String sql = "CREATE TABLE IF NOT EXISTS events (" +
                     "id INT PRIMARY KEY, " +
                     "event_name VARCHAR(255), " +
                     "timestamp VARCHAR(255), " +
                     "action_type VARCHAR(50), " +
                     "payload CLOB)";
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.execute();
        }
    }

    @Override
    public void saveEvent(Event event) {
        try {
            String sql = "MERGE INTO events (id, event_name, timestamp, action_type, payload) " +
                        "KEY (id) VALUES (?, ?, ?, ?, ?)";
            try (PreparedStatement stmt = connection.prepareStatement(sql)) {
                stmt.setInt(1, event.getId());
                stmt.setString(2, event.getEventName());
                stmt.setString(3, event.getTimestamp());
                stmt.setString(4, event.getActionType());
                String payloadJson = event.getPayload() != null ? gson.toJson(event.getPayload()) : "{}";
                stmt.setString(5, payloadJson);
                stmt.executeUpdate();
            }
            logger.info("DB: Event saved successfully. ID: {}", event.getId());
        } catch (SQLException e) {
            logger.error("Error saving event to database", e);
            throw new RuntimeException("Ошибка при сохранении события", e);
        }
    }

    @Override
    public Event getEvent(int id) {
        try {
            String sql = "SELECT id, event_name, timestamp, action_type, payload FROM events WHERE id = ?";
            try (PreparedStatement stmt = connection.prepareStatement(sql)) {
                stmt.setInt(1, id);
                try (ResultSet rs = stmt.executeQuery()) {
                    if (rs.next()) {
                        Event event = new Event();
                        event.setId(rs.getInt("id"));
                        event.setEventName(rs.getString("event_name"));
                        event.setTimestamp(rs.getString("timestamp"));
                        event.setActionType(rs.getString("action_type"));
                        String payloadJson = rs.getString("payload");
                        Map<String, Object> payload = gson.fromJson(payloadJson, payloadType);
                        event.setPayload(payload);
                        return event;
                    }
                }
            }
        } catch (SQLException e) {
            logger.error("Error retrieving event from database", e);
            throw new RuntimeException("Ошибка при получении события", e);
        }
        return null;
    }

    @Override
    public int getEventCount() {
        try {
            String sql = "SELECT COUNT(*) as count FROM events";
            try (PreparedStatement stmt = connection.prepareStatement(sql)) {
                try (ResultSet rs = stmt.executeQuery()) {
                    if (rs.next()) {
                        return rs.getInt("count");
                    }
                }
            }
        } catch (SQLException e) {
            logger.error("Error retrieving event count from database", e);
            throw new RuntimeException("Ошибка при получении количества событий", e);
        }
        return 0;
    }

    public void close() {
        try {
            if (connection != null && !connection.isClosed()) {
                connection.close();
                logger.info("Database connection closed");
            }
        } catch (SQLException e) {
            logger.error("Error closing database connection", e);
        }
    }

    @Override
    public void reset() {
        try {
            // Удаляем все события из базы данных
            String sql = "DELETE FROM events";
            try (PreparedStatement stmt = connection.prepareStatement(sql)) {
                stmt.executeUpdate();
            }
            logger.info("Database: All events deleted");
        } catch (SQLException e) {
            logger.error("Error resetting database", e);
            throw new RuntimeException("Ошибка при сбросе базы данных", e);
        }
    }

    @Override
    public void processEvent(Event event) {
        saveEvent(event);
    }

    @Override
    public int getProcessedCount() {
        return getEventCount();
    }

    @Override
    public boolean wasProcessed(int id) {
        return getEvent(id) != null;
    }

    @Override
    public void sendEvent(Event event) {
        // Для базы данных операция sendEvent не применима
        throw new UnsupportedOperationException("Метод sendEvent не поддерживается в DatabaseServiceImpl");
    }

    @Override
    public String getEndpoint() {
        // Для базы данных операция getEndpoint не применима
        throw new UnsupportedOperationException("Метод getEndpoint не поддерживается в DatabaseServiceImpl");
    }

    @Override
    public List<String> getMessages() {
        // Для базы данных операция getMessages не применима
        throw new UnsupportedOperationException("Метод getMessages не поддерживается в DatabaseServiceImpl");
    }
}
