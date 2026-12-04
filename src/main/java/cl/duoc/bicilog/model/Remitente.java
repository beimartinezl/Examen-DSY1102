package cl.duoc.bicilog.model;

import java.util.Objects;

public final class Remitente {

    private String nombre;
    private String apellido;
    private String correo;
    private String telefono;
    private String direccion;
    private String codigoRemitente;

    public Remitente(String nombre, String apellido, String telefono, String correo, String direccion, String codigoRemitente) {
        setNombre(nombre);
        setApellido(apellido);
        setTelefono(telefono);
        setCorreo(correo);
        setDireccion(direccion);
        setCodigoRemitente(codigoRemitente);
    }

    public Remitente() {
        this.nombre = "no info";
        this.apellido = "no info";
        this.telefono = "no info";
        this.correo = "no infol";
        this.direccion = "no info";
        this.codigoRemitente = "no info";
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        if (nombre == null || nombre.trim().isEmpty()) {
            throw new IllegalArgumentException("El nombre del remitente es obligatorio.");
        }
        this.nombre = nombre.trim();
    }

    public String getCodigoRemitente() {
        return codigoRemitente;
    }

    public void setCodigoRemitente(String codigoRemitente) {
        if (codigoRemitente == null || !codigoRemitente.trim().matches("^ENT-\\d{4}$")) {
            throw new IllegalArgumentException("El código del remitente debe tener el formato ENT-0001.");
        }
        this.codigoRemitente = codigoRemitente.trim();
    }

    public String getDireccion() {
        return direccion;
    }

    public void setDireccion(String direccion) {
        this.direccion = direccion == null ? "" : direccion.trim();
    }

    public String getTelefono() {
        return telefono;
    }

    public void setTelefono(String telefono) {
        this.telefono = telefono == null ? "" : telefono.trim();
    }

    public String getCorreo() {
        return correo;
    }

    public void setCorreo(String correo) {
        if (correo == null || correo.trim().isEmpty()) {
            throw new IllegalArgumentException("El correo del remitente es obligatorio.");
        }
        String limpio = correo.trim().toLowerCase();
        int arroba = limpio.indexOf('@');
        if (arroba <= 0 || !limpio.endsWith("@bicilog.cl")) {
            throw new IllegalArgumentException("El correo del remitente debe terminar en @bicilog.cl (ej: usuario@bicilog.cl).");
        }
        this.correo = limpio;
    }

    public String getApellido() {
        return apellido;
    }

    public void setApellido(String apellido) {
        this.apellido = apellido == null ? "" : apellido.trim();
    }

    @Override
    public String toString() {
        String nombreCompleto = (apellido == null || apellido.isBlank() || "no info".equalsIgnoreCase(apellido))
                ? nombre
                : nombre + " " + apellido;
        return codigoRemitente + " - " + nombreCompleto;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Remitente other)) return false;
        return Objects.equals(codigoRemitente, other.codigoRemitente);
    }

    @Override
    public int hashCode() {
        return Objects.hash(codigoRemitente);
    }
}