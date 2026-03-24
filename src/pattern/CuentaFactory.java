package pattern;

import exception.BancoException;
import model.Cliente;
import model.CuentaAhorros;
import model.CuentaBancaria;
import model.CuentaCorriente;

/**
 * PROBLEMA QUE RESUELVE:
 * Sin Factory, el servicio tendría:
 * if (tipo == "AHORROS") cuenta = new CuentaAhorros(...)
 * if (tipo == "CORRIENTE") cuenta = new CuentaCorriente(...)
 * Cada nuevo tipo requiere modificar TODOS los servicios → viola OCP
 *
 * BENEFICIOS:
 * 1. Centraliza la creación de cuentas en un lugar.
 * 2. Los servicios solo conocen CuentaBancaria (abstracción).
 * 3. Agregar CuentaVIP = solo modifica la Factory.
 */
public class CuentaFactory {

    public enum TipoCuenta {
        AHORROS, CORRIENTE
    }

    public static CuentaBancaria crearCuenta(TipoCuenta tipo,
                                            Cliente titular,
                                            double saldoInicial,
                                            double limiteSobregiro) {
        return switch (tipo) {
            case AHORROS -> new CuentaAhorros(titular, saldoInicial);
            case CORRIENTE -> new CuentaCorriente(titular, saldoInicial, limiteSobregiro);
            default -> throw new BancoException("FACT-001", "Tipo de cuenta no reconocido: " + tipo);
        };
    }

    // Sobrecarga conveniente para Ahorros (sin sobregiro)
    public static CuentaBancaria crearCuenta(TipoCuenta tipo,
            Cliente titular,
            double saldoInicial) {
        return crearCuenta(tipo, titular, saldoInicial, 0);
    }

}
