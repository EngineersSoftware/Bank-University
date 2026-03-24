package model;

public class CuentaCorriente extends CuentaBancaria {

    private static final double TASA_INTERES_MENSUAL = 0.002; // 0.2%
    private final double limiteSobregiro;

    public CuentaCorriente(Cliente titular, double saldoInicial, double limiteSobregiro) {
        super(titular, saldoInicial);
        if (limiteSobregiro < 0)
            throw new IllegalArgumentException("El límite de sobregiro no puede ser negativo.");
        this.limiteSobregiro = limiteSobregiro;
    }

    @Override
    public String getTipoCuenta() {
        return "Corriente";
    }

    @Override
    public double calcularInteresMensual() {
        return getSaldo() * TASA_INTERES_MENSUAL;
    }

    @Override
    public void retirar(double monto) {
        double disponible = getSaldo() + limiteSobregiro;
        if (monto > disponible)
            throw new IllegalStateException(String.format(
                    "Fondos insuficientes. Disponible con sobregiro: $%.2f", disponible));
        super.retirar(monto);
    }

    public double getLimiteSobregiro() {
        return limiteSobregiro;
    }

}
