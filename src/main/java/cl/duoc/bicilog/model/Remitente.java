package cl.duoc.bicilog.model;

public class Remitente {

    private String nombre;
    private String apellido;
    private String correo;
    private String telefono;
    private String direccion;
    private String codigoRemitente;

    public Remitente(String nombre, String apellido, String telefono, String correo, String direccion, String codigoRemitente) {
        this.nombre = nombre;
        this.apellido = apellido;
        this.telefono = telefono;
        this.correo = correo;
        this.direccion = direccion;
        this.codigoRemitente = codigoRemitente;
    }

    public Remitente() {
        this("no info","no info","no info","no info","no info","no info");
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public String getCodigoRemitente() {
        return codigoRemitente;
    }

    public void setCodigoRemitente(String codigoRemitente) {
        this.codigoRemitente = codigoRemitente;
    }

    public String getDireccion() {
        return direccion;
    }

    public void setDireccion(String direccion) {
        this.direccion = direccion;
    }

    public String getTelefono() {
        return telefono;
    }

    public void setTelefono(String telefono) {
        this.telefono = telefono;
    }

    public String getCorreo() {
        return correo;
    }

    public void setCorreo(String correo) {
        this.correo = correo;
    }

    public String getApellido() {
        return apellido;
    }

    public void setApellido(String apellido) {
        this.apellido = apellido;
    }
}
