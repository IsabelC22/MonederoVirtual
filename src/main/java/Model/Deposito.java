package Model;

import java.time.LocalDate;

public class Deposito extends Transaccion {

    private Monedero monederoDestino;

    public Deposito(String codigo, LocalDate fecha, double monto, Monedero destino) {
        super(codigo, fecha, monto);
        this.monederoDestino = destino;
    }

    public Monedero getMonederoDestino() { return monederoDestino; }

    @Override
    public int calcularPuntos() {
        puntosGenerados = (int)(monto / 100.0) * 1;
        return puntosGenerados;
    }

    @Override
    public void ejecutar() {
        if (monederoDestino != null && monto > 0) {
            boolean ok = monederoDestino.depositar(monto);
            if (ok) monederoDestino.registrarTransaccion(this);
        }
    }

    @Override
    public boolean revertir() {
        if (monederoDestino == null) return false;
        if (monederoDestino.getSaldo() >= monto) {
            boolean ok = monederoDestino.retirar(monto);
            if (ok) {
                monederoDestino.getListaTransacciones().remove(this);
                puntosGenerados = 0;
                return true;
            }
        }
        return false;
    }
}
