package model;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * ASOCIACIÓN: Transaccion conoce a CuentaBancaria (por número),
 * pero no la posee. Puede existir aunque la cuenta haya sido cerrada.
 */
public class Transaccion {

    public enum TipoTransaccion {
        DEPOSITO, RETIRO, TRANSFERENCIA_ORIGEN, TRANSFERENCIA_DESTINO
    }

    private static final DateTimeFormatter FMT = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss");

    private final String idTransaccion;
    private final TipoTransaccion tipo;
    private final double monto;
    private final double saldoAntes;
    private final double saldoDespues;
    private final LocalDateTime fecha;
    private final String numeroCuentaOrigen;
    private final String descripcion;

    public Transaccion(String id, TipoTransaccion tipo, double monto,
            double saldoAntes, double saldoDespues,
            String numeroCuentaOrigen, String descripcion) {
        this.idTransaccion = id;
        this.tipo = tipo;
        this.monto = monto;
        this.saldoAntes = saldoAntes;
        this.saldoDespues = saldoDespues;
        this.fecha = LocalDateTime.now();
        this.numeroCuentaOrigen = numeroCuentaOrigen;
        this.descripcion = descripcion;
    }

    // Getters
    public String getIdTransaccion() {
        return idTransaccion;
    }

    public TipoTransaccion getTipo() {
        return tipo;
    }

    public double getMonto() {
        return monto;
    }

    public double getSaldoAntes() {
        return saldoAntes;
    }

    public double getSaldoDespues() {
        return saldoDespues;
    }

    public LocalDateTime getFecha() {
        return fecha;
    }

    public String getNumeroCuentaOrigen() {
        return numeroCuentaOrigen;
    }

    public String getDescripcion() {
        return descripcion;
    }

    @Override
    public String toString() {
        return String.format("  [%s] %s | $%.2f | Saldo: $%.2f → $%.2f | %s",
                fecha.format(FMT), tipo, monto, saldoAntes, saldoDespues, descripcion);
    }

}
