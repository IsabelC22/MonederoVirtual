package Model;

import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors;

public class SistemaMonederoVirtual {

    private String nombre;
    private List<Cliente> listaClientes;
    private SistemaPuntos sistemaPuntos;
    private List<TransaccionProgramada> transaccionesProgramadas;
    private List<Beneficio> beneficiosDisponibles;

    private List<Transaccion> historialTransacciones;
    private Set<String> codigosRevertidos;

    public static final double BASE_TRANSFER_FEE = 10.0;
    public static final double BASE_WITHDRAW_FEE = 5.0;

    public static final double SALDO_ALERTA_THRESHOLD = 50.0;

    public SistemaMonederoVirtual(String nombre) {
        this.nombre = nombre;
        this.listaClientes = new ArrayList<>();
        this.sistemaPuntos = new SistemaPuntos(1.0, 2.0, 3.0, this);
        this.transaccionesProgramadas = new ArrayList<>();
        this.beneficiosDisponibles = new ArrayList<>();
        this.historialTransacciones = new ArrayList<>();
        this.codigosRevertidos = new HashSet<>();

        cargarBeneficiosIniciales();
    }

    private void cargarBeneficiosIniciales() {
        beneficiosDisponibles.add(new Beneficio("DESC-10%", 100,
                "10% descuento permanente en transferencias.",
                Beneficio.Tipo.DESCUENTO_TRANSFERENCIA, 10.0));

        beneficiosDisponibles.add(new Beneficio("RETIRO-GRATIS", 500,
                "Retiros gratis por 30 días.",
                Beneficio.Tipo.MES_SIN_CARGO_RETIROS, 0.0));

        beneficiosDisponibles.add(new Beneficio("BONO-50", 1000,
                "Bono inmediato de 50 unidades.",
                Beneficio.Tipo.BONO_SALDO, 50.0));
    }

    public void registrarCliente(Cliente c) {
        if (c == null) return;
        listaClientes.add(c);
        ServicioNotificaciones.notificar(c, "Registro exitoso", "Bienvenido a " + nombre);
    }

    public Cliente buscarCliente(String cedula) {
        if (cedula == null) return null;
        return listaClientes.stream()
                .filter(x -> cedula.equals(x.getCedula()))
                .findFirst()
                .orElse(null);
    }

    public List<Cliente> getListaClientes() { return new ArrayList<>(listaClientes); }
    public SistemaPuntos getSistemaPuntos() { return sistemaPuntos; }
    public List<Beneficio> getBeneficiosDisponibles() { return new ArrayList<>(beneficiosDisponibles); }

    public double calcularComisionTransferenciaParaCliente(Cliente c) {
        double base = BASE_TRANSFER_FEE;
        if (c == null) return base;

        double descRango = SistemaPuntos.descuentoTransferenciaPorRango(c.getRango());
        double after = base * (1 - descRango / 100.0);

        Beneficio b = c.getBeneficioTransferencia();
        if (b != null && b.getTipo() == Beneficio.Tipo.DESCUENTO_TRANSFERENCIA) {
            double val = b.getValor() > 0 ? b.getValor() : 10.0;
            after *= (1 - val / 100.0);
        }

        return after;
    }

    public double calcularComisionRetiroParaCliente(Cliente c) {
        double base = BASE_WITHDRAW_FEE;
        if (c == null) return base;

        double reduccion = SistemaPuntos.reduccionRetiroPorRango(c.getRango());
        if (Double.isInfinite(reduccion)) return 0.0;

        double after = Math.max(0.0, base - reduccion);

        if (c.getBeneficioRetiros() != null && c.getFechaExpiracionRetiros() != null &&
                !LocalDate.now().isAfter(c.getFechaExpiracionRetiros()))
            return 0.0;

        return after;
    }

