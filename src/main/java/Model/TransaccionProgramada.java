package Model;

import java.time.LocalDate;

public class TransaccionProgramada extends Transaccion {

    public enum TipoTP { DEPOSITO, TRANSFERENCIA }

    private TipoTP tipo;
    private Cliente clienteOrigen;
    private Cliente clienteDestino;
    private Monedero monederoOrigen;
    private Monedero monederoDestino;
    private LocalDate fechaEjecucion;
    private TipoFrecuencia frecuencia;

    public TransaccionProgramada(
            String codigo,
            TipoTP tipo,
            Cliente clienteOrigen,
            Monedero monederoOrigen,
            Cliente clienteDestino,
            Monedero monederoDestino,
            double monto,
            LocalDate fechaEjecucion,
            TipoFrecuencia frecuencia
    ) {
        super(codigo, fechaEjecucion, monto);
        this.tipo = tipo;
        this.clienteOrigen = clienteOrigen;
        this.monederoOrigen = monederoOrigen;
        this.clienteDestino = clienteDestino;
        this.monederoDestino = monederoDestino;
        this.fechaEjecucion = fechaEjecucion;
        this.frecuencia = frecuencia;
    }

    public TipoTP getTipo() { return tipo; }
    public Cliente getClienteOrigen() { return clienteOrigen; }
    public Cliente getClienteDestino() { return clienteDestino; }
    public Monedero getMonederoOrigen() { return monederoOrigen; }
    public Monedero getMonederoDestino() { return monederoDestino; }
    public LocalDate getFechaEjecucion() { return fechaEjecucion; }
    public TipoFrecuencia getFrecuencia() { return frecuencia; }

    public void reprogramar() {
        if (frecuencia == TipoFrecuencia.UNICA) return;

        switch (frecuencia) {
            case DIARIA -> fechaEjecucion = fechaEjecucion.plusDays(1);
            case SEMANAL -> fechaEjecucion = fechaEjecucion.plusWeeks(1);
            case MENSUAL -> fechaEjecucion = fechaEjecucion.plusMonths(1);
        }
    }

    @Override
    public int calcularPuntos() {
        return 0;
    }

    @Override
    public void ejecutar() {
    }

    @Override
    public boolean revertir() {
        return false;
    }
}
