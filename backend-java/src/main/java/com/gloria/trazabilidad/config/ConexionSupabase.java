package com.gloria.trazabilidad.config;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * Gestor de Conexion a la Base de Datos PostgreSQL alojada en Supabase (AWS Ohio).
 * Mantiene el patron DAO explicito con JDBC y cifrado SSL obligatorio (sslmode=require).
 * Utiliza el pool HikariCP administrado por Spring Boot cuando esta disponible.
 */
@Component
public class ConexionSupabase {

    private static final String HOST = "aws-1-us-east-2.pooler.supabase.com";
    private static final int PUERTO = 5432;
    private static final String BASE_DATOS = "postgres";
    private static final String USUARIO = "postgres.qmzeyneqhylisycljcej";
    private static final String PASSWORD = "lechgloria.com";

    private static final String URL_JDBC = String.format(
        "jdbc:postgresql://%s:%d/%s?sslmode=require&prepareThreshold=0",
        HOST, PUERTO, BASE_DATOS
    );

    private static DataSource springDataSource;

    @Autowired(required = false)
    public void setDataSource(DataSource dataSource) {
        ConexionSupabase.springDataSource = dataSource;
    }

    static {
        try {
            Class.forName("org.postgresql.Driver");
        } catch (ClassNotFoundException e) {
            System.err.println("[ERROR] Driver PostgreSQL JDBC no encontrado: " + e.getMessage());
        }
    }

    public static Connection getConexion() throws SQLException {
        if (springDataSource != null) {
            return springDataSource.getConnection();
        }
        return DriverManager.getConnection(URL_JDBC, USUARIO, PASSWORD);
    }

    public static void cerrarConexion(Connection conexion) {
        if (conexion != null) {
            try {
                if (!conexion.isClosed()) {
                    conexion.close();
                }
            } catch (SQLException e) {
                System.err.println("[WARN] Error al cerrar conexion JDBC: " + e.getMessage());
            }
        }
    }
}