    public void programarTransaccion(TransaccionProgramada tp) {
        if (tp == null) return;

        transaccionesProgramadas.add(tp);

        Cliente origen = tp.getClienteOrigen();
        if (origen == null && tp.getMonederoOrigen() != null)
            origen = tp.getMonederoOrigen().getCliente();

        if (origen != null)
            ServicioNotificaciones.notificar(origen, "Transacción programada",
                    "Programada para " + tp.getFechaEjecucion() + " por " + tp.getMonto());
    }

    public List<TransaccionProgramada> getTransaccionesProgramadas() {
        return new ArrayList<>(transaccionesProgramadas);
    }

    public void procesarTransaccionesProgramadas() {
        if (transaccionesProgramadas.isEmpty()) return;

        LocalDate hoy = LocalDate.now();
        transaccionesProgramadas.sort(Comparator.comparing(TransaccionProgramada::getFechaEjecucion));

        List<TransaccionProgramada> remover = new ArrayList<>();

        for (TransaccionProgramada tp : new ArrayList<>(transaccionesProgramadas)) {

            if (tp.getFechaEjecucion().isAfter(hoy)) break;

            boolean ok = false;

            try {

                if (tp.getTipo() == TransaccionProgramada.TipoTP.DEPOSITO) {
                    Monedero dest = tp.getMonederoDestino();
                    if (dest != null) {

                        Deposito d = new Deposito("DEP-" + System.currentTimeMillis(),
                                hoy, tp.getMonto(), dest);

                        d.ejecutar();
                        registrarEnHistorial(d);

                        Cliente cDest = dest.getCliente();
                        if (cDest != null) {
                            ServicioNotificaciones.notificar(cDest,
                                    "Depósito programado ejecutado",
                                    "Se depositaron " + tp.getMonto() + " en " + dest.getNombreMonedero());
                        }

                        ok = true;
                    }

                } else if (tp.getTipo() == TransaccionProgramada.TipoTP.TRANSFERENCIA) {

                    Monedero ori = tp.getMonederoOrigen();
                    Monedero dest = tp.getMonederoDestino();

                    if (ori != null && dest != null) {
                        Cliente cOri = ori.getCliente();
                        double com = calcularComisionTransferenciaParaCliente(cOri);

                        Transferencia t = new Transferencia("TRF-" + System.currentTimeMillis(),
                                hoy, tp.getMonto(), ori, dest, com);

                        t.ejecutar();
                        registrarEnHistorial(t);

                        if (cOri != null) {
                            ServicioNotificaciones.notificar(cOri,
                                    "Transferencia programada ejecutada",
                                    "Se enviaron " + tp.getMonto() + " desde " + ori.getNombreMonedero());
                        }

                        Cliente cDest = dest.getCliente();
                        if (cDest != null)
                            ServicioNotificaciones.notificar(cDest,
                                    "Transferencia recibida (programada)",
                                    "Has recibido " + tp.getMonto() + " en " + dest.getNombreMonedero());

                        ok = true;
                    }
                }

            } catch (Exception e) {
                ok = false;

                Cliente notif = tp.getClienteOrigen();
                if (notif == null && tp.getMonederoOrigen() != null)
                    notif = tp.getMonederoOrigen().getCliente();

                if (notif != null)
                    ServicioNotificaciones.notificar(notif, "Transacción programada - fallo",
                            "Falló la programada del " + tp.getFechaEjecucion() + ": " + e.getMessage());
            }

            if (ok) {
                tp.reprogramar();
                if (tp.getFrecuencia() == null || tp.getFrecuencia() == TipoFrecuencia.UNICA)
                    remover.add(tp);
            } else remover.add(tp);
        }

        transaccionesProgramadas.removeAll(remover);
    }

    public void registrarEnHistorial(Transaccion t) {
        if (t == null) return;

        t.calcularPuntos();

        historialTransacciones.add(t);

        Cliente c = null;

        if (t instanceof Deposito d && d.getMonederoDestino() != null)
            c = d.getMonederoDestino().getCliente();

        if (t instanceof Retiro r && r.getMonederoOrigen() != null)
            c = r.getMonederoOrigen().getCliente();

        if (t instanceof Transferencia tr && tr.getMonederoOrigen() != null)
            c = tr.getMonederoOrigen().getCliente();

        if (c != null)
            sistemaPuntos.actualizarPuntos(c, t.getPuntosGenerados());
    }
    // ------------------------------------------------------

