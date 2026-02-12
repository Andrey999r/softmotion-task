package com.softmotion.db.config;

import com.softmotion.exceptions.ExceptionModel;

import java.sql.*;
import java.time.Instant;

public class DbConfig {
    public static final String USER = "postgres";
    public static final String PASSWORD = "gymandr";
    public static final String HOST = "localhost";
    public static final String PORT = "6767";
    public static final String DATABASE = "parsing_db";
    public static final String CONNECTION_URL = "jdbc:postgresql://"
            + HOST + ":" +
            PORT + "/" +
            DATABASE;


}
