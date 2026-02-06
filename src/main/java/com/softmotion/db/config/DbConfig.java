package com.softmotion.db.config;

import com.softmotion.exceptions.ExceptionModel;

import java.sql.*;
import java.time.Instant;

public class DbConfig {
    private static final String USER = "postgres";
    private static final String PASSWORD = "gymandr";
    private static final String HOST = "localhost";
    private static final String PORT = "6767";
    private static final String DATABASE = "parsing_db";
    private static final String CONNECTION_URL = "jdbc:postgresql://"
            + HOST + ":" +
            PORT + "/" +
            DATABASE;
    public static Connection getConnection() {
        Connection conn;
        try {
            conn = DriverManager.getConnection(CONNECTION_URL, USER, PASSWORD);
        } catch (SQLException e) {
            ExceptionModel message = ExceptionModel.builder()
                    .shortMessage("Ошибка подключения к бд")
                    .detailedMessage(e.getMessage())
                    .timeOfException(Instant.now())
                    .build();
            throw new RuntimeException(message.toString());
        }
        return conn;
    }
    public static DatabaseMetaData getDatabaseMetaData() {
        DatabaseMetaData dbmd;
        try {
            dbmd = getConnection().getMetaData();
        } catch (SQLException e) {
            ExceptionModel message = ExceptionModel.builder()
                    .shortMessage("Не удалось получить метаданные")
                    .timeOfException(Instant.now())
                    .build();
            throw new RuntimeException(message.toString());
        }
        return dbmd;
    }
}
