package Controlador;

import Modelo.Prestamo;
import Modelo.ConsultaPrestamo;
import Modelo.Usuario;
import Modelo.UsuarioService;
import Vista.LogIn;
import Vista.frmPrestamoE;
import Vista.frmTicket;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.KeyEvent;
import java.awt.event.KeyListener;
import java.sql.ResultSet;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import javax.swing.JOptionPane;
import javax.swing.table.DefaultTableModel;

public class CtrlEstudiante implements ActionListener, KeyListener {

    private final ConsultaPrestamo consultas;
    private final frmPrestamoE vista;
    private final Usuario usuarioLogueado;

    public CtrlEstudiante(frmPrestamoE vista, ConsultaPrestamo consultas, Usuario usuario) {
        this.vista = vista;
        this.consultas = consultas;
        this.usuarioLogueado = usuario;

        this.vista.btnRegistrar.addActionListener(this);
        this.vista.btnDevolver.addActionListener(this);
        this.vista.btnReporte.addActionListener(this);
        this.vista.btnSalir.addActionListener(this);
        this.vista.txtBusqueda.addKeyListener(this);
    }

    public void iniciar() {
        vista.setTitle("Panel de Estudiante - " + usuarioLogueado.getNombre());
        vista.setLocationRelativeTo(null);
        cargarTablaLibros("");
        vista.setVisible(true);
        verificarNotificaciones();
    }

    public void verificarNotificaciones() {
        try {
            ResultSet rs = consultas.obtenerHistorialPorUsuario(usuarioLogueado.getId());
            boolean tieneAlertas = false;

            while (rs != null && rs.next()) {
                String titulo = rs.getString("titulo");
                String fVenc = rs.getString("fechaVencimiento");
                String fDev = rs.getString("fechaDevolucion");

                if (fDev == null || fDev.equalsIgnoreCase("Pendiente")) {
                    LocalDate hoy = LocalDate.now();
                    LocalDate vencimiento = LocalDate.parse(fVenc);
                    long dias = ChronoUnit.DAYS.between(hoy, vencimiento);

                    if (dias < 0) {
                        JOptionPane.showMessageDialog(
                                vista,
                                "¡¡RECORDATORIO DE DEVOLUCIÓN!!\n\n"
                                + "El libro: '" + titulo + "'\n"
                                + "Venció hace: " + Math.abs(dias) + " días.\n"
                                + "Por favor, entrégalo en el mostrador para evitar más multas.",
                                "¡Libro con Retraso!",
                                JOptionPane.ERROR_MESSAGE
                        );
                        tieneAlertas = true;
                    } else if (dias <= 2) {
                        String tiempo = (dias == 0) ? "HOY" : "en " + dias + " días";
                        JOptionPane.showMessageDialog(
                                vista,
                                "PRÓXIMO VENCIMIENTO\n\n"
                                + "El libro: '" + titulo + "'\n"
                                + "Vence: " + tiempo + ".\n"
                                + "No olvides devolverlo a tiempo.",
                                "Aviso de Vencimiento",
                                JOptionPane.WARNING_MESSAGE
                        );
                        tieneAlertas = true;
                    }
                }
            }

            if (!tieneAlertas) {
                System.out.println("El usuario no tiene libros pendientes por vencer.");
            }

        } catch (Exception e) {
            System.err.println("Error al procesar notificaciones: " + e.getMessage());
        }
    }

    public void cargarTablaLibros(String valor) {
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

        vista.jtLibros.setModel(modeloTabla);
        modeloTabla.setRowCount(0);

        try {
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
            System.err.println("Error en cargarTablaLibros: " + e.getMessage());
        }
    }

