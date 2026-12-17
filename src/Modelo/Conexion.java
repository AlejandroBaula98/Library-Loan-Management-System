
package Modelo;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class Conexion {

    private Connection con = null;
    private String base = "biblioteca_digital"; 
    private String url = "jdbc:mysql://localhost:3306/" + base;
    private String user = "root";
    private String password = "";

    public Connection getConexion() {
        try {
            Class.forName("com.mysql.jdbc.Driver"); 
            con = DriverManager.getConnection(url, user, password);
        } catch (ClassNotFoundException | SQLException e) {
            System.err.println("Error en conexión: " + e.getMessage());
        }
        return con;
    }
}



