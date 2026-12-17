package Controlador;

import Vista.LogIn;
import Vista.frmPrestamo;
import Vista.frmPrestamoE;
import Modelo.Prestamo;
import Modelo.ConsultaPrestamo;
import Modelo.Usuario;
import Modelo.UsuarioService;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import javax.swing.JOptionPane;

public class CtrlLogin implements ActionListener {

    private final LogIn vista;
    private final UsuarioService usuarioService;

    public CtrlLogin(LogIn vista, UsuarioService usuarioService) {
        this.vista = vista;
        this.usuarioService = usuarioService;

        this.vista.LogIn1.addActionListener(this);
        this.vista.Salir1.addActionListener(this);
    }

    public void iniciar() {
        vista.setTitle("Inicio de Sesión - Sistema de Biblioteca Digital");
        vista.setLocationRelativeTo(null);
        vista.setVisible(true);
    }

    @Override
    public void actionPerformed(ActionEvent e) {

        //  Login
        if (e.getSource() == vista.LogIn1) {
            String acceso = vista.Categoria1.getText().trim();
            String correo = vista.Username1.getText().trim();
            String password = new String(vista.Password1.getPassword()).trim();

            // Validar campos vacíos
            if (acceso.isEmpty() || correo.isEmpty() || password.isEmpty()) {
                JOptionPane.showMessageDialog(null, "Por favor, complete todos los campos");
                return;
            }

            Usuario u = usuarioService.login(correo, password, acceso);

            if (u != null) {

                //ROL DE ESTUDIANTE
                if (u.getRol().equalsIgnoreCase("estudiante")) {
                    JOptionPane.showMessageDialog(null, "Acceso concedido. Bienvenido Estudiante: " + u.getNombre());
                    frmPrestamoE vPrestamoE = new frmPrestamoE();
                    ConsultaPrestamo consultas = new ConsultaPrestamo();
                    CtrlEstudiante ctrlE = new CtrlEstudiante(vPrestamoE, consultas, u);
                    ctrlE.iniciar();
                    vista.dispose();
                } else if (u.getRol().equalsIgnoreCase("ADMIN")) {
                    JOptionPane.showMessageDialog(null, "Acceso concedido. Bienvenido Admin: " + u.getNombre());
                    frmPrestamo vPrestamo = new frmPrestamo();
                    Prestamo modelo = new Prestamo();
                    ConsultaPrestamo consultas = new ConsultaPrestamo();
                    CtrlPrestamo ctrlP = new CtrlPrestamo(modelo, consultas, vPrestamo);
                    ctrlP.inicio();
                    vista.dispose();
                }
            } else {
                JOptionPane.showMessageDialog(null, "Correo, contraseña o acceso incorrectos.");
            }
        }
    }
}
