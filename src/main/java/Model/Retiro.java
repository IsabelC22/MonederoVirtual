package Model;

import java.time.LocalDate;

public class Retiro extends Transaccion {

    private Monedero monederoOrigen;
    private double comision;

    public Retiro(String codigo, LocalDate fecha, double monto, Monedero origen, double comision) {
        super(codigo, fecha, monto);
        this.monederoOrigen = origen;
        this.comision = comision;
    }

    public Monedero getMonederoOrigen() { return monederoOrigen; }
    public double getComision() { return comision; }

    @Override
    public int calcularPuntos() {
        puntosGenerados = (int)(monto / 100.0) * 2;
        return puntosGenerados;
    }

    @Override
    public void ejecutar() {
        if (monederoOrigen != null && monto > 0) {
            double total = monto + comision;
            if (monederoOrigen.getSaldo() >= total) {
                boolean ok = monederoOrigen.retirar(total);
                if (ok) monederoOrigen.registrarTransaccion(this);
            }
        }
    }

    @Override
    public boolean revertir() {
        if (monederoOrigen == null) return false;
        double total = monto + comision;
        boolean ok = monederoOrigen.depositar(total);
        if (ok) {
            monederoOrigen.getListaTransacciones().remove(this);
            puntosGenerados = 0;
            return true;
        }
        return false;
    }
}
