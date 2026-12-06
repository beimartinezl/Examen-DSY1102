package cl.duoc.bicilog.model;

public abstract class OrdenEnvio  implements Calculable{

    private String codigo;
    private String descripcion;
    private int cantidadEnvios;
    private String estado;
    private Remitente remitente;

    public OrdenEnvio(String codigo, String descripcion, int cantidadEnvios, String estado, Remitente remitente) {
        setCodigo(codigo);
        setDescripcion(descripcion);
        setCantidadEnvios(cantidadEnvios);
        setEstado(estado);
        setRemitente(remitente);
    }

    public OrdenEnvio() {
        this("ENV-0000", "No info", 1, "Pendiente", new Remitente());
    }

    public String getCodigo() {
        return codigo;
    }

    public void setCodigo(String codigo) {
        if (codigo == null || !codigo.trim().matches("^ENV-\\d{4}$")) {
            throw new IllegalArgumentException("Codigo no valido");
        }
        this.codigo = codigo.trim();
    }

    public String getDescripcion() {
        return descripcion;
    }

    public void setDescripcion(String descripcion) {
        if (descripcion == null || descripcion.trim().isEmpty()) {
            throw new IllegalArgumentException("Descripcion es obligatoria");
        }
        this.descripcion = descripcion.trim();
    }

    public int getCantidadEnvios() {
        return cantidadEnvios;
    }

    public void setCantidadEnvios(int cantidadEnvios) {
        if (cantidadEnvios < 1 || cantidadEnvios > 100) {
            throw new IllegalArgumentException("Cantidad de envios fuera de rango");
        }
        this.cantidadEnvios = cantidadEnvios;
    }

    public String getEstado() {
        return estado;
    }

    public void setEstado(String estado) {
        if (!"Pendiente".equals(estado) &&
                !"En proceso".equals(estado) &&
                !"Finalizada".equals(estado)){
            throw new IllegalArgumentException("Estado no valido");
        }

        this.estado = estado;
    }

    public Remitente getRemitente() {
        return remitente;
    }

    public void setRemitente(Remitente remitente) {
        if (remitente == null) {
            throw new IllegalArgumentException("Remitente obligatorio");
        }
        this.remitente = remitente;
    }
}