    @Override
    public void actionPerformed(ActionEvent e) {

        if (e.getSource() == vista.btnRegistrar) {
            int fila = vista.jtLibros.getSelectedRow();

            if (fila != -1) {
                int idLibro = Integer.parseInt(vista.jtLibros.getValueAt(fila, 0).toString());
                String titulo = vista.jtLibros.getValueAt(fila, 1).toString();
                String estado = vista.jtLibros.getValueAt(fila, 4).toString();

                if (estado.equalsIgnoreCase("Disponible")) {
                    frmTicket vTicket = new frmTicket();

                    CtrlTicket ctrlT = new CtrlTicket(
                            vTicket,
                            consultas,
                            usuarioLogueado.getId(),
                            idLibro,
                            titulo,
                            this
                    );

                    ctrlT.iniciar();
                } else {
                    JOptionPane.showMessageDialog(null, "El libro ya se encuentra prestado.");
                }
            } else {
                JOptionPane.showMessageDialog(null, "Seleccione un libro de la tabla.");
            }
        }

        if (e.getSource() == vista.btnDevolver) {
            int fila = vista.jtLibros.getSelectedRow();

            if (fila != -1) {
                int idLibro = Integer.parseInt(vista.jtLibros.getValueAt(fila, 0).toString());
                Prestamo p = new Prestamo();
                p.setIdLibro(idLibro);
                p.setIdUsuario(usuarioLogueado.getId());

                if (consultas.registrarDevolucion(p)) {
                    JOptionPane.showMessageDialog(null, "Devolución procesada correctamente.");
                    cargarTablaLibros("");
                } else {
                    JOptionPane.showMessageDialog(null, "No tiene un préstamo activo de este libro.");
                }
            } else {
                JOptionPane.showMessageDialog(null, "Seleccione un libro para devolver.");
            }
        }

        if (e.getSource() == vista.btnReporte) {
            Vista.frmReporteE vReporte = new Vista.frmReporteE();
            vReporte.lblNombreEstudiante.setText("Historial de: " + usuarioLogueado.getNombre());
            llenarTablaHistorial(vReporte.tablaHistorial);
            vReporte.btnCerrar.addActionListener(ae -> vReporte.dispose());
            vReporte.setLocationRelativeTo(null);
            vReporte.setVisible(true);
        }

        if (e.getSource() == vista.btnSalir) {
            vista.dispose();
            LogIn vLogin = new LogIn();
            UsuarioService service = new UsuarioService();
            CtrlLogin ctrl = new CtrlLogin(vLogin, service);
            ctrl.iniciar();
        }
    }

    private void llenarTablaHistorial(javax.swing.JTable tabla) {
        DefaultTableModel modeloH = new DefaultTableModel();
        modeloH.addColumn("Libro");
        modeloH.addColumn("Salida");
        modeloH.addColumn("Vencimiento");
        modeloH.addColumn("Devolución");
        modeloH.addColumn("Retraso (Días)");
        modeloH.addColumn("Multa (₡)");
        tabla.setModel(modeloH);

        try {
            ResultSet rs = consultas.obtenerHistorialPorUsuario(usuarioLogueado.getId());

            while (rs != null && rs.next()) {
                Object[] fila = new Object[6];
                fila[0] = rs.getString("titulo");
                fila[1] = rs.getString("fechaSalida");

                String fVenc = rs.getString("fechaVencimiento");
                fila[2] = fVenc;

                String fDev = rs.getString("fechaDevolucion");
                fila[3] = (fDev == null) ? "Pendiente" : fDev;

                long diasRetraso = 0;
                LocalDate venc = LocalDate.parse(fVenc);
                LocalDate ref = (fDev == null) ? LocalDate.now() : LocalDate.parse(fDev);

                if (ref.isAfter(venc)) {
                    diasRetraso = ChronoUnit.DAYS.between(venc, ref);
                }

                fila[4] = (diasRetraso > 0) ? diasRetraso : 0;
                fila[5] = rs.getDouble("montoMulta");
                modeloH.addRow(fila);
            }
        } catch (Exception ex) {
            System.err.println("Error en tabla historial: " + ex.getMessage());
        }
    }

    @Override
    public void keyReleased(KeyEvent e) {
        if (e.getSource() == vista.txtBusqueda) {
            cargarTablaLibros(vista.txtBusqueda.getText().trim());
        }
    }

    @Override
    public void keyTyped(KeyEvent e) {
    }

    @Override
    public void keyPressed(KeyEvent e) {
    }
}

