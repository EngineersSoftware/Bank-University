package repository;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

import model.Transaccion;

/**
 * Repositorio simulado para el historial de transacciones.
 *
 * Toda operación financiera queda registrada aquí para auditoría.
 */
public class TransaccionRepository {

    private final List<Transaccion> transacciones = new ArrayList<>();

    public void registrar(Transaccion transaccion) {
        if (transaccion != null) {
            transacciones.add(transaccion);
        }
    }

    /**
     * Filtra transacciones por número de cuenta usando Streams.
     */
    public List<Transaccion> buscarPorCuenta(String numeroCuenta) {
        return transacciones.stream()
                .filter(t -> t.getNumeroCuentaOrigen().equals(numeroCuenta))
                .collect(Collectors.toList());
    }

    public List<Transaccion> obtenerTodas() {
        return new ArrayList<>(transacciones);
    }

    public int contarTransacciones() {
        return transacciones.size();
    }

}
