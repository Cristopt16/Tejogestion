package com.tejogestion.modulo4.validacion;

import com.tejogestion.modulo4.modelo.Cliente;
import java.util.regex.Pattern;

/**
 * Validaciones de negocio para creación y actualización de perfiles de clientes.
 */
public class ValidacionCliente {
    private static final Pattern PATRON_DOC = Pattern.compile("^[A-Za-z0-9.-]{4,30}$");
    private static final Pattern PATRON_TEL = Pattern.compile("^[0-9+\\-\\s]{7,20}$");
    private static final Pattern PATRON_EMAIL = Pattern.compile("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$");

    public static void validarClienteNuevo(Cliente c) {
        if (c == null) {
            throw new IllegalArgumentException("Los datos del cliente son obligatorios.");
        }
        if (c.getDocumento() == null || c.getDocumento().trim().isEmpty()) {
            throw new IllegalArgumentException("El número de documento es obligatorio.");
        }
        if (!PATRON_DOC.matcher(c.getDocumento().trim()).matches()) {
            throw new IllegalArgumentException("El documento debe tener entre 4 y 30 caracteres alfanuméricos.");
        }
        if (c.getNombreCompleto() == null || c.getNombreCompleto().trim().length() < 3) {
            throw new IllegalArgumentException("El nombre completo es obligatorio (mínimo 3 caracteres).");
        }
        if (c.getTelefono() == null || c.getTelefono().trim().isEmpty()) {
            throw new IllegalArgumentException("El teléfono de contacto es obligatorio.");
        }
        if (!PATRON_TEL.matcher(c.getTelefono().trim()).matches()) {
            throw new IllegalArgumentException("El teléfono debe tener entre 7 y 20 dígitos válidos.");
        }
        if (c.getCorreo() != null && !c.getCorreo().trim().isEmpty()) {
            if (!PATRON_EMAIL.matcher(c.getCorreo().trim()).matches()) {
                throw new IllegalArgumentException("El formato del correo electrónico no es válido.");
            }
        }
    }

    public static void validarActualizacionCliente(Cliente c) {
        validarClienteNuevo(c);
        if (c.getIdCliente() == null || c.getIdCliente() <= 0) {
            throw new IllegalArgumentException("Debe seleccionar un cliente existente para actualizar.");
        }
        if (c.getEstado() == null || (!"ACTIVO".equalsIgnoreCase(c.getEstado()) && !"INACTIVO".equalsIgnoreCase(c.getEstado()))) {
            throw new IllegalArgumentException("El estado del cliente debe ser ACTIVO o INACTIVO.");
        }
    }
}
