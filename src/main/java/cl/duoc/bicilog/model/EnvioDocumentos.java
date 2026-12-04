package cl.duoc.bicilog.model;

public final class EnvioDocumentos extends OrdenEnvio {

    private int kilometro;
    private boolean prioridad;

    public EnvioDocumentos(int kilometro, boolean prioridad) {
        super();
        setKilometro(kilometro);
        setPrioridad(prioridad);
    }

    public EnvioDocumentos() {
        super();
        this.kilometro = 0;
        this.prioridad = false;
    }

    public EnvioDocumentos(String codigo, String descripcion, int cantidadEnvios, String estado,
                           Remitente remitente, int kilometro, boolean prioridad) {
        super(codigo, descripcion, cantidadEnvios, estado, remitente);
        setKilometro(kilometro);
        setPrioridad(prioridad);
    }

    public String obtenerResumen() {
        String tipoPrioridad = prioridad ? "Con prioridad" : "Normal";
        return String.format(
                "Documentos [%s] | %s | Cantidad: %d | %d km | %s | Estado: %s | Total: $%.0f",
                getCodigo(),
                getDescripcion(),
                getCantidadEnvios(),
                kilometro,
                tipoPrioridad,
                getEstado(),
                calcularValor()
        );
    }

    public int getKilometro() {
        return kilometro;
    }

    public void setKilometro(int kilometro) {
        if (kilometro < 0) {
            throw new IllegalArgumentException("Los kilómetros no pueden ser negativos.");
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
        double tarifaBase = 1500.0;
        double costoPorKm = 250.0 * kilometro;
        double recargoPrioridad = prioridad ? 1000.0 : 0.0;
        return (tarifaBase + costoPorKm + recargoPrioridad) * getCantidadEnvios();
    }
}