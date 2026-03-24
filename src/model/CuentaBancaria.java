package model;

import java.time.LocalDateTime;
import java.util.UUID;

/**
 * Clase abstracta base para todos los tipos de cuentas bancarias.
 * PRINCIPIO SOLID - SRP: Solo encapsula atributos y comportamientos
 * comunes de una cuenta bancaria.
 * COMPOSICIÓN: CuentaBancaria TIENE un titular (Cliente).
 * Sin titular, la cuenta no puede existir.
 */
public abstract class CuentaBancaria {

    private final String numeroCuenta;
    private double saldo;
    private final Cliente titular;
    private final LocalDateTime fechaCreacion;
    private boolean activa;

    protected CuentaBancaria(Cliente titular, double saldoInicial) {
        validarSaldoInicial(saldoInicial);
        this.numeroCuenta = "COL-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
        this.titular = titular;
        this.saldo = saldoInicial;
        this.fechaCreacion = LocalDateTime.now();
        this.activa = true;
    }

    // Métodos abstractos — cada subclase define su comportamiento
    public abstract String getTipoCuenta();

    public abstract double calcularInteresMensual();

    public void depositar(double monto) {
        validarMontoPositivo(monto, "depósito");
        this.saldo += monto;
    }

    public void retirar(double monto) {
        validarMontoPositivo(monto, "retiro");
        validarSaldoSuficiente(monto);
        this.saldo -= monto;
    }

    // Getters
    public String getNumeroCuenta() {
        return numeroCuenta;
    }

    public double getSaldo() {
        return saldo;
    }

    public Cliente getTitular() {
        return titular;
    }

    public LocalDateTime getFechaCreacion() {
        return fechaCreacion;
    }

    public boolean isActiva() {
        return activa;
    }

    public void desactivar() {
        this.activa = false;
    }

    // Validaciones privadas (SRP)
    private void validarSaldoInicial(double saldo) {
        if (saldo < 0)
            throw new IllegalArgumentException(
                    "El saldo inicial no puede ser negativo. Valor: " + saldo);
    }

    private void validarMontoPositivo(double monto, String op) {
        if (monto <= 0)
            throw new IllegalArgumentException(
                    "El monto para " + op + " debe ser > 0. Valor: " + monto);
    }

    private void validarSaldoSuficiente(double monto) {
        if (this.saldo < monto)
            throw new IllegalStateException(
                    String.format("Saldo insuficiente. Actual: $%.2f | Solicitado: $%.2f", saldo, monto));
    }

    @Override
    public String toString() {
        return String.format("[%s] Cuenta: %s | Titular: %s | Saldo: $%.2f",
                getTipoCuenta(), numeroCuenta, titular.getNombre(), saldo);
    }
}
