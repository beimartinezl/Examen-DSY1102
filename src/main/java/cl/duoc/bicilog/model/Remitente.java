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

    //creo que podia usar el this();
    //pero lo dejare asi mas bonito
    public Remitente() {
        this.nombre = "no info";
        this.apellido = "no info";
        this.telefono = "no info";
        this.correo = "ejemplo@example.com";
        this.direccion = "no info";
        this.codigoRemitente = "ENT-0000";
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        if (nombre == null || nombre.trim().isEmpty()) {
            throw new IllegalArgumentException("El nombre del remitente es obligatorio");
        }
        this.nombre = nombre.trim();
    }

    public String getCodigoRemitente() {
        return codigoRemitente;
    }


    //el ^ indica el inicio el 4 es por los 4 caracteres y el \\d es no me acuerdo xd
    //signo dolar el final del texto
    public void setCodigoRemitente(String codigoRemitente) {
        if (codigoRemitente == null || !codigoRemitente.trim().matches("^ENT-\\d{4}$")) {
            throw new IllegalArgumentException("El código del remitente debe tener el formato ENT-0001");
        }
        this.codigoRemitente = codigoRemitente.trim();
    }

    public String getDireccion() {
        return direccion;
    }


    //si direccion es nulo guarda texto vacio es solo visual
    //si no guarda (this.direccion) en teoria guarda la direccion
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


    // lo cambie para que pueda insertar cualquier correo
    // en teoria el correo del remitente es del cliente no de bicilog
    // ahi chequea que haya algo antes del arroba, que haya texto entre el arroba y el punto
    // que haya texto despues del punto, que haya solo 1 arroba y que no hayan espacios
    public void setCorreo(String correo) {
        if (correo == null || correo.trim().isEmpty()) {
            throw new IllegalArgumentException("El correo del remitente es obligatorio");
        }
        String limpio = correo.trim().toLowerCase();
        int arroba = limpio.indexOf('@');
        int punto = limpio.lastIndexOf('.');
        if (arroba <= 0 || punto <= arroba + 1
                || punto == limpio.length() - 1
                || arroba != limpio.lastIndexOf('@')
                || limpio.contains(" ")) {
            throw new IllegalArgumentException("El correo del remitente no es valido");
        }
        this.correo = limpio;
    }

    public String getApellido() {
        return apellido;
    }

    //si apellido es null guarda texto vacio (visual xd)
    //si no guarda el apellido normal lmao
    public void setApellido(String apellido) {
        this.apellido = apellido == null ? "" : apellido.trim();
    }
}