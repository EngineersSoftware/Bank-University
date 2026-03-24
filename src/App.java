import exception.BancoException;
import model.Cliente;
import model.CuentaBancaria;
import pattern.CuentaFactory.TipoCuenta;
import service.ClienteService;
import service.CuentaService;
import service.ReporteService;

/**
 * ═══════════════════════════════════════════════════════════════
 * PUNTO DE ENTRADA DEL SISTEMA BANCARIO
 * BancoJava S.A. — Sistema Académico Profesional
 * ═══════════════════════════════════════════════════════════════
 *
 * Buena práctica: el main solo orquesta el flujo de alto nivel.
 * TODA la lógica vive en los servicios, nunca aquí.
 */
public class App {
    public static void main(String[] args) throws Exception {

        System.out.println("╔══════════════════════════════════════════════╗");
        System.out.println("║       BANCOJAVA S.A. — Sistema Bancario      ║");
        System.out.println("║       Proyecto Académico — Java OOP           ║");
        System.out.println("╚══════════════════════════════════════════════╝\n");

        // Los servicios obtienen el Singleton internamente
        ClienteService clienteService = new ClienteService();
        CuentaService cuentaService = new CuentaService();
        ReporteService reporteService = new ReporteService();

        ejecutarDemo(clienteService, cuentaService, reporteService);

    }

    private static void ejecutarDemo(ClienteService clienteService,
            CuentaService cuentaService,
            ReporteService reporteService) {

        // ── FASE 1: Registro de clientes ──────────────────────────
        System.out.println("── FASE 1: Registro de Clientes ──────────────────");

        Cliente ana = clienteService.registrarCliente("1020304050", "Ana Gómez",
                "ana.gomez@email.com", "3001112233");
        Cliente carlos = clienteService.registrarCliente("9876543210", "Carlos Ruiz",
                "carlos.ruiz@email.com", "3109998877");
        Cliente lucia = clienteService.registrarCliente("1122334455", "Lucía Martínez",
                "lucia.m@email.com", "3201234567");

        // ── FASE 2: Apertura de cuentas (usa Factory Method) ──────
        System.out.println("\n── FASE 2: Apertura de Cuentas (Factory Method) ──");

        CuentaBancaria ahorrosAna = cuentaService.abrirCuenta(ana, TipoCuenta.AHORROS, 500_000, 0);
        CuentaBancaria corrienteAna = cuentaService.abrirCuenta(ana, TipoCuenta.CORRIENTE, 200_000, 1_000_000);
        CuentaBancaria ahorrosCarlos = cuentaService.abrirCuenta(carlos, TipoCuenta.AHORROS, 1_500_000, 0);
        CuentaBancaria corrienteLucia = cuentaService.abrirCuenta(lucia, TipoCuenta.CORRIENTE, 750_000, 500_000);

        // ── FASE 3: Operaciones bancarias ─────────────────────────
        System.out.println("\n── FASE 3: Operaciones Bancarias ─────────────────");

        System.out.println("\n[Ana - Depósitos]");
        cuentaService.depositar(ahorrosAna, 300_000);
        cuentaService.depositar(ahorrosAna, 150_000);
        cuentaService.depositar(corrienteAna, 500_000);

        System.out.println("\n[Carlos - Depósito y retiro]");
        cuentaService.depositar(ahorrosCarlos, 200_000);
        cuentaService.retirar(ahorrosCarlos, 100_000);

        System.out.println("\n[Lucía - Depósito]");
        cuentaService.depositar(corrienteLucia, 250_000);

        // ── FASE 4: Transferencia entre cuentas ───────────────────
        System.out.println("\n── FASE 4: Transferencias ─────────────────────────");
        cuentaService.transferir(ahorrosAna, ahorrosCarlos, 200_000);
        cuentaService.transferir(corrienteAna, corrienteLucia, 100_000);

        // ── FASE 5: Manejo de errores esperados ───────────────────
        System.out.println("\n── FASE 5: Demostración de Manejo de Errores ──────");
        demostrarManejoDeErrores(clienteService, cuentaService);

        // ── FASE 6: Streams y reportes ────────────────────────────
        System.out.println("\n── FASE 6: Streams y Reportes ─────────────────────");

        System.out.println("\n📋 Cuentas activas de Ana:");
        cuentaService.obtenerNumerosDesCuentasActivas(ana)
                .forEach(num -> System.out.println("  → " + num));

        System.out.printf("%n💰 Saldo total consolidado de Ana: $%.2f%n",
                cuentaService.calcularSaldoTotalCliente(ana));

        cuentaService.mostrarDepositosSignificativos(ahorrosAna.getNumeroCuenta(), 200_000);

        clienteService.mostrarClientesConMultiplesCuentas();

        cuentaService.mostrarHistorial(ahorrosAna.getNumeroCuenta());

        // ── FASE 7: Reporte general del sistema ───────────────────
        reporteService.generarReporteCompleto();
    }

    /**
     * Demuestra que el sistema falla de forma controlada y con mensajes claros.
     * En producción estos errores llegarían a un sistema de logging (ej: Log4j).
     */
    private static void demostrarManejoDeErrores(ClienteService clienteService,
            CuentaService cuentaService) {

        // Error 1: Registrar cliente con datos inválidos
        System.out.println("\n[Test] Registrar cliente con email inválido:");
        try {
            clienteService.registrarCliente("5555555555", "Test Error", "emailSinArroba", "300");
        } catch (BancoException e) {
            System.out.println("Error capturado correctamente: " + e);
        }

        // Error 2: Cliente duplicado
        System.out.println("\n[Test] Registrar cliente con ID ya existente:");
        try {
            clienteService.registrarCliente("1020304050", "Ana Duplicada", "ana2@email.com", "300");
        } catch (BancoException e) {
            System.out.println("Error capturado correctamente: " + e);
        }

        // Error 3: Buscar cliente inexistente
        System.out.println("\n[Test] Buscar cliente que no existe:");
        try {
            clienteService.buscarClienteOFallar("0000000000");
        } catch (BancoException e) {
            System.out.println("Error capturado correctamente: " + e);
        }

        // Error 4: Retiro con saldo insuficiente
        System.out.println("\n[Test] Retiro con saldo insuficiente:");
        Cliente temporal = clienteService.registrarCliente("7777777777",
                "Pedro Prueba", "pedro@email.com", "3101234567");
        CuentaBancaria cuentaTemporal = cuentaService.abrirCuenta(temporal,
                TipoCuenta.AHORROS, 50_000, 0);
        try {
            cuentaService.retirar(cuentaTemporal, 999_999);
        } catch (BancoException e) {
            System.out.println("Error capturado correctamente: " + e);
        }

        // Error 5: Monto negativo
        System.out.println("\n[Test] Depósito con monto negativo:");
        try {
            cuentaService.depositar(cuentaTemporal, -500);
        } catch (BancoException e) {
            System.out.println("Error capturado correctamente: " + e);
        }
    }

}
