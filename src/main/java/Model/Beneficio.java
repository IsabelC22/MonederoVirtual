package Model;

import java.time.LocalDate;

public class Beneficio {

    public enum Tipo {
        DESCUENTO_TRANSFERENCIA,
        MES_SIN_CARGO_RETIROS,
        BONO_SALDO
    }

    private String nombre;
    private int puntosRequeridos;
    private String descripcion;
    private Tipo tipo;
    private double valor;

    public Beneficio(String nombre, int puntosRequeridos, String descripcion, Tipo tipo, double valor) {
        this.nombre = nombre;
        this.puntosRequeridos = puntosRequeridos;
        this.descripcion = descripcion;
        this.tipo = tipo;
        this.valor = valor;
    }

    public String getNombre() { return nombre; }
    public int getPuntosRequeridos() { return puntosRequeridos; }
    public String getDescripcion() { return descripcion; }
    public Tipo getTipo() { return tipo; }
    public double getValor() { return valor; }

    public boolean aplicarBeneficioACliente(Cliente cliente) {
        if (cliente == null) return false;
        if (tipo == Tipo.BONO_SALDO) {
            if (!cliente.getListaMonederos().isEmpty()) {
                Monedero m = cliente.getListaMonederos().get(0);
                m.depositar(valor);
                m.registrarTransaccion(new Deposito("BON-" + System.currentTimeMillis(), LocalDate.now(), valor, m));
            }
            return true;
        }
        return false;
    }
}
