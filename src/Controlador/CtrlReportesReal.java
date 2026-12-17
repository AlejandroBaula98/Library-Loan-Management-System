
package Controlador;

import Modelo.ConsultaPrestamo;
import Modelo.Prestamo;
import Vista.frmPrestamo;
import Vista.frmReportesReal;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.sql.ResultSet;
import javax.swing.table.DefaultTableModel;
import javax.swing.JOptionPane;

public class CtrlReportesReal implements ActionListener {

    private final ConsultaPrestamo consultas;
    private final frmReportesReal vista;

    public CtrlReportesReal(frmReportesReal vista, ConsultaPrestamo consultas) {
        this.vista = vista;
        this.consultas = consultas;

        this.vista.SalirReal.addActionListener(this);
    }

    public void iniciar() {
        vista.setTitle("Reporte General de Libros");
        vista.setLocationRelativeTo(null);

        cargarReporte();

        vista.setVisible(true);
    }

    public void cargarReporte() {
        try {
            DefaultTableModel modelo = new DefaultTableModel();

            modelo.addColumn("ID");
            modelo.addColumn("Título");
            modelo.addColumn("Autor");
            modelo.addColumn("Categoría");
            modelo.addColumn("Frecuencia");
            modelo.addColumn("Total");
            modelo.addColumn("Prestados");
            modelo.addColumn("En Biblioteca");

            vista.TablaReal.setModel(modelo);

            ResultSet rs = consultas.reporteGeneralLibros();

            if (rs != null) {
                while (rs.next()) {
                    Object[] fila = new Object[8];

                    fila[0] = rs.getInt("id");
                    fila[1] = rs.getString("titulo");
                    fila[2] = rs.getString("autor");
                    fila[3] = rs.getString("categoria");
                    fila[4] = rs.getInt("frecuencia");
                    fila[5] = rs.getInt("totalUnidades");
                    fila[6] = rs.getInt("prestados");
                    fila[7] = rs.getInt("enBiblioteca");

                    modelo.addRow(fila);
                }
            } else {
                JOptionPane.showMessageDialog(vista, "Error al cargar reporte");
            }

        } catch (Exception e) {
            JOptionPane.showMessageDialog(vista, "Error: " + e.getMessage());
            System.out.println("Error al cargar reporte: " + e.getMessage());
        }
    }

    @Override
    public void actionPerformed(ActionEvent e) {

        if (e.getSource() == vista.SalirReal) {
            vista.dispose();

            frmPrestamo vPrestamo = new frmPrestamo();
            Prestamo modelo = new Prestamo();
            ConsultaPrestamo consultas = new ConsultaPrestamo();

            CtrlPrestamo ctrl = new CtrlPrestamo(modelo, consultas, vPrestamo);
            ctrl.inicio();
        }
    }
}