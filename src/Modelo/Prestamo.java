
package Modelo;

import javax.swing.JOptionPane;


public class Prestamo extends Transaccion{


    private String fechaVencimiento;
    private double multa;
    private int diasRetraso;

    public Prestamo(int idLibro, int idUsuario, String fechaVencimiento, String fecha) {
        this.idLibro = idLibro;
        this.idUsuario = idUsuario;
        this.fechaVencimiento = fechaVencimiento;
        this.fecha = fecha;
    }

    public Prestamo() {
    }

    public String getFechaVencimiento() {
        return fechaVencimiento;
    }

    public void setFechaVencimiento(String fechaVencimiento) {
        this.fechaVencimiento = fechaVencimiento;
    }

    public double getMulta() {
        return multa;
    }

    public double calcularMulta(int diasRetraso) {
        if (diasRetraso > 0) {
            this.multa = diasRetraso * 500; 
        } else {
            this.multa = 0.0;
        }
        return this.multa;
    }

    public int getDiasRetraso() {
        return diasRetraso;
    }

    public void setDiasRetraso(int diasRetraso) {
        this.diasRetraso = diasRetraso;
    }


}

