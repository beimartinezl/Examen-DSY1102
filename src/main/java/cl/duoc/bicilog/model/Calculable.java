package cl.duoc.bicilog.model;

public interface Calculable {

    public static final double TARIFA_DOCUMENTO_NORMAL = 50.0;
    public static final double TARIFA_DOCUMENTO_URGENTE = 150.0;

    public static final double TARIFA_PAQUETE_PEQUENO = 2000.0;
    public static final double TARIFA_PAQUETE_MEDIANO = 3500.0;

    public static final double RECARGO_PROTECCION_SIMPLE = 0.0;
    public static final double RECARGO_PROTECCION_REFORZADA = 500.0;

    public default double calcularEnvioDocumentos(int cantidadEnvios, int kilometros, boolean prioridad) {
        double tarifa = prioridad ? TARIFA_DOCUMENTO_URGENTE : TARIFA_DOCUMENTO_NORMAL;
        return cantidadEnvios * kilometros * tarifa;
    }

    public default double calcularEnvioPaquetes(int cantidadEnvios, boolean tamaño, boolean proteccion) {
        double tarifa = tamaño ? TARIFA_PAQUETE_MEDIANO : TARIFA_PAQUETE_PEQUENO;
        double recargo = proteccion ? RECARGO_PROTECCION_REFORZADA : RECARGO_PROTECCION_SIMPLE;

        return cantidadEnvios * (tarifa + recargo);
    }

    public double calcularValor();
}