package service;

import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

import model.CuentaBancaria;
import model.Transaccion;
import pattern.BancoSistema;

/**
 * Servicio de reportes y análisis del banco.
 *
 * Contiene los usos más avanzados de Java Streams para
 * demostrar el poder de la programación funcional.
 *
 * PRINCIPIO SOLID - SRP: Solo genera reportes, no modifica datos.
 */
public class ReporteService {

    private final BancoSistema sistema;

    public ReporteService() {
        this.sistema = BancoSistema.getInstance();
    }

    public List<CuentaBancaria> obtenerTodasLasCuentasOrdenadas() {
        return sistema.getClienteRepository().obtenerTodos().stream()
                .flatMap(cliente -> cliente.getCuentas().stream()) // flatMap()
                .filter(CuentaBancaria::isActiva)
                .sorted(Comparator.comparingDouble(CuentaBancaria::getSaldo).reversed()) // sorted()
                .collect(Collectors.toList()); // collect()
    }

    public void imprimirEstadisticasDeSaldos() {
        var estadisticas = sistema.getClienteRepository().obtenerTodos().stream()
                .flatMap(c -> c.getCuentas().stream())
                .filter(CuentaBancaria::isActiva)
                .mapToDouble(CuentaBancaria::getSaldo)
                .summaryStatistics(); // collect() especializado

        System.out.println("\nEstadísticas de saldos del banco:");
        System.out.printf("  Total cuentas activas: %d%n", estadisticas.getCount());
        System.out.printf("  Saldo total:           $%.2f%n", estadisticas.getSum());
        System.out.printf("  Saldo promedio:        $%.2f%n", estadisticas.getAverage());
        System.out.printf("  Saldo mínimo:          $%.2f%n", estadisticas.getMin());
        System.out.printf("  Saldo máximo:          $%.2f%n", estadisticas.getMax());
    }

    public void mostrarCuentaConMayorSaldo() {
        Optional<CuentaBancaria> cuentaTop = sistema.getClienteRepository().obtenerTodos().stream()
                .flatMap(c -> c.getCuentas().stream())
                .filter(CuentaBancaria::isActiva)
                .max(Comparator.comparingDouble(CuentaBancaria::getSaldo)); // reduce a máximo

        // Uso correcto de Optional — sin null checks
        cuentaTop.ifPresentOrElse(
                cuenta -> System.out.printf(
                        "%nCuenta con mayor saldo: %s | $%.2f | Titular: %s%n",
                        cuenta.getNumeroCuenta(), cuenta.getSaldo(), cuenta.getTitular().getNombre()),
                () -> System.out.println("No hay cuentas activas en el sistema."));
    }

    public void imprimirResumenClientes() {
        System.out.println("\n👥 Resumen de clientes:");

        sistema.getClienteRepository().obtenerTodos().stream()
                .map(cliente -> {
                    double saldoTotal = cliente.getCuentas().stream()
                            .filter(CuentaBancaria::isActiva)
                            .mapToDouble(CuentaBancaria::getSaldo)
                            .sum();
                    return String.format("  %-25s | Cuentas: %d | Saldo total: $%.2f",
                            cliente.getNombre(),
                            cliente.getCuentas().size(),
                            saldoTotal);
                })
                .forEach(System.out::println); // forEach() como acción terminal
    }

    public void imprimirVolumenOperaciones() {
        List<Transaccion> todas = sistema.getTransaccionRepository().obtenerTodas();

        double volumenTotal = todas.stream()
                .filter(t -> t.getTipo() == Transaccion.TipoTransaccion.DEPOSITO
                        || t.getTipo() == Transaccion.TipoTransaccion.RETIRO)
                .mapToDouble(Transaccion::getMonto)
                .sum();

        long totalOperaciones = todas.stream()
                .filter(t -> t.getTipo() == Transaccion.TipoTransaccion.DEPOSITO
                        || t.getTipo() == Transaccion.TipoTransaccion.RETIRO)
                .count(); // collect() especializado para conteo

        System.out.printf("%nVolumen total operado: $%.2f en %d operaciones%n",
                volumenTotal, totalOperaciones);
    }

    /**
     * Reporte completo del sistema.
     */
    public void generarReporteCompleto() {
        System.out.println("\n" + "═".repeat(60));
        System.out.println("         REPORTE GENERAL - " + sistema.getNombreBanco());
        System.out.println("═".repeat(60));
        sistema.mostrarEstado();
        imprimirResumenClientes();
        imprimirEstadisticasDeSaldos();
        mostrarCuentaConMayorSaldo();
        imprimirVolumenOperaciones();
        System.out.println("═".repeat(60));
    }

}
