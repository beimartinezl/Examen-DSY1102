package cl.duoc.bicilog.model;

//quizas tenga que cambiar la ñ esperemos que no

public class EnvioPaquetes extends OrdenEnvio implements Resumible {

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

    @Override
    public String obtenerResumen() {
        String estadoProteccion = proteccion ? "Reforzada" : "Simple";
        String estadoTamaño = tamaño ? "Mediano" : "Pequeño";

        return "Paquete: " + getCodigo()
                + " | Descripcion: " + getDescripcion()
                + " | Cantidad: " + getCantidadEnvios()
                + " | Proteccion: " + estadoProteccion
                + " | Tamaño: " + estadoTamaño
                + " | Estado: " + getEstado()
                + " | Total: $" + calcularValor();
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
        return calcularEnvioPaquetes(getCantidadEnvios(), tamaño, proteccion);
    }


}