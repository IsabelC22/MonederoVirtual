import Model.Cliente;
import Model.Monedero;
import Model.MonederoTipo;
import Model.SistemaMonederoVirtual;
import Model.SistemaPuntos;
import Model.Deposito;
import Model.Transaccion;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

import java.time.LocalDate;

public class SistemaMonederoVirtualTest {

    @Test
    void registrarClienteCedulaDuplicada_NoValidaDuplicados_porDefecto() {
        SistemaMonederoVirtual s = new SistemaMonederoVirtual("TestApp");

        Cliente c1 = new Cliente("Juan","123","pass","juan@mail.com","300");
        Cliente c2 = new Cliente("Maria","123","pass2","maria@mail.com","301");

        s.registrarCliente(c1);
        s.registrarCliente(c2);

        assertEquals(2, s.getListaClientes().size());
        assertNotNull(s.buscarCliente("123"));
    }

    @Test
    void agregarMonedero_nombreDuplicado_existeNombreDevuelveTrue() {
        Cliente c = new Cliente("Juan","123","pass","juan@mail.com","300");

        Monedero m1 = new Monedero("1","Ahorros", MonederoTipo.AHORRO);
        Monedero m2 = new Monedero("2","Ahorros", MonederoTipo.AHORRO);

        c.agregarMonedero(m1);
        assertTrue(c.existeNombreMonedero("Ahorros"));

        c.agregarMonedero(m2);
        assertEquals(2, c.getListaMonederos().size());
    }

    @Test
    void depositar_montoNegativo_rechazado() {
        Monedero m = new Monedero("1","Viajes", MonederoTipo.VIAJES);
        boolean ok = m.depositar(-50);
        assertFalse(ok);
        assertEquals(0.0, m.getSaldo(), 0.0001);
    }

    @Test
    void depositar_montoValido_incrementaSaldo() {
        Monedero m = new Monedero("1","Ahorros", MonederoTipo.AHORRO);
        assertTrue(m.depositar(500));
        assertEquals(500.0, m.getSaldo(), 0.0001);
    }

    @Test
    void retirar_saldoInsuficiente_rechazado() {
        Monedero m = new Monedero("1","Ahorros", MonederoTipo.AHORRO);
        m.depositar(30);
        boolean ok = m.retirar(100);
        assertFalse(ok);
        assertEquals(30.0, m.getSaldo(), 0.0001);
    }

    @Test
    void retirar_saldoSuficiente_actualizaSaldo() {
        Monedero m = new Monedero("1","Ahorros", MonederoTipo.AHORRO);
        m.depositar(100);
        assertTrue(m.retirar(40));
        assertEquals(60.0, m.getSaldo(), 0.0001);
    }

    @Test
    void transferenciaInterna_actualizaAmbosMonederos() {
        SistemaMonederoVirtual sys = new SistemaMonederoVirtual("TestApp");
        SistemaPuntos sp = sys.getSistemaPuntos();

        Cliente c = new Cliente("Juan","123","pass","juan@mail.com","300");
        Monedero a = new Monedero("1","Ahorros", MonederoTipo.AHORRO);
        Monedero b = new Monedero("2","Viajes", MonederoTipo.VIAJES);

        c.agregarMonedero(a);
        c.agregarMonedero(b);

        a.depositar(200);

        boolean ok = c.transferir("Ahorros","Viajes",50, sp, 0, c);

        assertTrue(ok);
        assertEquals(150.0, a.getSaldo(), 0.0001);
        assertEquals(50.0, b.getSaldo(), 0.0001);
    }

    @Test
    void transferenciaATercero_actualizaSaldos() {
        SistemaMonederoVirtual sys = new SistemaMonederoVirtual("TestApp");
        SistemaPuntos sp = sys.getSistemaPuntos();

        Cliente c1 = new Cliente("Juan","123","pass","juan@mail.com","300");
        Cliente c2 = new Cliente("Maria","456","pass2","maria@mail.com","301");

        Monedero m1 = new Monedero("1","Ahorros", MonederoTipo.AHORRO);
        Monedero m2 = new Monedero("2","Gastos", MonederoTipo.GASTOS);

        c1.agregarMonedero(m1);
        c2.agregarMonedero(m2);

        m1.depositar(500);

        boolean ok = c1.transferir("Ahorros","Gastos",200, sp, 0, c2);

        assertTrue(ok);
        assertEquals(300.0, m1.getSaldo(), 0.0001);
        assertEquals(200.0, m2.getSaldo(), 0.0001);
    }

    @Test
    void calculoPuntos_deposito_devuelveValorEsperado() {
        SistemaMonederoVirtual sys = new SistemaMonederoVirtual("TestApp");
        SistemaPuntos sp = sys.getSistemaPuntos();

        Monedero m = new Monedero("1","Ahorros", MonederoTipo.AHORRO);

        Deposito d = new Deposito("D1", LocalDate.now(), 100.0, m);

        int pts = sp.calcularPuntos(d);

        assertEquals(1, pts);
    }

    @Test
    void cambioDeRango_seActualizaSegunPuntosTotales() {
        SistemaMonederoVirtual sys = new SistemaMonederoVirtual("TestApp");
        SistemaPuntos sp = sys.getSistemaPuntos();

        Cliente c = new Cliente("Luis","789","pass","luis@mail.com","300");

        c.incrementarPuntosTotales(1500);

        sp.actualizarPuntos(c, 0);

        assertEquals(Model.RangoCliente.PLATA, c.getRango());
    }
}
