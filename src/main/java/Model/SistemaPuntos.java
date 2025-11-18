package Model;

public class SistemaPuntos {

    private double factorDeposito;
    private double factorRetiro;
    private double factorTransferencia;
    private SistemaMonederoVirtual sistema;

    public SistemaPuntos(double fDep, double fRet, double fTrans, SistemaMonederoVirtual sistema) {
        this.factorDeposito = fDep;
        this.factorRetiro = fRet;
        this.factorTransferencia = fTrans;
        this.sistema = sistema;
    }

    public int calcularPuntos(Transaccion t) {
        int pts = 0;

        if (t instanceof Deposito) {
            pts = (int) (t.getMonto() / 100 * factorDeposito);
        }
        if (t instanceof Retiro) {
            pts = (int) (t.getMonto() / 100 * factorRetiro);
        }
        if (t instanceof Transferencia) {
            pts = (int) (t.getMonto() / 100 * factorTransferencia);
        }

        t.asignarPuntos(pts);

        return pts;
    }

    public void actualizarPuntos(Cliente c, int puntosGanados) {
        if (c == null) return;
        c.incrementarPuntosActuales(puntosGanados);
        c.incrementarPuntosTotales(puntosGanados);
        actualizarRango(c);
    }

    private void actualizarRango(Cliente c) {
        int puntos = c.getPuntosTotales();

        if (puntos >= 5000)       c.setRango(RangoCliente.PLATINO);
        else if (puntos >= 2000)  c.setRango(RangoCliente.ORO);
        else if (puntos >= 500)   c.setRango(RangoCliente.PLATA);
        else                      c.setRango(RangoCliente.BRONCE);
    }

    public static double descuentoTransferenciaPorRango(RangoCliente r) {
        return switch (r) {
            case BRONCE -> 0;
            case PLATA  -> 10;
            case ORO    -> 20;
            case PLATINO -> 30;
        };
    }

    public static double reduccionRetiroPorRango(RangoCliente r) {
        return switch (r) {
            case BRONCE -> 0;
            case PLATA  -> 1.0;
            case ORO    -> 2.0;
            case PLATINO -> 5.0;
        };
    }
}
