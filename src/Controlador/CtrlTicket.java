package Controlador;

import Modelo.ConsultaPrestamo;
import Modelo.Usuario;
import Modelo.UsuarioService;
import Vista.frmTicket;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.time.LocalDate;
import javax.swing.JOptionPane;

public class CtrlTicket implements ActionListener {

    private frmTicket vista;
    private ConsultaPrestamo daoPrestamo;
    private UsuarioService serviceUser;
    private int idEstudiante;
    private int idLibro;
    private String tituloLibro;

    private CtrlPrestamo ctrlPadre;
    private CtrlEstudiante ctrlEstudiante;

    public CtrlTicket(frmTicket vista, ConsultaPrestamo daoP, int idEst, int idLib, String tituloL, CtrlPrestamo padre) {
        this.vista = vista;
        this.daoPrestamo = daoP;
        this.serviceUser = new UsuarioService();
        this.idEstudiante = idEst;
        this.idLibro = idLib;
        this.tituloLibro = tituloL;
        this.ctrlPadre = padre;
        this.ctrlEstudiante = null;

        cargarDatosTicket();
        this.vista.btnConfirmar.addActionListener(this);
    }

    public CtrlTicket(frmTicket vista, ConsultaPrestamo daoP, int idEst, int idLib, String tituloL, CtrlEstudiante estudiante) {
        this.vista = vista;
        this.daoPrestamo = daoP;
        this.serviceUser = new UsuarioService();
        this.idEstudiante = idEst;
        this.idLibro = idLib;
        this.tituloLibro = tituloL;
        this.ctrlPadre = null;
        this.ctrlEstudiante = estudiante;

        cargarDatosTicket();
        this.vista.btnConfirmar.addActionListener(this);
    }

    private void cargarDatosTicket() {
        Usuario u = serviceUser.buscarPorId(idEstudiante);

        if (u != null) {
            this.vista.lbldUsuario.setText(u.getNombre());
        } else {
            this.vista.lbldUsuario.setText(String.valueOf(idEstudiante));
        }

        this.vista.lblTituloLibro.setText(tituloLibro);
        this.vista.lblFechaSalida.setText(LocalDate.now().toString());
        this.vista.lblVencimiento.setText(LocalDate.now().plusDays(7).toString());
    }

    public void iniciar() {
        vista.setTitle("Confirmación de Préstamo");
        vista.setLocationRelativeTo(null);
        vista.setVisible(true);
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        if (e.getSource() == vista.btnConfirmar) {
            ejecutarPrestamo();
        }
    }

    private void ejecutarPrestamo() {
        if (daoPrestamo.reservarLibro(idEstudiante, idLibro)) {
            JOptionPane.showMessageDialog(null, "¡Reserva confirmada!");

            if (ctrlPadre != null) {
                ctrlPadre.cargarTabla("");
            }

            if (ctrlEstudiante != null) {
                ctrlEstudiante.cargarTablaLibros("");
            }

            vista.dispose();
        } else {
            JOptionPane.showMessageDialog(null, "Error al procesar la reserva.");
        }
    }
}