package cl.duoc.bicilog.model;

public final class EnvioDocumentos extends OrdenEnvio implements Resumible {

    private int kilometro;
    private boolean prioridad;

    public EnvioDocumentos(int kilometro, boolean prioridad) {
        setKilometro(kilometro);
        this.prioridad = prioridad;
    }

    public EnvioDocumentos() {
        this(1,false);
    }

    public EnvioDocumentos(String codigo, String descripcion, int cantidadEnvios, String estado,
                           Remitente remitente, int kilometro, boolean prioridad) {
        super(codigo, descripcion, cantidadEnvios, estado, remitente);
        setKilometro(kilometro);
        this.prioridad = prioridad;
    }

    public int getKilometro() {
        return kilometro;
    }

    public void setKilometro(int kilometro) {
        if (kilometro < 1 || kilometro > 500) {
            throw new IllegalArgumentException("Kilometros fuera de rango");
        }
        this.kilometro = kilometro;
    }

    public boolean isPrioridad() {
        return prioridad;
    }

    public void setPrioridad(boolean prioridad) {
        this.prioridad = prioridad;
    }

    @Override
    public double calcularValor() {
        return calcularEnvioDocumentos(getCantidadEnvios(),kilometro,prioridad);
    }

    @Override
    public String obtenerResumen() {
        String estadoPrioridad = prioridad ? "Urgente" : "Normal";

        return "Documento: " + getCodigo()
                + " | Descripcion: " + getDescripcion()
                + " | Cantidad: " + getCantidadEnvios()
                + " | Kilometros: " + kilometro
                + " | Prioridad: " + estadoPrioridad
                + " | Estado: " + getEstado()
                + " | Total: $" + calcularValor();
    }
}