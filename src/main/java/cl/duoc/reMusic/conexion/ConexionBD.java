package cl.duoc.reMusic.conexion;

import java.sql.Connection;
import java.sql.SQLException;
import java.sql.DriverManager;

public class ConexionBD {
    private static final String URL = "jdbc:mysql://localhost:3306/remusic";
    private static final String USER = "root";
    private static final String PASSWORD = "system";

    private ConexionBD() {

    }

    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL, USER, PASSWORD);
    }


}
