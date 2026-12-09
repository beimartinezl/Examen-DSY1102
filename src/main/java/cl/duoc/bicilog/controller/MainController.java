package cl.duoc.bicilog.controller;

import cl.duoc.bicilog.dao.PersistenciaException;
import cl.duoc.bicilog.model.EnvioDocumentos;
import cl.duoc.bicilog.model.EnvioPaquetes;
import cl.duoc.bicilog.model.OrdenEnvio;
import cl.duoc.bicilog.model.Remitente;
import cl.duoc.bicilog.repository.EnvioRepository;
import cl.duoc.bicilog.repository.RemitenteRepository;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.util.StringConverter;

import java.util.List;
import java.util.Optional;

public class MainController {

    // --- Pestaña Órdenes de envío ---
    @FXML private TextField txtBuscar;
    @FXML private TextField txtBuscarRemitente;
    @FXML private TextField txtCodigo;
    @FXML private TextField txtDescripcion;
    @FXML private TextField txtCantidad;
    @FXML private ComboBox<String> cmbTipoEnvio;
    @FXML private ComboBox<String> cmbEstado;
    @FXML private ComboBox<Remitente> cmbRemitente;

    @FXML private Button btnGuardarOrden;
    @FXML private Button btnEditarOrden;
    @FXML private Button btnEliminarOrden;
    @FXML private Button btnLimpiarOrden;

    @FXML private TableView<OrdenEnvio> tablaOrdenes;
    @FXML private TableColumn<OrdenEnvio, String> colCodigo;
    @FXML private TableColumn<OrdenEnvio, String> colDescripcion;
    @FXML private TableColumn<OrdenEnvio, String> colTipo;
    @FXML private TableColumn<OrdenEnvio, Integer> colCantidad;
    @FXML private TableColumn<OrdenEnvio, String> colEstado;
    @FXML private TableColumn<OrdenEnvio, String> colRemitente;

    @FXML private TableColumn<OrdenEnvio, String> colPrecio;
    @FXML private TableColumn<OrdenEnvio, String> colKilometros;

    // --- Pestaña Remitentes ---
    @FXML private TextField txtCodigoRemitente;
    @FXML private TextField txtNombre;
    @FXML private TextField txtApellido;
    @FXML private TextField txtTelefono;
    @FXML private TextField txtCorreo;
    @FXML private TextField txtDireccion;

    @FXML private Button btnGuardarRemitente;
    @FXML private Button btnEditarRemitente;
    @FXML private Button btnEliminarRemitente;
    @FXML private Button btnLimpiarRemitente;

    @FXML private TableView<Remitente> tablaRemitentes;
    @FXML private TableColumn<Remitente, String> colCodRemitente;
    @FXML private TableColumn<Remitente, String> colNombre;
    @FXML private TableColumn<Remitente, String> colApellido;
    @FXML private TableColumn<Remitente, String> colTelefono;
    @FXML private TableColumn<Remitente, String> colCorreo;
    @FXML private TableColumn<Remitente, String> colDireccion;

    private final EnvioRepository envioRepository = new EnvioRepository();
    private final RemitenteRepository remitenteRepository = new RemitenteRepository();

    private final ObservableList<OrdenEnvio> ordenesObs = FXCollections.observableArrayList();
    private final ObservableList<Remitente> remitentesObs = FXCollections.observableArrayList();

    @FXML
    public void initialize() {
        configurarCombos();
        configurarColumnasOrdenes();
        configurarColumnasRemitentes();
        configurarEventos();
        cargarDatosIniciales();
    }

    private void configurarCombos() {
        cmbTipoEnvio.setItems(FXCollections.observableArrayList("EnvioDocumentos", "EnvioPaquetes"));
        cmbEstado.setItems(FXCollections.observableArrayList("Pendiente", "En proceso", "Finalizada"));
        cmbEstado.setValue("Pendiente");
        cmbEstado.setDisable(true);

        cmbRemitente.setItems(remitentesObs);
        cmbRemitente.setConverter(new StringConverter<>() {
            @Override
            public String toString(Remitente r) {
                if (r == null) {
                    return "";
                }
                return r.getCodigoRemitente() + " - " + r.getNombre() + " " + r.getApellido();
            }

            @Override
            public Remitente fromString(String string) {
                return null;
            }
        });
    }

