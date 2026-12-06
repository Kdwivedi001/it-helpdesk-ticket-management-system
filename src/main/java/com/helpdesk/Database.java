package com.helpdesk;
import java.sql.*;
final class Database {
    private Database() {}
    static Connection connect() throws SQLException {
        return DriverManager.getConnection(required("DB_URL"),required("DB_USER"),required("DB_PASSWORD"));
    }
    static String required(String key) {
        String value=System.getenv(key); if(value==null || value.isBlank()) throw new IllegalStateException("Missing configuration: "+key); return value;
    }
}
