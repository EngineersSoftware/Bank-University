package service;

import java.util.List;
import java.util.Optional;

import exception.BancoException;
import model.Cliente;
import pattern.BancoSistema;
import repository.ClienteRepository;

/**
 * Servicio de negocio para la gestión de clientes.
 *
 * PRINCIPIO SOLID - SRP: Solo orquesta operaciones sobre clientes.
 * No conoce detalles de persistencia ni de cuentas.
 */
public class ClienteService {

    private final ClienteRepository clienteRepository;

    public ClienteService() {
        // Obtiene el repositorio desde el Singleton del sistema
        this.clienteRepository = BancoSistema.getInstance().getClienteRepository();
    }

    /**
     * Registra un nuevo cliente validando que no exista previamente.
     */
    public Cliente registrarCliente(String identificacion,
            String nombre,
            String email,
            String telefono) {
        try {
            // La validación de formato la hace el constructor de Cliente
            Cliente nuevoCliente = new Cliente(identificacion, nombre, email, telefono);
            clienteRepository.guardar(nuevoCliente);
            System.out.printf("Cliente registrado: %s (%s)%n", nombre, identificacion);
            return nuevoCliente;

        } catch (IllegalArgumentException e) {
            throw new BancoException("CLI-001",
                    "Datos inválidos al registrar cliente: " + e.getMessage(), e);
        }
    }

    public Cliente buscarClienteOFallar(String identificacion) {
        return clienteRepository.buscarPorIdentificacion(identificacion)
                .orElseThrow(() -> new BancoException("CLI-002",
                        "No existe cliente con identificación: " + identificacion));
    }

    public Optional<Cliente> buscarCliente(String identificacion) {
        return clienteRepository.buscarPorIdentificacion(identificacion);
    }

    public List<Cliente> obtenerTodosLosClientes() {
        return clienteRepository.obtenerTodos();
    }

    public void mostrarClientesConMultiplesCuentas() {
        System.out.println("\nClientes con más de una cuenta activa:");

        clienteRepository.obtenerTodos().stream()
                .filter(cliente -> cliente.getCuentas().size() > 1) // filtro
                .forEach(cliente -> System.out.printf( // acción
                        "  → %s | Cuentas: %d%n",
                        cliente.getNombre(),
                        cliente.getCuentas().size()));
    }

}
