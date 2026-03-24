package service;

import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;

import exception.BancoException;
import model.Cliente;
import model.CuentaBancaria;
import model.Transaccion;
import model.Transaccion.TipoTransaccion;
import pattern.BancoSistema;
import pattern.CuentaFactory;
import pattern.CuentaFactory.TipoCuenta;
import repository.TransaccionRepository;

/**
 * Servicio principal de operaciones bancarias.
 *
 * Aquí se concentra la mayor parte de la lógica de negocio:
 * apertura de cuentas, depósitos, retiros, transferencias.
 *
 * También contiene los ejemplos más ricos de Streams.
 */
public class CuentaService {

    private final TransaccionRepository transaccionRepository;

    public CuentaService() {
        this.transaccionRepository = BancoSistema.getInstance().getTransaccionRepository();
    }

    /**
     * Abre una nueva cuenta para un cliente usando la Factory.
     * El try-catch garantiza que errores de negocio sean claros.
     */
    public CuentaBancaria abrirCuenta(Cliente titular,
            TipoCuenta tipoCuenta,
            double saldoInicial,
            double limiteSobregiro) {
        try {
            CuentaBancaria cuenta = CuentaFactory.crearCuenta(
                    tipoCuenta, titular, saldoInicial, limiteSobregiro);
            titular.agregarCuenta(cuenta);
            System.out.printf("Cuenta %s abierta: %s | Saldo inicial: $%.2f%n",
                    cuenta.getTipoCuenta(), cuenta.getNumeroCuenta(), saldoInicial);
            return cuenta;

        } catch (IllegalArgumentException e) {
            throw new BancoException("CTA-001",
                    "Error al abrir cuenta: " + e.getMessage(), e);
        }
    }

    /**
     * Realiza un depósito con registro de transacción.
     *
     * USO DE try-catch-finally:
     * - try: ejecuta la operación
     * - catch: captura errores de validación y de negocio
     * - finally: siempre muestra el estado final (auditoría)
     */
    public void depositar(CuentaBancaria cuenta, double monto) {
        double saldoAntes = cuenta.getSaldo();
        try {
            validarCuentaActiva(cuenta);
            cuenta.depositar(monto);
            registrarTransaccion(cuenta, TipoTransaccion.DEPOSITO, monto,
                    saldoAntes, "Depósito exitoso");
            System.out.printf("Depósito de $%.2f en %s%n", monto, cuenta.getNumeroCuenta());

        } catch (IllegalArgumentException e) {
            throw new BancoException("DEP-001",
                    "Monto inválido para depósito: " + e.getMessage(), e);
        } catch (IllegalStateException e) {
            throw new BancoException("DEP-002",
                    "Error en depósito: " + e.getMessage(), e);
        } finally {
            // Se ejecuta SIEMPRE: útil para logging/auditoría
            System.out.printf("  [Auditoría] Depósito procesado en cuenta: %s%n",
                    cuenta.getNumeroCuenta());
        }
    }

    /**
     * Realiza un retiro con validaciones completas.
     */
    public void retirar(CuentaBancaria cuenta, double monto) {
        double saldoAntes = cuenta.getSaldo();
        try {
            validarCuentaActiva(cuenta);
            cuenta.retirar(monto);
            registrarTransaccion(cuenta, TipoTransaccion.RETIRO, monto,
                    saldoAntes, "Retiro exitoso");
            System.out.printf("Retiro de $%.2f de %s%n", monto, cuenta.getNumeroCuenta());

        } catch (IllegalArgumentException e) {
            throw new BancoException("RET-001",
                    "Monto inválido para retiro: " + e.getMessage(), e);
        } catch (IllegalStateException e) {
            throw new BancoException("RET-002",
                    "Retiro no permitido: " + e.getMessage(), e);
        } finally {
            System.out.printf("  [Auditoría] Retiro procesado en cuenta: %s%n",
                    cuenta.getNumeroCuenta());
        }
    }

