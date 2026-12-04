package cl.duoc.bicilog.model;

public abstract class OrdenEnvio  implements Calculable{

    private String codigo;
    private String descripcion;
    private int cantidadEnvios;
    private boolean estado;
    private String remitente;

    public OrdenEnvio(String codigo, String descripcion, int cantidadEnvios, boolean estado, String remitente) {
        this.codigo = codigo;
        this.descripcion = descripcion;
        this.cantidadEnvios = cantidadEnvios;
        this.estado = estado;
        this.remitente = remitente;
    }

    public OrdenEnvio() {
    this("No info", "No info", 0, false, null);
    }

    public String getCodigo() {
        return codigo;
    }

    public void setCodigo(String codigo) {
        this.codigo = codigo;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public void setDescripcion(String descripcion) {
        this.descripcion = descripcion;
    }

    public int getCantidadEnvios() {
        return cantidadEnvios;
    }

    public void setCantidadEnvios(int cantidadEnvios) {
        this.cantidadEnvios = cantidadEnvios;
    }

    public boolean isEstado() {
        return estado;
    }

    public void setEstado(boolean estado) {
        this.estado = estado;
    }

    public String getRemitente() {
        return remitente;
    }

    public void setRemitente(String remitente) {
        this.remitente = remitente;
    }
}
