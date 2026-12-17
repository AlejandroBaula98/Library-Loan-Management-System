package Modelo;

import java.sql.*;

public class UsuarioService extends Conexion {

    // Registro
    public boolean registrarUsuario(Usuario u) {
        String sql = "INSERT INTO usuarios(nombre, correo, contraseña, rol) VALUES (?, ?, ?, ?)";

        try (Connection con = getConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, u.getNombre());
            ps.setString(2, u.getCorreo());
            ps.setString(3, u.getContraseña());
            ps.setString(4, u.getRol());

            ps.executeUpdate();
            return true;

        } catch (Exception e) {
            System.out.println("Error al registrar: " + e.getMessage());
            return false;
        }
    }

    // LOGIN SOLO con correo + contraseña + rol
    public Usuario login(String correo, String contraseña, String rol) {
        String sql = "SELECT * FROM usuarios WHERE correo = ? AND contraseña = ? AND rol = ?";

        try (Connection con = getConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, correo);
            ps.setString(2, contraseña);
            ps.setString(3, rol.toUpperCase());

            ResultSet rs = ps.executeQuery();

            if (rs.next()) {
                Usuario u = new Usuario();
                u.setId(rs.getInt("id"));
                u.setNombre(rs.getString("nombre"));
                u.setCorreo(rs.getString("correo"));
                u.setContraseña(rs.getString("contraseña"));
                u.setRol(rs.getString("rol"));
                return u;
            }

        } catch (Exception e) {
            System.out.println("Error en login: " + e.getMessage());
        }

        return null;
    }

    // Buscar por ID
    public Usuario buscarPorId(int id) {
        String sql = "SELECT * FROM usuarios WHERE id=?";

        try (Connection con = getConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, id);
            ResultSet rs = ps.executeQuery();

            if (rs.next()) {
                Usuario u = new Usuario();
                u.setId(rs.getInt("id"));
                u.setNombre(rs.getString("nombre"));
                u.setCorreo(rs.getString("correo"));
                u.setContraseña(rs.getString("contraseña"));
                u.setRol(rs.getString("rol"));

                return u;
            }

        } catch (Exception e) {
            System.out.println("Error al buscar: " + e.getMessage());
        }

        return null;
    }
}