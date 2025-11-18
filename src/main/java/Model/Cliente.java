package Model;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class Cliente {

    private String nombre;
    private String cedula;
    private String password;
    private RangoCliente rango;

    private int puntosActuales;
    private int puntosTotales;

    private String correo;
    private String telefono;

    private List<Monedero> listaMonederos;
    private List<Beneficio> listaBeneficios;
    private List<Notificacion> listaNotificaciones;

    private Beneficio beneficioTransferencia;
    private Beneficio beneficioRetiros;
    private LocalDate fechaExpiracionRetiros;

    public Cliente(String nombre, String cedula, String password, String correo, String telefono) {
        this.nombre = nombre;
        this.cedula = cedula;
        this.password = password;
        this.correo = correo;
        this.telefono = telefono;

        this.rango = RangoCliente.BRONCE;
        this.puntosActuales = 0;
        this.puntosTotales = 0;

        this.listaMonederos = new ArrayList<>();
        this.listaBeneficios = new ArrayList<>();
        this.listaNotificaciones = new ArrayList<>();
    }

    public String getNombre() { return nombre; }
    public String getCedula() { return cedula; }
    public String getCorreo() { return correo; }
    public String getTelefono() { return telefono; }
    public String getPassword() { return password; }
    public int getPuntosActuales() { return puntosActuales; }
    public int getPuntosTotales() { return puntosTotales; }
    public RangoCliente getRango() { return rango; }
    public List<Monedero> getListaMonederos() { return listaMonederos; }
    public List<Beneficio> getListaBeneficios() { return listaBeneficios; }
    public List<Notificacion> getListaNotificaciones() { return listaNotificaciones; }

    public Beneficio getBeneficioTransferencia() { return beneficioTransferencia; }
    public Beneficio getBeneficioRetiros() { return beneficioRetiros; }
    public LocalDate getFechaExpiracionRetiros() { return fechaExpiracionRetiros; }

    @Override
    public String toString() {
        return nombre + " (" + cedula + ")";
    }

    public void setRango(RangoCliente r) { this.rango = r; }
    public void incrementarPuntosActuales(int p) { this.puntosActuales = Math.max(0, this.puntosActuales + p); }
    public void incrementarPuntosTotales(int p) { this.puntosTotales = Math.max(0, this.puntosTotales + p); }
    public void restarPuntosActuales(int p) { this.puntosActuales = Math.max(0, this.puntosActuales - p); }

    public void setBeneficioTransferencia(Beneficio b) { this.beneficioTransferencia = b; }
    public void setBeneficioRetiros(Beneficio b, LocalDate fechaExp) { this.beneficioRetiros = b; this.fechaExpiracionRetiros = fechaExp; }

    public boolean tieneBeneficiosActivos() { return beneficioTransferencia != null || beneficioRetiros != null; }

    public void agregarMonedero(Monedero m) {
        if (m == null) return;
        m.setCliente(this);
        listaMonederos.add(m);
    }

    public boolean existeNombreMonedero(String nombre) {
        return listaMonederos.stream().anyMatch(x -> x.getNombreMonedero().equalsIgnoreCase(nombre));
    }

    public Monedero buscarMonederoPorNombre(String nombre) {
        return listaMonederos.stream()
                .filter(x -> x.getNombreMonedero().equalsIgnoreCase(nombre))
                .findFirst().orElse(null);
    }

    public void agregarNotificacion(Notificacion n) {
        if (n != null) listaNotificaciones.add(n);
    }
    public void enviarNotificacion(String titulo, String mensaje) {
        ServicioNotificaciones.notificar(this, titulo, mensaje);
    }

    public boolean autenticar(String pass) {
        return password != null && password.equals(pass);
    }

    public boolean realizarDeposito(String nombreMonedero, double monto, SistemaPuntos sp) {
        Monedero m = buscarMonederoPorNombre(nombreMonedero);
        if (m == null || monto <= 0) return false;

        Deposito d = new Deposito("DEP-" + System.currentTimeMillis(), LocalDate.now(), monto, m);
        d.ejecutar();
        int pts = sp.calcularPuntos(d);
        sp.actualizarPuntos(this, pts);
        enviarNotificacion("Depósito realizado", "Has depositado " + monto + " en " + nombreMonedero);
        return true;
    }

    public boolean realizarRetiro(String nombreMonedero, double monto, SistemaPuntos sp, double comision) {
        Monedero m = buscarMonederoPorNombre(nombreMonedero);
        if (m == null || monto <= 0) return false;
        double total = monto + comision;
        if (m.getSaldo() < total) return false;

        Retiro r = new Retiro("RET-" + System.currentTimeMillis(), LocalDate.now(), monto, m, comision);
        r.ejecutar();
        int pts = sp.calcularPuntos(r);
        sp.actualizarPuntos(this, pts);
        enviarNotificacion("Retiro realizado", "Has retirado " + monto + " del monedero " + nombreMonedero);
        return true;
    }

    public boolean transferir(String nombreOrigen, String nombreDestino, double monto,
                              SistemaPuntos sp, double comision, Cliente clienteDestino) {

        Monedero origen = buscarMonederoPorNombre(nombreOrigen);
        Monedero destino = clienteDestino.buscarMonederoPorNombre(nombreDestino);

        if (origen == null || destino == null || monto <= 0) return false;
        if (origen.getSaldo() < monto + comision) return false;

        Transferencia t = new Transferencia("TRF-" + System.currentTimeMillis(),
                LocalDate.now(), monto, origen, destino, comision);
        t.ejecutar();

        int pts = sp.calcularPuntos(t);
        sp.actualizarPuntos(this, pts);

        enviarNotificacion("Transferencia realizada",
                "Has enviado " + monto + " desde " + origen.getNombreMonedero());

        return true;
    }

    public double totalGastado() {
        return listaMonederos.stream()
                .flatMap(m -> m.getListaTransacciones().stream())
                .filter(t -> t instanceof Retiro || t instanceof Transferencia)
                .mapToDouble(Transaccion::getMonto)
                .sum();
    }

    public double totalDepositado() {
        return listaMonederos.stream()
                .flatMap(m -> m.getListaTransacciones().stream())
                .filter(t -> t instanceof Deposito)
                .mapToDouble(Transaccion::getMonto)
                .sum();
    }

    public String generarReporteGastos() {
        StringBuilder sb = new StringBuilder();
        sb.append("REPORTE DE GASTOS - ").append(nombre).append("\n\n");
        sb.append("Total gastado: ").append(totalGastado()).append("\n");
        sb.append("Total depositado: ").append(totalDepositado()).append("\n\n");
        sb.append("DETALLE POR MONEDERO:\n");
        for (Monedero m : listaMonederos) {
            sb.append("\nMonedero: ").append(m.getNombreMonedero()).append("\n");
            double retiros = m.getListaTransacciones().stream()
                    .filter(t -> t instanceof Retiro)
                    .mapToDouble(Transaccion::getMonto)
                    .sum();
            double transf = m.getListaTransacciones().stream()
                    .filter(t -> t instanceof Transferencia && ((Transferencia) t).getMonederoOrigen() == m)
                    .mapToDouble(Transaccion::getMonto)
                    .sum();
            sb.append("  - Retiros: ").append(retiros).append("\n");
            sb.append("  - Transferencias: ").append(transf).append("\n");
        }
        return sb.toString();
    }
}
