package Modelo;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class ConsultaPrestamo extends Conexion {

    private int obtenerSiguienteIdPrestamo(Connection con) throws SQLException {
        String sql = "SELECT IFNULL(MAX(idPrestamo), 0) + 1 AS siguiente FROM prestamo";
        PreparedStatement ps = con.prepareStatement(sql);
        ResultSet rs = ps.executeQuery();

        if (rs.next()) {
            return rs.getInt("siguiente");
        }

        return 1;
    }

    public boolean registrarPrestamo(int idU, int idL) {
        String sql = "INSERT INTO prestamo (idPrestamo, idUsuario, idLibro, fechaSalida, fechaVencimiento, montoMulta) "
                + "VALUES (?, ?, ?, CURDATE(), DATE_ADD(CURDATE(), INTERVAL 7 DAY), 0)";
        try (Connection con = getConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {

            int idPrestamo = obtenerSiguienteIdPrestamo(con);

            ps.setInt(1, idPrestamo);
            ps.setInt(2, idU);
            ps.setInt(3, idL);
            ps.executeUpdate();
            return true;

        } catch (SQLException e) {
            System.err.println("Error: " + e.getMessage());
            return false;
        }
    }
    public boolean registrarDevolucion(Prestamo p) {
        String sqlUpdatePrestamo = "UPDATE prestamo SET "
                + "fechaDevolucion = CURDATE(), "
                + "montoMulta = IF(DATEDIFF(CURDATE(), fechaVencimiento) > 0, DATEDIFF(CURDATE(), fechaVencimiento) * 500, 0) "
                + "WHERE idLibro = ? AND fechaDevolucion IS NULL";

        String sqlUpdateLibro = "UPDATE libro SET estado = 'Disponible' WHERE id = ?";

        Connection con = getConexion();

        try {
            con.setAutoCommit(false);

            PreparedStatement psP = con.prepareStatement(sqlUpdatePrestamo);
            psP.setInt(1, p.getIdLibro());
            int filasPrestamo = psP.executeUpdate();

            if (filasPrestamo > 0) {
                PreparedStatement psL = con.prepareStatement(sqlUpdateLibro);
                psL.setInt(1, p.getIdLibro());
                int filasLibro = psL.executeUpdate();

                if (filasLibro > 0) {
                    con.commit();
                    return true;
                }
            }

            con.rollback();
            return false;

        } catch (SQLException e) {
            try {
                con.rollback();
            } catch (SQLException ex) {
                System.out.println("Error en rollback: " + ex.getMessage());
            }
            System.err.println("Error al procesar devolución: " + e.getMessage());
            return false;

        } finally {
            try {
                con.setAutoCommit(true);
                con.close();
            } catch (SQLException e) {
                System.out.println("Error al cerrar conexión: " + e.getMessage());
            }
        }
    }

    public ResultSet listarLibros(String valor) {
        String sql = "SELECT id, titulo, autor, categoria, estado FROM libro WHERE titulo LIKE ?";
        try {
            Connection con = getConexion();
            PreparedStatement ps = con.prepareStatement(sql);
            ps.setString(1, "%" + valor + "%");
            return ps.executeQuery();
        } catch (SQLException e) {
            System.err.println("Error SQL: " + e.getMessage());
            return null;
        }
    }

    public ResultSet buscarMultasUsuario(int idUsuario) {
        String sql = "SELECT l.titulo, p.fechaVencimiento, "
                + "DATEDIFF(CURDATE(), p.fechaVencimiento) as dias_retraso, "
                + "(DATEDIFF(CURDATE(), p.fechaVencimiento) * 500) as monto_multa "
                + "FROM prestamo p "
                + "INNER JOIN libro l ON p.idLibro = l.id "
                + "WHERE p.idUsuario = ? AND p.fechaDevolucion IS NULL "
                + "AND CURDATE() > p.fechaVencimiento";

        try {
            Connection con = getConexion();
            PreparedStatement ps = con.prepareStatement(sql);
            ps.setInt(1, idUsuario);
            return ps.executeQuery();

        } catch (SQLException e) {
            return null;
        }
    }

    public boolean reservarLibro(int idUsuario, int idLibro) {
        String sqlVerificar = "SELECT estado FROM libro WHERE id = ?";
        String sqlInsert = "INSERT INTO prestamo (idPrestamo, idUsuario, idLibro, fechaSalida, fechaVencimiento, montoMulta) "
                + "VALUES (?, ?, ?, CURDATE(), DATE_ADD(CURDATE(), INTERVAL 7 DAY), 0)";
        String sqlUpdate = "UPDATE libro SET estado = 'Prestado' WHERE id = ?";

        Connection con = getConexion();

        try {
            con.setAutoCommit(false);

            PreparedStatement psV = con.prepareStatement(sqlVerificar);
            psV.setInt(1, idLibro);
            ResultSet rs = psV.executeQuery();

            if (rs.next()) {
                String estado = rs.getString("estado");

                if (!estado.equalsIgnoreCase("Disponible")) {
                    con.rollback();
                    return false;
                }
            } else {
                con.rollback();
                return false;
            }

            int idPrestamo = obtenerSiguienteIdPrestamo(con);

            PreparedStatement psI = con.prepareStatement(sqlInsert);
            psI.setInt(1, idPrestamo);
            psI.setInt(2, idUsuario);
            psI.setInt(3, idLibro);
            int insertado = psI.executeUpdate();

            if (insertado > 0) {
                PreparedStatement psU = con.prepareStatement(sqlUpdate);
                psU.setInt(1, idLibro);
                int actualizado = psU.executeUpdate();

                if (actualizado > 0) {
                    con.commit();
                    return true;
                }
            }

            con.rollback();
            return false;

        } catch (SQLException e) {
            try {
                con.rollback();
            } catch (SQLException ex) {
                System.out.println("Error en rollback: " + ex.getMessage());
            }
            System.out.println("ERROR SQL: " + e.getMessage());
            return false;

        } finally {
            try {
                con.setAutoCommit(true);
                con.close();
            } catch (SQLException e) {
                System.out.println("Error al cerrar conexión: " + e.getMessage());
            }
        }
    }

    public boolean actualizarEstadoLibro(int idLibro, String nuevoEstado) {
        String sql = "UPDATE libro SET estado = ? WHERE id = ?";

        try (Connection con = getConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, nuevoEstado);
            ps.setInt(2, idLibro);

            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            System.out.println("Error al cambiar estado: " + e.getMessage());
            return false;
        }
    }

    public ResultSet reporteLibrosUsuario(int idUsuario) {
        String sql = "SELECT p.idPrestamo, u.nombre, l.titulo, l.autor, l.categoria, "
                + "p.fechaSalida, p.fechaVencimiento, p.fechaDevolucion, "
                + "CASE "
                + "WHEN p.montoMulta > 0 THEN 'Usuario con multa' "
                + "WHEN p.fechaDevolucion IS NULL AND CURDATE() > p.fechaVencimiento THEN 'Pendiente, podria generar multa' "
                + "WHEN p.fechaDevolucion IS NULL THEN 'Pendiente de devolucion' "
                + "ELSE 'Multa no requerida' "
                + "END AS estadoMulta "
                + "FROM prestamo p "
                + "INNER JOIN libro l ON p.idLibro = l.id "
                + "INNER JOIN usuarios u ON p.idUsuario = u.id "
                + "WHERE p.idUsuario = ?";

        try {
            Connection con = getConexion();
            PreparedStatement ps = con.prepareStatement(sql);
            ps.setInt(1, idUsuario);
            return ps.executeQuery();

        } catch (SQLException e) {
            System.out.println("Error en reporte: " + e.getMessage());
            return null;
        }
    }

    public ResultSet reporteGeneralLibros() {

        String sql = "SELECT "
                + "l.id, l.titulo, l.autor, l.categoria, "
                + "COUNT(p.idPrestamo) AS frecuencia, "
                + "1 AS totalUnidades, "
                + "CASE WHEN l.estado = 'Prestado' THEN 1 ELSE 0 END AS prestados, "
                + "CASE WHEN l.estado = 'Disponible' THEN 1 ELSE 0 END AS enBiblioteca "
                + "FROM libro l "
                + "LEFT JOIN prestamo p ON l.id = p.idLibro "
                + "GROUP BY l.id, l.titulo, l.autor, l.categoria, l.estado";

        try {
            Connection con = getConexion();
            PreparedStatement ps = con.prepareStatement(sql);
            return ps.executeQuery();

        } catch (SQLException e) {
            System.out.println("Error en reporte general: " + e.getMessage());
            return null;
        }
    }

    public boolean agregarLibro(String titulo, String autor, String categoria) {
        String sql = "INSERT INTO libro (titulo, autor, categoria, estado) VALUES (?, ?, ?, 'Disponible')";
        try (Connection con = getConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, titulo);
            ps.setString(2, autor);
            ps.setString(3, categoria);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Error al agregar libro: " + e.getMessage());
            return false;
        }
    }

    public boolean eliminarLibro(int idLibro) {
        String sql = "DELETE FROM libro WHERE id = ?";
        try (Connection con = getConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, idLibro);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Error al eliminar libro: " + e.getMessage());
            return false;
        }
    }

    public ResultSet obtenerHistorialPorUsuario(int idUsuario) {
        Connection con = getConexion();
        String sql = "SELECT l.titulo, p.fechaSalida, p.fechaVencimiento, p.fechaDevolucion, p.montoMulta "
                + "FROM prestamo p "
                + "INNER JOIN libro l ON p.idLibro = l.id "
                + "WHERE p.idUsuario = ?";
        try {
            PreparedStatement ps = con.prepareStatement(sql);
            ps.setInt(1, idUsuario);
            return ps.executeQuery();
        } catch (SQLException e) {
            System.err.println("Error SQL Historial: " + e.getMessage());
            return null;
        }
    }
}