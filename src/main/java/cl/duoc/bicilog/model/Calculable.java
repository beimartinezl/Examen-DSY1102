package cl.duoc.bicilog.model;

public class Calculable {

    public static final double TARIFA_DOCUMENTO_NORMAL = 50.0;
    public static final double TARIFA_DOCUMENTO_URGENTE = 150.0;

    public static final double TARIFA_PAQUETE_PEQUENO = 2000.0;
    public static final double TARIFA_PAQUETE_MEDIANO = 3500.0;

    public static final double RECARGO_PROTECCION_SIMPLE = 0.0;
    public static final double RECARGO_PROTECCION_REFORZADA = 500.0;

    // Documentos: cambiamos de prioridad haciendo que
    // false = normal ($50), true = urgente ($150),

    public double calcularEnvioDocumentos(int cantidadEnvios, int kilometro, boolean prioridad) {
        double tarifa = prioridad ? TARIFA_DOCUMENTO_URGENTE : TARIFA_DOCUMENTO_NORMAL;
        return cantidadEnvios * kilometro * tarifa;
    }

    // Paquete:  cambiamos de prioridad haciendo que
    // tamaño -> true = mediano ($3.500), false = pequeño ($2.000)
    // Proteccion:  cambiamos de prioridad haciendo que
    // proteccion -> true = reforzada ($500), false = simple ($0)


    public double calcularEnvioPaquete(int cantidadEnvios, boolean tamano, boolean proteccion) {
        double tarifaTamano = tamano ? TARIFA_PAQUETE_MEDIANO : TARIFA_PAQUETE_PEQUENO;
        double recargoProteccion = proteccion ? RECARGO_PROTECCION_REFORZADA : RECARGO_PROTECCION_SIMPLE;
        return cantidadEnvios * (tarifaTamano + recargoProteccion);
    }
}