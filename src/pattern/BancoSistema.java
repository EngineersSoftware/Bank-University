package pattern;

import repository.ClienteRepository;
import repository.TransaccionRepository;

/**
 * PROBLEMA QUE RESUELVE:
 * En un banco DEBE existir una sola instancia del sistema central.
 * Si hubiera múltiples instancias, los repositorios estarían
 * desincronizados → datos duplicados, transacciones perdidas.
 *
 * BENEFICIOS:
 * 1. Un único punto de acceso al sistema.
 * 2. Controla el ciclo de vida de los repositorios.
 * 3. Thread-safe con Double-Checked Locking.
 */
public class BancoSistema {

    private static volatile BancoSistema instancia; // volatile = visibilidad entre hilos

    private final ClienteRepository clienteRepository;
    private final TransaccionRepository transaccionRepository;
    private final String nombreBanco;
    private final String version;

    // Constructor PRIVADO — nadie puede instanciar desde fuera
    private BancoSistema() {
        this.nombreBanco = "BancoJava S.A.";
        this.version = "1.0.0";
        this.clienteRepository = new ClienteRepository();
        this.transaccionRepository = new TransaccionRepository();
        System.out.println("Sistema inicializado: " + nombreBanco + " v" + version);
    }

    // Punto de acceso global — solo sincroniza en la PRIMERA creación
    public static BancoSistema getInstance() {
        if (instancia == null) {
            synchronized (BancoSistema.class) { // bloqueo solo la primera vez
                if (instancia == null) {
                    instancia = new BancoSistema();
                }
            }
        }
        return instancia;
    }

    public ClienteRepository getClienteRepository() {
        return clienteRepository;
    }

    public TransaccionRepository getTransaccionRepository() {
        return transaccionRepository;
    }

    public String getNombreBanco() {
        return nombreBanco;
    }

    public String getVersion() {
        return version;
    }

    public void mostrarEstado() {
        System.out.printf("Banco %s v%s | Clientes: %d | Transacciones: %d%n",
                nombreBanco, version,
                clienteRepository.contarClientes(),
                transaccionRepository.contarTransacciones());
    }

}
