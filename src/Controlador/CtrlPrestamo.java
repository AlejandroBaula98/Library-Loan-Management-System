package Controlador;

import Modelo.Prestamo;
import Modelo.ConsultaPrestamo;
import Vista.frmPrestamo;
import Vista.frmTicket;
import Vista.frmReportes;
import Vista.frmReportesReal;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.sql.ResultSet;
import javax.swing.JOptionPane;
import javax.swing.table.DefaultTableModel;

public class CtrlPrestamo implements ActionListener {

    private final Prestamo modelo;
    private final ConsultaPrestamo consultas;
    private final frmPrestamo vista;

    public CtrlPrestamo(Prestamo modelo, ConsultaPrestamo consultas, frmPrestamo vista) {
        this.modelo = modelo;
        this.consultas = consultas;
        this.vista = vista;

        this.vista.btnRegistrar.addActionListener(this);
        this.vista.btnDevolver.addActionListener(this);
        this.vista.Reportes1.addActionListener(this);
        this.vista.ReportesReal.addActionListener(this);
        this.vista.btnAgregarLibro.addActionListener(this);
        this.vista.btnEliminarLibro.addActionListener(this);

        this.vista.txtBusqueda.addKeyListener(new KeyAdapter() {
            @Override
            public void keyReleased(KeyEvent e) {
                cargarTabla(vista.txtBusqueda.getText().trim());
            }
        });
    }

    public void inicio() {
        vista.setTitle("Busqueda en la Biblioteca Digital");
        vista.setLocationRelativeTo(null);
        vista.setVisible(true);
        cargarTabla("");
    }

    public void cargarTabla(String valor) {
        try {
            DefaultTableModel modeloTabla = new DefaultTableModel() {
                @Override
                public boolean isCellEditable(int row, int column) {
                    return false;
                }
            };

            modeloTabla.addColumn("ID");
            modeloTabla.addColumn("Título");
            modeloTabla.addColumn("Autor");
            modeloTabla.addColumn("Categoría");
            modeloTabla.addColumn("Estado");

            vista.tablaCatalogo.setModel(modeloTabla);

            ResultSet rs = consultas.listarLibros(valor);

            if (rs != null) {
                while (rs.next()) {
                    Object[] filas = new Object[5];
                    filas[0] = rs.getInt("id");
                    filas[1] = rs.getString("titulo");
                    filas[2] = rs.getString("autor");
                    filas[3] = rs.getString("categoria");
                    filas[4] = rs.getString("estado");
                    modeloTabla.addRow(filas);
                }
            }

        } catch (Exception e) {
            System.err.println("Error al llenar tabla: " + e.getMessage());
        }
    }

    @Override
    public void actionPerformed(ActionEvent e) {

        if (e.getSource() == vista.Reportes1) {
            frmReportes vReportes = new frmReportes();
            ConsultaPrestamo consultasHistorial = new ConsultaPrestamo();
            CtrlReportes ctrl = new CtrlReportes(consultasHistorial, vReportes);
            ctrl.iniciar();
        }

        if (e.getSource() == vista.ReportesReal) {
            frmReportesReal vReportesReal = new frmReportesReal();
            ConsultaPrestamo consultasReporte = new ConsultaPrestamo();
            CtrlReportesReal ctrl = new CtrlReportesReal(vReportesReal, consultasReporte);
            ctrl.iniciar();
        }

        if (e.getSource() == vista.btnRegistrar) {
            int fila = vista.tablaCatalogo.getSelectedRow();

            if (fila != -1) {
                int idLibro = Integer.parseInt(vista.tablaCatalogo.getValueAt(fila, 0).toString());
                String titulo = vista.tablaCatalogo.getValueAt(fila, 1).toString();

                String idUserStr = JOptionPane.showInputDialog(
                        null,
                        "Ingrese el ID del Estudiante para:\n" + titulo
                );

                if (idUserStr != null && !idUserStr.isEmpty()) {
                    try {
                        int idUsuario = Integer.parseInt(idUserStr);

                        frmTicket vTicket = new frmTicket();
                        ConsultaPrestamo dao = new ConsultaPrestamo();

                        CtrlTicket ctrl = new CtrlTicket(vTicket, dao, idUsuario, idLibro, titulo, this);
                        ctrl.iniciar();

                    } catch (NumberFormatException ex) {
                        JOptionPane.showMessageDialog(null, "Ingrese un ID válido");
                    }
                }

            } else {
                JOptionPane.showMessageDialog(null, "Seleccione un libro");
            }
        }

        if (e.getSource() == vista.btnDevolver) {
            int fila = vista.tablaCatalogo.getSelectedRow();

            if (fila != -1) {
                int idLibro = Integer.parseInt(vista.tablaCatalogo.getValueAt(fila, 0).toString());
                modelo.setIdLibro(idLibro);

                if (consultas.registrarDevolucion(modelo)) {
                    JOptionPane.showMessageDialog(null, "Devolución realizada");
                } else {
                    JOptionPane.showMessageDialog(null, "No existe préstamo activo");
                }

                cargarTabla("");

            } else {
                JOptionPane.showMessageDialog(null, "Seleccione un libro");
            }
        }

        if (e.getSource() == vista.btnAgregarLibro) {

            String titulo = JOptionPane.showInputDialog(null, "Ingrese el título del libro:");
            String autor = JOptionPane.showInputDialog(null, "Ingrese el autor del libro:");
            String categoria = JOptionPane.showInputDialog(null, "Ingrese la categoría del libro:");

            if (titulo == null || autor == null || categoria == null) {
                return;
            }

            titulo = titulo.trim();
            autor = autor.trim();
            categoria = categoria.trim();

            if (titulo.isEmpty() || autor.isEmpty() || categoria.isEmpty()) {
                JOptionPane.showMessageDialog(null, "Complete todos los campos");
                return;
            }

            if (consultas.agregarLibro(titulo, autor, categoria)) {
                JOptionPane.showMessageDialog(null, "Libro agregado correctamente");
                cargarTabla("");
            } else {
                JOptionPane.showMessageDialog(null, "No se pudo agregar el libro");
            }
        }

        if (e.getSource() == vista.btnEliminarLibro) {
            int fila = vista.tablaCatalogo.getSelectedRow();

            if (fila == -1) {
                JOptionPane.showMessageDialog(null, "Seleccione un libro para eliminar");
                return;
            }

            int idLibro = Integer.parseInt(vista.tablaCatalogo.getValueAt(fila, 0).toString());
            String titulo = vista.tablaCatalogo.getValueAt(fila, 1).toString();

            int confirmar = JOptionPane.showConfirmDialog(
                    null,
                    "¿Desea eliminar el libro: " + titulo + "?",
                    "Confirmar eliminación",
                    JOptionPane.YES_NO_OPTION
            );

            if (confirmar == JOptionPane.YES_OPTION) {
                if (consultas.eliminarLibro(idLibro)) {
                    JOptionPane.showMessageDialog(null, "Libro eliminado correctamente");
                    cargarTabla("");
                } else {
                    JOptionPane.showMessageDialog(null, "No se pudo eliminar el libro");
                }
            }
        }
    }
}