
package Modelo;

import javax.swing.JOptionPane;


public class Reserva extends Transaccion{

    private String estadoReserva; 

    public Reserva(int idLibro, int idUsuario, String fecha) {
        this.idLibro = idLibro;
        this.idUsuario = idUsuario;
        this.fecha = fecha;
        this.estadoReserva = "Activa";
    }

  
}

