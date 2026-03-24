package repository;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import exception.BancoException;
import model.Cliente;

/**
 * Repositorio simulado en memoria para clientes.
 *
 * En un proyecto real, aquí se haría la conexión con la base de datos.
 * Esta capa abstrae el almacenamiento del resto del sistema.
 *
 * PRINCIPIO SOLID - SRP: Solo se encarga de persistir y recuperar clientes.
 */
public class ClienteRepository {

    // En producción esto sería un ORM o un DAO con JDBC/JPA
    private final List<Cliente> clientes = new ArrayList<>();

    public void guardar(Cliente cliente) {
        if (cliente == null) {
            throw new BancoException("REP-001", "No se puede guardar un cliente nulo.");
        }
        if (existePorIdentificacion(cliente.getIdentificacion())) {
            throw new BancoException("REP-002",
                    "Ya existe un cliente con identificación: " + cliente.getIdentificacion());
        }
        clientes.add(cliente);
    }

    public Optional<Cliente> buscarPorIdentificacion(String identificacion) {
        return clientes.stream()
                .filter(c -> c.getIdentificacion().equals(identificacion))
                .findFirst();
    }

    public List<Cliente> obtenerTodos() {
        return new ArrayList<>(clientes); // copia defensiva
    }

    public boolean existePorIdentificacion(String identificacion) {
        return clientes.stream()
                .anyMatch(c -> c.getIdentificacion().equals(identificacion));
    }

    public int contarClientes() {
        return clientes.size();
    }

}
