///// Los REPORTES de aqui son el HISTORIAL no cambiar los nombres para no romper todo

package Controlador;

import Modelo.ConsultaPrestamo;
import Modelo.Prestamo;
import Vista.frmPrestamo;
import Vista.frmReportes;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.sql.ResultSet;
import javax.swing.JOptionPane;
import javax.swing.table.DefaultTableModel;

public class CtrlReportes implements ActionListener {

    private final ConsultaPrestamo consultas;
    private final frmReportes vista;

    public CtrlReportes(ConsultaPrestamo consultas, frmReportes vista) {
        this.consultas = consultas;
        this.vista = vista;

        // Reportes1 es Historial
        this.vista.Reportes1.addActionListener(this);
        this.vista.Salir1.addActionListener(this);
    }

    public void iniciar() {
        vista.setTitle("Historial de Préstamos");
        vista.setLocationRelativeTo(null);

        DefaultTableModel modeloTabla = new DefaultTableModel();

        modeloTabla.addColumn("ID Préstamo");
        modeloTabla.addColumn("Nombre Estudiante");
        modeloTabla.addColumn("Título");
        modeloTabla.addColumn("Autor");
        modeloTabla.addColumn("Categoría");
        modeloTabla.addColumn("Fecha Salida");
        modeloTabla.addColumn("Fecha Vencimiento");
        modeloTabla.addColumn("Fecha Devolución");
        modeloTabla.addColumn("Estado Multa");

        vista.TableG1.setModel(modeloTabla);

        vista.setVisible(true);
    }

    public void cargarReporteUsuario(int idUsuario) {
        try {
            DefaultTableModel modeloTabla = new DefaultTableModel();

            modeloTabla.addColumn("ID Préstamo");
            modeloTabla.addColumn("Nombre Estudiante");
            modeloTabla.addColumn("Título");
            modeloTabla.addColumn("Autor");
            modeloTabla.addColumn("Categoría");
            modeloTabla.addColumn("Fecha Salida");
            modeloTabla.addColumn("Fecha Vencimiento");
            modeloTabla.addColumn("Fecha Devolución");
            modeloTabla.addColumn("Estado Multa");

            vista.TableG1.setModel(modeloTabla);

            ResultSet rs = consultas.reporteLibrosUsuario(idUsuario);

            boolean tieneDatos = false;

            if (rs != null) {
                while (rs.next()) {
                    tieneDatos = true;

                    Object[] fila = new Object[9];

                    fila[0] = rs.getInt("idPrestamo");
                    fila[1] = rs.getString("nombre");
                    fila[2] = rs.getString("titulo");
                    fila[3] = rs.getString("autor");
                    fila[4] = rs.getString("categoria");
                    fila[5] = rs.getString("fechaSalida");
                    fila[6] = rs.getString("fechaVencimiento");

                    if (rs.getString("fechaDevolucion") == null) {
                        fila[7] = "No devuelto";
                    } else {
                        fila[7] = rs.getString("fechaDevolucion");
                    }

                    fila[8] = rs.getString("estadoMulta");

                    modeloTabla.addRow(fila);
                }

                if (!tieneDatos) {
                    JOptionPane.showMessageDialog(null, "Usuario no encontrado o sin préstamos");
                }

            } else {
                JOptionPane.showMessageDialog(null, "Error al generar historial");
            }

        } catch (Exception e) {
            System.out.println("Error al cargar historial: " + e.getMessage());
        }
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        if (e.getSource() == vista.Reportes1) {
            String idUserStr = vista.text1.getText().trim();

            if (idUserStr.isEmpty()) {
                JOptionPane.showMessageDialog(null, "Presente el ID de un usuario");
                return;
            }

            try {
                int idUsuario = Integer.parseInt(idUserStr);
                cargarReporteUsuario(idUsuario);
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(null, "Ingrese un ID válido");
            }
        }

        if (e.getSource() == vista.Salir1) {
            vista.dispose();

            frmPrestamo vPrestamo = new frmPrestamo();
            Prestamo modelo = new Prestamo();
            ConsultaPrestamo consultas = new ConsultaPrestamo();

            CtrlPrestamo ctrl = new CtrlPrestamo(modelo, consultas, vPrestamo);
            ctrl.inicio();
        }
    }
}