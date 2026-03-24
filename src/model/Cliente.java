package model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Representa a un cliente del banco.
 * AGREGACIÓN: Cliente TIENE cuentas, pero las cuentas
 * pueden existir independientemente (para auditoría histórica).
 */
public class Cliente {

    private final String identificacion;
    private String nombre;
    private String email;
    private String telefono;
    private final List<CuentaBancaria> cuentas;

    public Cliente(String identificacion, String nombre, String email, String telefono) {
        validarIdentificacion(identificacion);
        validarNombre(nombre);
        validarEmail(email);
        this.identificacion = identificacion;
        this.nombre = nombre;
        this.email = email;
        this.telefono = telefono;
        this.cuentas = new ArrayList<>();
    }

    public void agregarCuenta(CuentaBancaria cuenta) {
        if (cuenta == null)
            throw new IllegalArgumentException("La cuenta no puede ser nula.");
        cuentas.add(cuenta);
    }

    // Encapsulamiento defensivo: lista inmutable para el exterior
    public List<CuentaBancaria> getCuentas() {
        return Collections.unmodifiableList(cuentas);
    }

    public String getIdentificacion() {
        return identificacion;
    }

    public String getNombre() {
        return nombre;
    }

    public String getEmail() {
        return email;
    }

    public String getTelefono() {
        return telefono;
    }

    public void setNombre(String n) {
        validarNombre(n);
        this.nombre = n;
    }

    public void setEmail(String e) {
        validarEmail(e);
        this.email = e;
    }

    public void setTelefono(String t) {
        this.telefono = t;
    }

    private void validarIdentificacion(String id) {
        if (id == null || !id.matches("\\d{6,12}"))
            throw new IllegalArgumentException("ID inválida: debe tener 6-12 dígitos.");
    }

    private void validarNombre(String nombre) {
        if (nombre == null || nombre.trim().length() < 3)
            throw new IllegalArgumentException("Nombre debe tener al menos 3 caracteres.");
    }

    private void validarEmail(String email) {
        if (email == null || !email.matches("^[\\w.-]+@[\\w.-]+\\.[a-zA-Z]{2,}$"))
            throw new IllegalArgumentException("Email inválido: " + email);
    }

}
