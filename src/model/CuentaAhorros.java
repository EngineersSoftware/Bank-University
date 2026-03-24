package model;

/**
 * HERENCIA: Extiende CuentaBancaria especializando el comportamiento.
 * PRINCIPIO OCP: La clase base está abierta para extensión
 * (nuevos tipos de cuenta) pero cerrada para modificación.
 */
public class CuentaAhorros extends CuentaBancaria {

    private static final double TASA_INTERES_MENSUAL = 0.005; // 0.5%
    private static final int LIMITE_RETIROS = 5;

    private int retirosMesActual;

    public CuentaAhorros(Cliente titular, double saldoInicial) {
        super(titular, saldoInicial);
        this.retirosMesActual = 0;
    }

    @Override
    public String getTipoCuenta() {
        return "Ahorros";
    }

    @Override
    public double calcularInteresMensual() {
        return getSaldo() * TASA_INTERES_MENSUAL;
    }

    @Override
    public void retirar(double monto) {
        if (retirosMesActual >= LIMITE_RETIROS)
            throw new IllegalStateException(
                    "Límite de " + LIMITE_RETIROS + " retiros mensuales alcanzado.");
        super.retirar(monto);
        retirosMesActual++;
    }

    public void reiniciarContadorRetiros() {
        this.retirosMesActual = 0;
    }

    public int getRetirosMesActual() {
        return retirosMesActual;
    }

}