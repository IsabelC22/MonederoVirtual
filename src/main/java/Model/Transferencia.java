package Model;

import java.time.LocalDate;

public class Transferencia extends Transaccion {

    private Monedero monederoOrigen;
    private Monedero monederoDestino;
    private double comision;

    public Transferencia(String codigo, LocalDate fecha, double monto,
                         Monedero origen, Monedero destino, double comision) {
        super(codigo, fecha, monto);
        this.monederoOrigen = origen;
        this.monederoDestino = destino;
        this.comision = comision;
    }

    public Monedero getMonederoOrigen() { return monederoOrigen; }
    public Monedero getMonederoDestino() { return monederoDestino; }
    public double getComision() { return comision; }

    @Override
    public int calcularPuntos() {
        puntosGenerados = (int)(monto / 100.0) * 3;
        return puntosGenerados;
    }

    @Override
    public void ejecutar() {
        if (monederoOrigen == null || monederoDestino == null || monto <= 0) return;
        double total = monto + comision;
        if (monederoOrigen.getSaldo() >= total) {
            boolean retirado = monederoOrigen.retirar(total);
            if (!retirado) return;
            boolean depositado = monederoDestino.depositar(monto);
            if (depositado) {
                monederoOrigen.registrarTransaccion(this);
                monederoDestino.registrarTransaccion(this);
            } else {
                monederoOrigen.depositar(total);
            }
        }
    }

    @Override
    public boolean revertir() {
        if (monederoDestino == null || monederoOrigen == null) return false;
        if (monederoDestino.getSaldo() >= monto) {
            boolean retirado = monederoDestino.retirar(monto);
            if (retirado) {
                monederoOrigen.depositar(monto + comision);
                monederoOrigen.getListaTransacciones().remove(this);
                monederoDestino.getListaTransacciones().remove(this);
                puntosGenerados = 0;
                return true;
            }
        }
        return false;
    }
}
