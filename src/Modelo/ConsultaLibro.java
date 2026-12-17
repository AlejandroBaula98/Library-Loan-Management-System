
package Modelo;

import java.sql.*;

public class ConsultaLibro extends Conexion  {

    public String obtenerEstado(int id) {
        String estado = "";
        String sql = "SELECT estado FROM libro WHERE id = ?";
        try (Connection con = getConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, id);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                estado = rs.getString("estado");
            }
        } catch (SQLException e) {
            System.err.println("Error al consultar estado: " + e.getMessage());
        }
        return estado;
    }
    public boolean actualizarEstado(int id, String nuevoEstado) {
        String sql = "UPDATE libro SET estado = ? WHERE id = ?";
        try (Connection con = getConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, nuevoEstado);
            ps.setInt(2, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            return false;
        }
    }
} 