    private void configurarColumnasOrdenes() {
        colCodigo.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getCodigo()));
        colDescripcion.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getDescripcion()));
        colTipo.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getClass().getSimpleName()));
        colCantidad.setCellValueFactory(data -> new SimpleIntegerProperty(data.getValue().getCantidadEnvios()).asObject());
        colEstado.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getEstado()));
        colKilometros.setCellValueFactory(data -> {
            OrdenEnvio orden = data.getValue();
            if (orden instanceof EnvioDocumentos doc) {
                return new SimpleStringProperty(doc.getKilometro() + " km");
            }
            return new SimpleStringProperty("-");
        });
        colPrecio.setCellValueFactory(data ->
                new SimpleStringProperty("$" + String.format("%.0f", data.getValue().calcularValor())));
        colRemitente.setCellValueFactory(data -> {
            Remitente r = data.getValue().getRemitente();
            return new SimpleStringProperty(r != null ? r.getCodigoRemitente() : "");
        });
        tablaOrdenes.setItems(ordenesObs);
    }

    private void configurarColumnasRemitentes() {
        colCodRemitente.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getCodigoRemitente()));
        colNombre.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getNombre()));
        colApellido.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getApellido()));
        colTelefono.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getTelefono()));
        colCorreo.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getCorreo()));
        colDireccion.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getDireccion()));
        tablaRemitentes.setItems(remitentesObs);
    }

    private void configurarEventos() {
        txtBuscar.textProperty().addListener((obs, anterior, actual) -> buscarOrdenes());
        txtBuscarRemitente.textProperty().addListener((obs, anterior, actual) -> buscarRemitente());
        btnGuardarOrden.setOnAction(e -> guardarOrden());
        btnEditarOrden.setOnAction(e -> editarOrden());
        btnEliminarOrden.setOnAction(e -> eliminarOrden());
        btnLimpiarOrden.setOnAction(e -> limpiarFormularioOrden());

        tablaOrdenes.getSelectionModel().selectedItemProperty().addListener((obs, oldSel, newSel) -> {
            if (newSel != null) {
                cargarOrdenEnFormulario(newSel);
            }
        });

        tablaRemitentes.getSelectionModel().selectedItemProperty().addListener((obs, oldSel, newSel) -> {
            if (newSel != null) {
                cargarRemitenteEnFormulario(newSel);
            }
        });

        btnGuardarRemitente.setOnAction(e -> guardarRemitente());
        btnEditarRemitente.setOnAction(e -> editarRemitente());
        btnEliminarRemitente.setOnAction(e -> eliminarRemitente());
        btnLimpiarRemitente.setOnAction(e -> limpiarFormularioRemitente());

        tablaRemitentes.getSelectionModel().selectedItemProperty().addListener((obs, oldSel, newSel) -> {
            if (newSel != null) {
                cargarRemitenteEnFormulario(newSel);
            }
        });
    }

    private void cargarDatosIniciales() {
        cargarRemitentes();
        cargarOrdenes();
    }

    private void cargarRemitentes() {
        try {
            Remitente seleccionadoCombo = cmbRemitente.getValue();
            List<Remitente> lista = remitenteRepository.obtenerTodos();
            remitentesObs.setAll(lista);

            if (seleccionadoCombo != null) {
                lista.stream()
                        .filter(r -> r.getCodigoRemitente().equals(seleccionadoCombo.getCodigoRemitente()))
                        .findFirst()
                        .ifPresent(cmbRemitente::setValue);
            }
        } catch (PersistenciaException e) {
            mostrarError("Error al cargar remitentes", e.getMessage());
        }
    }

    private void cargarOrdenes() {
        try {
            List<OrdenEnvio> lista = envioRepository.obtenerTodos();
            ordenesObs.setAll(lista);
            buscarOrdenes();
        } catch (PersistenciaException e) {
            mostrarError("Error al cargar ordenes", e.getMessage());
        }
    }

    private void buscarOrdenes() {
        String texto = txtBuscar.getText().trim().toLowerCase();
        ObservableList<OrdenEnvio> resultado = FXCollections.observableArrayList();
        for (OrdenEnvio orden : ordenesObs) {
            String codigo = orden.getCodigo().toLowerCase();
            String nombre = orden.getRemitente().getNombre().toLowerCase();
            if (codigo.contains(texto) || nombre.contains(texto)) {
                resultado.add(orden);
            }
        }
        tablaOrdenes.setItems(resultado);
    }

    private void buscarRemitente() {
        String texto = txtBuscarRemitente.getText().trim().toLowerCase();
        ObservableList<Remitente> resultadoR = FXCollections.observableArrayList();
        for (Remitente remitente : remitentesObs) {
            String codigoR = remitente.getCodigoRemitente().toLowerCase();
            String nombreR = remitente.getNombre().toLowerCase();
            if (codigoR.contains(texto) || nombreR.contains(texto)) {
                resultadoR.add(remitente);
            }
        }
        tablaRemitentes.setItems(resultadoR);
    }

    private void guardarOrden() {
        try {
            cmbEstado.setValue("Pendiente");
            OrdenEnvio orden = construirOrdenDesdeFormulario(null);
            envioRepository.guardar(orden);
            cargarOrdenes();
            limpiarFormularioOrden();
            mostrarInfo("Orden registrada", "Total calculado: $" + String.format("%.0f", orden.calcularValor()));
        } catch (NumberFormatException e) {
            mostrarError("Dato inválido", "La cantidad de envíos debe ser un número entero.");
        } catch (IllegalArgumentException | PersistenciaException e) {
            mostrarError("Error al guardar orden", e.getMessage());
        }
    }

    private void editarOrden() {
        OrdenEnvio seleccionada = tablaOrdenes.getSelectionModel().getSelectedItem();
        if (seleccionada == null) {
            mostrarError("Sin selección", "Selecciona una orden en la tabla para editar.");
            return;
        }
        try {
            OrdenEnvio actualizada = construirOrdenDesdeFormulario(seleccionada);
            envioRepository.actualizar(actualizada);
            cargarOrdenes();
            limpiarFormularioOrden();
            mostrarInfo("Orden actualizada", "Total calculado: $" + String.format("%.0f", actualizada.calcularValor()));
        } catch (NumberFormatException e) {
            mostrarError("Dato inválido", "La cantidad de envíos debe ser un número entero.");
        } catch (IllegalArgumentException | PersistenciaException e) {
            mostrarError("Error al actualizar orden", e.getMessage());
        }
    }

    private void eliminarOrden() {
        OrdenEnvio seleccionada = tablaOrdenes.getSelectionModel().getSelectedItem();
        if (seleccionada == null) {
            mostrarError("Sin selección", "Selecciona una orden en la tabla para eliminar.");
            return;
        }
        if (!pedirConfirmacion("Eliminar orden", "¿Quiere eliminar orden " + seleccionada.getCodigo() + "?", "Eliminar", "Cancelar")) {
            return;
        }
        try {
            envioRepository.eliminar(seleccionada.getCodigo());
            cargarOrdenes();
            limpiarFormularioOrden();
            mostrarInfo("Orden eliminada", "Se eliminó la orden " + seleccionada.getCodigo());
        } catch (PersistenciaException e) {
            mostrarError("Error al eliminar orden", e.getMessage());
        }
    }

    private OrdenEnvio construirOrdenDesdeFormulario(OrdenEnvio existente) {
        String codigo;
        if (existente == null) {
            codigo = txtCodigo.getText().trim();
        } else {
            codigo = existente.getCodigo();
        }
        String descripcion = txtDescripcion.getText().trim();
        String cantidadTexto = txtCantidad.getText().trim();
        String tipo = cmbTipoEnvio.getValue();
        String estado = cmbEstado.getValue();
        Remitente remitente = cmbRemitente.getValue();
        if (cantidadTexto.isEmpty()) {
            throw new IllegalArgumentException("La cantidad de envíos es obligatoria.");
        }
        int cantidad = Integer.parseInt(cantidadTexto);

        if (tipo == null || tipo.isBlank()) {
            throw new IllegalArgumentException("Debes seleccionar un tipo de envío.");
        }
        if (estado == null || estado.isBlank()) {
            throw new IllegalArgumentException("Debes seleccionar un estado.");
        }
        if (remitente == null) {
            throw new IllegalArgumentException("Debes seleccionar un remitente.");
        }
        if ("EnvioDocumentos".equals(tipo)) {
            int kmDefault = (existente instanceof EnvioDocumentos) ? ((EnvioDocumentos) existente).getKilometro() : 1;
            int km = pedirEntero("Kilómetros del envío (1 - 500)", kmDefault);
            boolean prioridad = pedirConfirmacion(
                    "Prioridad del documento",
                    "Seleccione la prioridad de entrega:",
                    "Urgente (con prioridad)",
                    "Normal"
            );
            return new EnvioDocumentos(codigo, descripcion, cantidad, estado, remitente, km, prioridad);
        } else if ("EnvioPaquetes".equals(tipo)) {
            boolean tamano = pedirConfirmacion(
                    "Tamaño del paquete",
                    "Seleccione el tamaño del paquete:",
                    "Mediano",
                    "Pequeño"
            );
            boolean proteccion = pedirConfirmacion(
                    "Protección del paquete",
                    "¿Qué nivel de protección requiere?",
                    "Reforzada",
                    "Estándar"
            );
            return new EnvioPaquetes(codigo, descripcion, cantidad, estado, remitente, proteccion, tamano);
        }
        throw new IllegalArgumentException("Tipo de envío no soportado.");
    }


    private void cargarOrdenEnFormulario(OrdenEnvio orden) {
        txtCodigo.setText(orden.getCodigo());
        txtCodigo.setDisable(true);
        txtDescripcion.setText(orden.getDescripcion());
        txtCantidad.setText(String.valueOf(orden.getCantidadEnvios()));
        cmbTipoEnvio.setValue(orden instanceof EnvioDocumentos ? "EnvioDocumentos" : "EnvioPaquetes");
        cmbTipoEnvio.setDisable(true);
        cmbEstado.setValue(orden.getEstado());
        cmbEstado.setDisable(false);
        cmbRemitente.setValue(orden.getRemitente());
    }

    private void limpiarFormularioOrden() {
        txtCodigo.clear();
        txtCodigo.setDisable(false);
        txtDescripcion.clear();
        txtCantidad.clear();
        cmbTipoEnvio.setValue(null);
        cmbTipoEnvio.setDisable(false);
        cmbEstado.setValue("Pendiente");
        cmbEstado.setDisable(true);
        cmbRemitente.setValue(null);
        tablaOrdenes.getSelectionModel().clearSelection();
        btnGuardarOrden.setDisable(false);
    }

    private void guardarRemitente() {
        try {
            Remitente remitente = construirRemitenteDesdeFormulario();
            remitenteRepository.guardar(remitente);
            cargarRemitentes();
            limpiarFormularioRemitente();
            mostrarInfo("Remitente registrado", "Se guardó el remitente " + remitente.getCodigoRemitente());
        } catch (IllegalArgumentException | PersistenciaException e) {
            mostrarError("Error al guardar remitente", e.getMessage());
        }
    }

    private void editarRemitente() {
        Remitente seleccionado = tablaRemitentes.getSelectionModel().getSelectedItem();
        if (seleccionado == null && txtCodigoRemitente.getText().trim().isEmpty()) {
            mostrarError("Sin selección", "Selecciona un remitente en la tabla para editar.");
            return;
        }
        try {
            Remitente remitente = construirRemitenteDesdeFormulario();
            remitenteRepository.actualizar(remitente);
            cargarRemitentes();
            cargarOrdenes();
            limpiarFormularioRemitente();
            mostrarInfo("Remitente actualizado", "Se actualizó el remitente " + remitente.getCodigoRemitente());
        } catch (IllegalArgumentException | PersistenciaException e) {
            mostrarError("Error al actualizar remitente", e.getMessage());
        }
    }

    private void eliminarRemitente() {
        Remitente seleccionado = tablaRemitentes.getSelectionModel().getSelectedItem();
        String codigo = (seleccionado != null)
                ? seleccionado.getCodigoRemitente()
                : txtCodigoRemitente.getText().trim();

        if (codigo.isEmpty()) {
            mostrarError("Sin selección", "Selecciona un remitente en la tabla para eliminar.");
            return;
        }

        try {
            remitenteRepository.eliminar(codigo);
            cargarRemitentes();
            limpiarFormularioRemitente();
            mostrarInfo("Remitente eliminado", "Se eliminó el remitente " + codigo);
        } catch (PersistenciaException e) {
            mostrarError("Error al eliminar remitente", e.getMessage());
        }
    }

    private Remitente construirRemitenteDesdeFormulario() {
        String codigo = txtCodigoRemitente.getText().trim();
        String nombre = txtNombre.getText().trim();
        String apellido = txtApellido.getText().trim();
        String telefono = txtTelefono.getText().trim();
        String correo = txtCorreo.getText().trim();
        String direccion = txtDireccion.getText().trim();

        if (codigo.isEmpty() || nombre.isEmpty() || apellido.isEmpty()) {
            throw new IllegalArgumentException("Código, nombre y apellido del remitente son obligatorios.");
        }

        Remitente r = new Remitente();
        r.setCodigoRemitente(codigo);
        r.setNombre(nombre);
        r.setApellido(apellido);
        r.setTelefono(telefono);
        r.setCorreo(correo);
        r.setDireccion(direccion);
        return r;
    }

    private void cargarRemitenteEnFormulario(Remitente r) {
        txtCodigoRemitente.setText(r.getCodigoRemitente());
        txtNombre.setText(r.getNombre());
        txtApellido.setText(r.getApellido());
        txtTelefono.setText(r.getTelefono());
        txtCorreo.setText(r.getCorreo());
        txtDireccion.setText(r.getDireccion());
    }

    private void limpiarFormularioRemitente() {
        txtCodigoRemitente.clear();
        txtNombre.clear();
        txtApellido.clear();
        txtTelefono.clear();
        txtCorreo.clear();
        txtDireccion.clear();
        tablaRemitentes.getSelectionModel().clearSelection();
    }

    private int pedirEntero(String mensaje, int valorInicial) {
        TextInputDialog dialog = new TextInputDialog(String.valueOf(valorInicial));
        dialog.setTitle("Dato adicional");
        dialog.setHeaderText(null);
        dialog.setContentText(mensaje);
        Optional<String> res = dialog.showAndWait();
        if (res.isEmpty()) {
            throw new IllegalArgumentException("Operación cancelada.");
        }
        return Integer.parseInt(res.get().trim());
    }

    private boolean pedirConfirmacion(String titulo, String pregunta, String textoTrue, String textoFalse) {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle(titulo);
        alert.setHeaderText(null);
        alert.setContentText(pregunta);
        ButtonType btnTrue = new ButtonType(textoTrue);
        ButtonType btnFalse = new ButtonType(textoFalse, ButtonBar.ButtonData.CANCEL_CLOSE);
        alert.getButtonTypes().setAll(btnTrue, btnFalse);
        Optional<ButtonType> res = alert.showAndWait();
        return res.isPresent() && res.get() == btnTrue;
    }

    private void mostrarInfo(String titulo, String mensaje) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(titulo);
        alert.setHeaderText(null);
        alert.setContentText(mensaje);
        alert.showAndWait();
    }

    private void mostrarError(String titulo, String mensaje) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle(titulo);
        alert.setHeaderText(null);
        alert.setContentText(mensaje);
        alert.showAndWait();
    }
}