    public List<Transaccion> getHistorialTransacciones() {
        return new ArrayList<>(historialTransacciones);
    }

    public Set<String> getCodigosRevertidos() {
        return new HashSet<>(codigosRevertidos);
    }

    public boolean revertirTransaccionPorCodigo(String codigo) {
        if (codigo == null || codigo.isBlank()) return false;

        for (int i = historialTransacciones.size() - 1; i >= 0; i--) {

            Transaccion t = historialTransacciones.get(i);
            if (t == null) continue;

            if (codigo.equals(t.getCodigo())) {

                boolean ok = t.revertir();

                if (ok) {
                    codigosRevertidos.add(codigo);

                    if (t instanceof Transferencia tr) {
                        Cliente o = tr.getMonederoOrigen() != null ? tr.getMonederoOrigen().getCliente() : null;
                        Cliente d = tr.getMonederoDestino() != null ? tr.getMonederoDestino().getCliente() : null;

                        if (o != null)
                            ServicioNotificaciones.notificar(o, "Reversión",
                                    "Se revirtió la transferencia " + codigo);

                        if (d != null)
                            ServicioNotificaciones.notificar(d, "Reversión",
                                    "Se revirtió la transferencia " + codigo);

                    } else if (t instanceof Retiro r) {
                        Monedero m = r.getMonederoOrigen();
                        if (m != null && m.getCliente() != null)
                            ServicioNotificaciones.notificar(m.getCliente(), "Reversión",
                                    "Se revirtió el retiro " + codigo);

                    } else if (t instanceof Deposito d) {
                        Monedero m = d.getMonederoDestino();
                        if (m != null && m.getCliente() != null)
                            ServicioNotificaciones.notificar(m.getCliente(), "Reversión",
                                    "Se revirtió el depósito " + codigo);
                    }

                    return true;
                }

                return false;
            }
        }

        return false;
    }

    public boolean verificarIntegridadRecursiva() {
        for (Cliente c : listaClientes) {
            if (c == null) continue;

            for (Monedero m : c.getListaMonederos()) {

                double saldoCalc = 0.0;

                List<Transaccion> txs = new ArrayList<>(m.getListaTransacciones());
                txs.sort(Comparator.comparing(Transaccion::getFecha));

                for (Transaccion t : txs) {

                    if (t instanceof Deposito d) {
                        saldoCalc += d.getMonto();

                    } else if (t instanceof Retiro r) {
                        saldoCalc -= (r.getMonto() + r.getComision());

                    } else if (t instanceof Transferencia tr) {

                        if (tr.getMonederoOrigen() == m)
                            saldoCalc -= (tr.getMonto() + tr.getComision());

                        if (tr.getMonederoDestino() == m)
                            saldoCalc += tr.getMonto();
                    }
                }

                if (Math.abs(saldoCalc - m.getSaldo()) > 0.001)
                    return false;
            }
        }

        return true;
    }

    public void generarYEnviarReporte(Cliente c) {
        if (c == null) return;
        String r = c.generarReporteGastos();
        ServicioNotificaciones.notificar(c, "Reporte de gastos", r);
    }

    public AnalizadorGasto getAnalizadorGasto() { return new AnalizadorGasto(); }
    public String getNombre() { return nombre; }

    public List<String> getResumenHistorial() {
        return historialTransacciones.stream()
                .map(t -> {
                    String estado = codigosRevertidos.contains(t.getCodigo()) ? "REVERTIDA" : "EJECUTADA";
                    String tipo = t.getClass().getSimpleName();
                    int pts = t.getPuntosGenerados();

                    return String.format("[%s] %s | %s | %.2f | %s | Puntos: %d",
                            estado, t.getCodigo(), tipo, t.getMonto(), t.getFecha(), pts);
                })
                .collect(Collectors.toList());
    }
}
