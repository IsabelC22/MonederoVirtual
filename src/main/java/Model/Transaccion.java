package Model;

import java.time.LocalDate;

public abstract class Transaccion {

    protected String codigo;
    protected LocalDate fecha;
    protected double monto;

    protected int puntosGenerados;

    public Transaccion(String codigo, LocalDate fecha, double monto) {
        this.codigo = codigo;
        this.fecha = fecha;
        this.monto = monto;
        this.puntosGenerados = 0;
    }

    public String getCodigo() { return codigo; }
    public LocalDate getFecha() { return fecha; }
    public double getMonto() { return monto; }
    public int getPuntosGenerados() { return puntosGenerados; }

    public void asignarPuntos(int pts) { this.puntosGenerados = pts; }

    public abstract int calcularPuntos();
    public abstract void ejecutar();

    public abstract boolean revertir();

    @Override
    public String toString() {
        return codigo + " | Fecha: " + fecha +
                " | Monto: " + monto +
                " | Puntos: " + puntosGenerados;
    }
}
