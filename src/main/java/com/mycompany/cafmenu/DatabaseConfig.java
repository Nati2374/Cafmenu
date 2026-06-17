package com.mycompany.cafmenu;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

// ============================================================================
// CORE UI CONTAINER: DATABASE CONFIGURATION INTERFACE
// - Establishes JDBC pipeline configurations for application-wide persistence.
// - Acts as the primary anchor for all dynamic views and child panels.
// ============================================================================
public class DatabaseConfig {
    private static final String URL = "jdbc:sqlserver://localhost:1433;databaseName=CAFTERIA1;encrypt=true;trustServerCertificate=true;";
    private static final String USER = "sa"; 
    private static final String PASSWORD = "123456"; 

    // DB LINK -------------------------------------------------------------------
    // SQL TRANSACTION ENGINE: LIVE DATABASE INTERACTION
    // - Direct execution point to connection pools via DatabaseConfig.java.
    // - Formulates or modifies relational records synchronously.
    // ---------------------------------------------------------------------------
    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL, USER, PASSWORD);
    }
}