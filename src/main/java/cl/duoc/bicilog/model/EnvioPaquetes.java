package cl.duoc.bicilog.model;

//quizas tenga que cambiar la ñ esperemos que no

public final class EnvioPaquetes extends OrdenEnvio {

    private boolean proteccion;
    private boolean tamaño;

    public EnvioPaquetes(String codigo, String descripcion, int cantidadEnvios,
                         String estado, Remitente remitente,
                         boolean proteccion, boolean tamaño) {
        super(codigo, descripcion, cantidadEnvios, estado, remitente);
        this.proteccion = proteccion;
        this.tamaño = tamaño;
    }

    public EnvioPaquetes() {
        super();
        this.proteccion = false;
        this.tamaño = false;
    }

    public String obtenerResumen() {
        String estadoProteccion = proteccion ? "Con protección" : "Sin protección";
        String estadoTamaño = tamaño ? "Gran tamaño / Sobredimensionado" : "Tamaño estándar";
        return String.format(
                "Paquete [%s] | %s | Cantidad: %d | %s | %s | Estado: %s | Total: $%.0f",
                getCodigo(),
                getDescripcion(),
                getCantidadEnvios(),
                estadoProteccion,
                estadoTamaño,
                getEstado(),
                calcularValor()
        );
    }

    //recordatorio de que si es boolean es is y no set
    public boolean isProteccion() {
        return proteccion;
    }

    public void setProteccion(boolean proteccion) {
        this.proteccion = proteccion;
    }

    public boolean isTamaño() {
        return tamaño;
    }

    public void setTamaño(boolean tamaño) {
        this.tamaño = tamaño;
    }


    //tuve que configurar los atajos de teclas para poder hacer estoXDDD
    @Override
    public double calcularValor() {
        double tarifaBasePorEnvio = 3500.0;
        double recargoProteccion = proteccion ? 1200.0 : 0.0;
        double recargoTamaño = tamaño ? 1800.0 : 0.0;
        return (tarifaBasePorEnvio + recargoProteccion + recargoTamaño) * getCantidadEnvios();
    }
}