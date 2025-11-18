package Model;

import java.util.*;
import java.util.stream.Collectors;

public class AnalizadorGasto {

    public static class ResumenMensual {
        public final int anio;
        public final int mes;
        public final double totalGasto;
        public final double totalIngreso;
        public ResumenMensual(int anio, int mes, double totalGasto, double totalIngreso) {
            this.anio = anio; this.mes = mes; this.totalGasto = totalGasto; this.totalIngreso = totalIngreso;
        }
    }

    public List<ResumenMensual> generarResumenMensual(Cliente cliente) {
        if (cliente == null) return Collections.emptyList();
        List<Transaccion> todas = cliente.getListaMonederos().stream()
                .flatMap(m -> m.getListaTransacciones().stream())
                .collect(Collectors.toList());

        Map<String, Double> sumIngreso = new HashMap<>();
        Map<String, Double> sumGasto = new HashMap<>();

        for (Transaccion t : todas) {
            int anio = t.getFecha().getYear();
            int mes = t.getFecha().getMonthValue();
            String key = anio + "-" + (mes < 10 ? "0" + mes : mes);
            double monto = t.getMonto();
            if (t instanceof Deposito) sumIngreso.put(key, sumIngreso.getOrDefault(key, 0.0) + monto);
            else sumGasto.put(key, sumGasto.getOrDefault(key, 0.0) + monto);
        }

        Set<String> keys = new HashSet<>();
        keys.addAll(sumIngreso.keySet());
        keys.addAll(sumGasto.keySet());

        return keys.stream().map(k -> {
                    String[] p = k.split("-");
                    int a = Integer.parseInt(p[0]);
                    int m = Integer.parseInt(p[1]);
                    double ingreso = sumIngreso.getOrDefault(k, 0.0);
                    double gasto = sumGasto.getOrDefault(k, 0.0);
                    return new ResumenMensual(a, m, gasto, ingreso);
                }).sorted(Comparator.comparing((ResumenMensual r) -> r.anio).thenComparing(r -> r.mes))
                .collect(Collectors.toList());
    }

    public Map<String, Object> detectarPatrones(Cliente cliente) {
        Map<String, Object> out = new HashMap<>();
        List<ResumenMensual> resumen = generarResumenMensual(cliente);
        double mediaGasto = resumen.stream().mapToDouble(r -> r.totalGasto).average().orElse(0.0);
        double maxGasto = resumen.stream().mapToDouble(r -> r.totalGasto).max().orElse(0.0);
        out.put("gastoPromedioMensual", mediaGasto);
        out.put("maximoGastoMensual", maxGasto);
        out.put("resumenMensual", resumen);
        boolean alerta = mediaGasto > 0 && maxGasto > 2 * mediaGasto;
        out.put("alertaGastoAnomalo", alerta);
        return out;
    }
}
