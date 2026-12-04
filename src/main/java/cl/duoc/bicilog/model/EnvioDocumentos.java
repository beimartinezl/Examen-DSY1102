package cl.duoc.bicilog.model;

public class EnvioDocumentos {

    private int kilometro;
    private boolean prioridad;

    public EnvioDocumentos(int kilometro, boolean prioridad) {
        this.kilometro = kilometro;
        this.prioridad = prioridad;
    }

    public EnvioDocumentos() {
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
