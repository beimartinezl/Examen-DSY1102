package cl.duoc.bicilog.model;

public final class EnvioPaquetes extends OrdenEnvio {

    private boolean proteccion;
    private boolean tamaño;

    public EnvioPaquetes(boolean proteccion, boolean tamaño) {
        this.proteccion = proteccion;
        this.tamaño = tamaño;
    }

    public EnvioPaquetes() {
    }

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
}
