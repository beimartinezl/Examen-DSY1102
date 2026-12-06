package cl.duoc.bicilog.model;

public abstract class OrdenEnvio implements Calculable {

    public static final String ESTADO_PENDIENTE = "Pendiente";
    public static final String ESTADO_EN_PROCESO = "En proceso";
    public static final String ESTADO_FINALIZADA = "Finalizada";

    private String codigo;
    private String descripcion;
    private int cantidadEnvios;
    private String estado;
    private Remitente remitente;

    public OrdenEnvio(String codigo, String descripcion, int cantidadEnvios, String estado, Remitente remitente) {

        //llamo los setter dentro para evitar duplicar reglas de validacion
        //y se logra que siempre tenga datos validos
        //no guardamos datos corruptos
        //quizas a profe le guste
        setCodigo(codigo);
        setDescripcion(descripcion);
        setCantidadEnvios(cantidadEnvios);
        setEstado(estado == null || estado.isBlank() ? ESTADO_PENDIENTE : estado);
        setRemitente(remitente);
    }

    public OrdenEnvio() {
        this.codigo = "no info";
        this.descripcion = "No info";
        this.cantidadEnvios = 0;
        this.estado = ESTADO_PENDIENTE;
        this.remitente = null;
    }

    public abstract double calcularValor();

    public String getCodigo() {
        return codigo;
    }

    public void setCodigo(String codigo) {
        if (this.codigo != null && !this.codigo.isBlank() && !"ENV-0000".equals(this.codigo)) {
            throw new IllegalStateException("El código de la solicitud es inmutable después del registro");
        }
        //Codigos de remitente y envio son ENT y ENV no cunfundir
        if (codigo == null || !codigo.trim().matches("^ENV-\\d{4}$")) {
            throw new IllegalArgumentException("El código debe tener el formato ENV-0001");
        }
        this.codigo = codigo.trim();
    }

    public String getDescripcion() {
        return descripcion;
    }

    public void setDescripcion(String descripcion) {
        if (descripcion == null || descripcion.isBlank()) {
            throw new IllegalArgumentException("La descripción no puede estar vacía");
        }
        this.descripcion = descripcion.trim();
    }

    public int getCantidadEnvios() {
        return cantidadEnvios;
    }

    public void setCantidadEnvios(int cantidadEnvios) {
        if (cantidadEnvios < 1 || cantidadEnvios > 100) {
            throw new IllegalArgumentException("La cantidad de envíos debe estar entre 1 y 100");
        }
        this.cantidadEnvios = cantidadEnvios;
    }

    public String getEstado() {
        return estado;
    }

    public void setEstado(String estado) {
        if (!ESTADO_PENDIENTE.equals(estado)
                && !ESTADO_EN_PROCESO.equals(estado)
                && !ESTADO_FINALIZADA.equals(estado)) {
            throw new IllegalArgumentException("Estado inválido. Use Pendiente, En proceso o Finalizada");
        }
        this.estado = estado;
    }

    public Remitente getRemitente() {
        return remitente;
    }

    public void setRemitente(Remitente remitente) {
        if (remitente == null) {

            //investigar bien el IllegalArgumentException
            throw new IllegalArgumentException("Debe asociar un remitente a la solicitud");
        }
        this.remitente = remitente;
    }
}