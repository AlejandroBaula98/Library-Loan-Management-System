
package Controlador;
import Modelo.ConsultaPrestamo;
import Vista.frmMultas;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.sql.ResultSet;
import java.sql.SQLException;
import javax.swing.JOptionPane;
import javax.swing.table.DefaultTableModel;

public class CtrlMultas implements ActionListener{

    private ConsultaPrestamo consultas;
    private frmMultas vista;

    public CtrlMultas(ConsultaPrestamo consultas, frmMultas vista) {
        this.consultas = consultas;
        this.vista = vista;
        this.vista.btnConsultar.addActionListener(this);
    }

    public void inicio() {
        vista.setTitle("Módulo de Sanciones y Multas");
        vista.setLocationRelativeTo(null);
        vista.setVisible(true);
        limpiarTabla();
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        if (e.getSource() == vista.btnConsultar) {
            if (vista.txtIdUsuario.getText().isEmpty()) {
                JOptionPane.showMessageDialog(null, "Ingrese un ID de usuario");
            } else {
                actualizarTablaMultas();
            }
        }
    }

    public void actualizarTablaMultas() {

        DefaultTableModel modeloTabla = new DefaultTableModel() {
            @Override
            public boolean isCellEditable(int row, int column) { return false; }
        };

        modeloTabla.addColumn("Título Libro");
        modeloTabla.addColumn("Fecha Vencimiento");
        modeloTabla.addColumn("Días de Retraso");
        modeloTabla.addColumn("Total Multa (₡)");

        try {
            int idUser = Integer.parseInt(vista.txtIdUsuario.getText());
            double acumuladoTotal = 0;

            ResultSet rs = consultas.buscarMultasUsuario(idUser);
            if (rs == null || !rs.isBeforeFirst()) {
                System.out.println("DEBUG: No hay multas para el ID: " + idUser);
                vista.lblTotal.setText("₡ 0.00");
                modeloTabla.setRowCount(0); 
                vista.tablaMultas.setModel(modeloTabla);
                JOptionPane.showMessageDialog(null, "El usuario no tiene multas pendientes.");
                return;
            }

            while (rs.next()) {
                Object[] fila = new Object[4];
                fila[0] = rs.getString("titulo");
                fila[1] = rs.getString("fechaVencimiento");
                fila[2] = rs.getInt("dias_retraso") + " días";
                fila[3] = "₡ " + rs.getDouble("monto_multa");

                acumuladoTotal += rs.getDouble("monto_multa");
                modeloTabla.addRow(fila);
            }

            vista.tablaMultas.setModel(modeloTabla);
            vista.lblTotal.setText("₡ " + acumuladoTotal);
            vista.tablaMultas.repaint();
            vista.tablaMultas.revalidate();

        } catch (NumberFormatException nfe) {
            JOptionPane.showMessageDialog(null, "Error: El ID debe ser un número.");
        } catch (SQLException ex) {
            System.err.println("Error SQL: " + ex.getMessage());
            JOptionPane.showMessageDialog(null, "Error de conexión con la base de datos.");
        }
    } 
    private void limpiarTabla() {
        DefaultTableModel modelo = (DefaultTableModel) vista.tablaMultas.getModel();
        modelo.setRowCount(0);
        vista.lblTotal.setText("0.00");
    }
}

    


