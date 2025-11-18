package Model;

import java.util.ArrayList;
import java.util.List;

public class Monedero {

    private String idMonedero;
    private String nombreMonedero;
    private double saldo;
    private Cliente cliente;

    private MonederoTipo tipo;
    private List<Transaccion> listaTransacciones;

    public Monedero(String idMonedero, String nombreMonedero, MonederoTipo tipo) {
        this.idMonedero = idMonedero;
        this.nombreMonedero = nombreMonedero;
        this.tipo = tipo;
        this.saldo = 0.0;
        this.listaTransacciones = new ArrayList<>();
    }

    public String getIdMonedero() { return idMonedero; }
    public String getNombreMonedero() { return nombreMonedero; }
    public void setNombreMonedero(String n) { this.nombreMonedero = n; }
    public double getSaldo() { return saldo; }
    public MonederoTipo getTipo() { return tipo; }
    public List<Transaccion> getListaTransacciones() { return listaTransacciones; }
    public Cliente getCliente() { return cliente; }
    public void setCliente(Cliente c) { this.cliente = c; }

    public boolean depositar(double monto) {
        if (monto <= 0) return false;
        saldo += monto;
        return true;
    }

    public boolean retirar(double monto) {
        if (monto <= 0) return false;
        if (monto > saldo) return false;
        saldo -= monto;
        return true;
    }

    public void registrarTransaccion(Transaccion t) {
        if (t != null) listaTransacciones.add(t);
    }

    @Override
    public String toString() {
        return nombreMonedero + " | ID: " + idMonedero +
                " | Tipo: " + tipo +
                " | Saldo: " + String.format("%.2f", saldo);
    }
}