    /**
     * Transfiere fondos entre dos cuentas de forma atómica.
     * Si falla el retiro, no se ejecuta el depósito.
     */
    public void transferir(CuentaBancaria origen, CuentaBancaria destino, double monto) {
        System.out.printf("%nTransferencia: %s → %s | Monto: $%.2f%n",
                origen.getNumeroCuenta(), destino.getNumeroCuenta(), monto);

        double saldoAntesOrigen = origen.getSaldo();
        double saldoAntesDestino = destino.getSaldo();

        try {
            validarCuentaActiva(origen);
            validarCuentaActiva(destino);

            origen.retirar(monto);
            destino.depositar(monto);

            registrarTransaccion(origen, TipoTransaccion.TRANSFERENCIA_ORIGEN, monto,
                    saldoAntesOrigen, "Transferencia enviada a " + destino.getNumeroCuenta());
            registrarTransaccion(destino, TipoTransaccion.TRANSFERENCIA_DESTINO, monto,
                    saldoAntesDestino, "Transferencia recibida de " + origen.getNumeroCuenta());

            System.out.println("Transferencia completada exitosamente.");

        } catch (IllegalStateException e) {
            throw new BancoException("TRF-001",
                    "Transferencia fallida: " + e.getMessage(), e);
        } finally {
            System.out.println("  [Auditoría] Transferencia procesada.");
        }
    }

    public List<String> obtenerNumerosDesCuentasActivas(Cliente cliente) {
        return cliente.getCuentas().stream()
                .filter(CuentaBancaria::isActiva) // filter()
                .map(CuentaBancaria::getNumeroCuenta) // map()
                .collect(Collectors.toList()); // collect()
    }

    public Map<String, List<CuentaBancaria>> agruparCuentasPorTipo(Cliente cliente) {
        return cliente.getCuentas().stream()
                .filter(CuentaBancaria::isActiva)
                .collect(Collectors.groupingBy(CuentaBancaria::getTipoCuenta)); // collect() avanzado
    }

    public double calcularSaldoTotalCliente(Cliente cliente) {
        return cliente.getCuentas().stream()
                .filter(CuentaBancaria::isActiva)
                .mapToDouble(CuentaBancaria::getSaldo) // map especializado para doubles
                .sum(); // reduce() implícito
    }

    public void mostrarDepositosSignificativos(String numeroCuenta, double umbral) {
        System.out.printf("%nDepósitos mayores a $%.2f en cuenta %s:%n", umbral, numeroCuenta);

        transaccionRepository.buscarPorCuenta(numeroCuenta).stream()
                .filter(t -> t.getTipo() == TipoTransaccion.DEPOSITO) // filter() por tipo
                .filter(t -> t.getMonto() > umbral) // filter() por monto
                .map(t -> String.format("  → $%.2f el %s", // map() a String formateado
                        t.getMonto(), t.getFecha()))
                .forEach(System.out::println); // forEach() impresión
    }

    /**
     * Muestra el historial completo de transacciones de una cuenta.
     */
    public void mostrarHistorial(String numeroCuenta) {
        System.out.printf("%nHistorial de cuenta %s:%n", numeroCuenta);

        List<Transaccion> historial = transaccionRepository.buscarPorCuenta(numeroCuenta);

        if (historial.isEmpty()) {
            System.out.println("  (Sin transacciones registradas)");
            return;
        }

        historial.forEach(System.out::println); // forEach() directo
    }

    private void validarCuentaActiva(CuentaBancaria cuenta) {
        if (!cuenta.isActiva()) {
            throw new BancoException("CTA-002",
                    "La cuenta " + cuenta.getNumeroCuenta() + " está inactiva y no puede operar.");
        }
    }

    private void registrarTransaccion(CuentaBancaria cuenta,
            TipoTransaccion tipo,
            double monto,
            double saldoAntes,
            String descripcion) {
        Transaccion transaccion = new Transaccion(
                UUID.randomUUID().toString().substring(0, 8).toUpperCase(),
                tipo, monto, saldoAntes, cuenta.getSaldo(),
                cuenta.getNumeroCuenta(), descripcion);
        transaccionRepository.registrar(transaccion);
    }

}