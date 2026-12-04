package cl.duoc.bicilog.model;

public final class EnvioDocumentos extends OrdenEnvio {

    private int kilometro;
    private boolean prioridad;

    public EnvioDocumentos(int kilometro, boolean prioridad) {
        this.kilometro = kilometro;
        this.prioridad = prioridad;
    }

    public EnvioDocumentos() {
        this(0,false);
    }

    public EnvioDocumentos(String codigo, String descripcion, int cantidadEnvios, boolean estado,
                           String remitente, int kilometro, boolean prioridad) {
        super(codigo, descripcion, cantidadEnvios, estado, remitente);
        this.kilometro = kilometro;
        this.prioridad = prioridad;
    }

    public double calcularTotal(Calculable calculable) {
        return calculable.calcularEnvioDocumentos(getCantidadEnvios(), kilometro, prioridad);
    }

    public int getKilometro() {
        return kilometro;
    }

    public void setKilometro(int kilometro) {
        this.kilometro = kilometro;
    }

    public boolean isPrioridad() {
        return prioridad;
    }

    public void setPrioridad(boolean prioridad) {
        this.prioridad = prioridad;
    }
}