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
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.stage.Modality;
import javafx.stage.Stage;
import javafx.util.StringConverter;

import java.net.URL;
import java.util.List;
import java.util.Optional;

public class MainController {

    private static final String TIPO_DOCUMENTOS = "EnvioDocumentos";
    private static final String TIPO_PAQUETE = "EnvioPaquete";

    // --- Órdenes de envío ---
    @FXML private TextField txtBuscar;
    @FXML private TextField txtCodigo;
    @FXML private TextField txtDescripcion;
    @FXML private TextField txtCantidad;
    @FXML private ComboBox<String> cmbTipoEnvio;
    @FXML private ComboBox<String> cmbEstado;
    @FXML private ComboBox<Remitente> cmbRemitente;

    // --- Campos propios de EnvioDocumentos ---
    @FXML private TextField txtKilometros;
    @FXML private CheckBox chkPrioridad;

    // --- Campos propios de EnvioPaquete ---
    @FXML private ComboBox<String> cmbTamano;
    @FXML private CheckBox chkProteccion;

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

    private final EnvioRepository envioRepository = new EnvioRepository();
    private final RemitenteRepository remitenteRepository = new RemitenteRepository();

    private final ObservableList<OrdenEnvio> ordenesObs = FXCollections.observableArrayList();
    private final ObservableList<Remitente> remitentesObs = FXCollections.observableArrayList();

    @FXML
    public void initialize() {
        configurarCombos();
        configurarColumnasOrdenes();
        configurarEventos();
        actualizarCamposPorTipoEnvio(null);
        cargarDatosIniciales();
    }

    private void configurarCombos() {
        cmbTipoEnvio.setItems(FXCollections.observableArrayList(TIPO_DOCUMENTOS, TIPO_PAQUETE));
        cmbEstado.setItems(FXCollections.observableArrayList("Pendiente", "En proceso", "Finalizada"));
        cmbEstado.setValue("Pendiente");
        cmbEstado.setDisable(true);

        cmbTamano.setItems(FXCollections.observableArrayList("Pequeño", "Mediano"));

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

    private void configurarEventos() {
        txtBuscar.textProperty().addListener((obs, anterior, actual) -> buscarOrdenes());
        cmbTipoEnvio.valueProperty().addListener((obs, anterior, actual) -> actualizarCamposPorTipoEnvio(actual));

        btnGuardarOrden.setOnAction(e -> guardarOrden());
        btnEditarOrden.setOnAction(e -> editarOrden());
        btnEliminarOrden.setOnAction(e -> eliminarOrden());
        btnLimpiarOrden.setOnAction(e -> limpiarFormularioOrden());

        tablaOrdenes.getSelectionModel().selectedItemProperty().addListener((obs, oldSel, newSel) -> {
            if (newSel != null) {
                cargarOrdenEnFormulario(newSel);
            }
        });
    }

    private void actualizarCamposPorTipoEnvio(String tipo) {
        boolean esDocumento = TIPO_DOCUMENTOS.equals(tipo);
        boolean esPaquete = TIPO_PAQUETE.equals(tipo) || "EnvioPaquetes".equals(tipo);

        // Habilita solo los campos propios de EnvioDocumentos; limpia y deshabilita los demás
        txtKilometros.setDisable(!esDocumento);
        chkPrioridad.setDisable(!esDocumento);
        if (!esDocumento) {
            txtKilometros.clear();
            chkPrioridad.setSelected(false);
        }

        // Habilita solo los campos propios de EnvioPaquete; limpia y deshabilita los demás
        cmbTamano.setDisable(!esPaquete);
        chkProteccion.setDisable(!esPaquete);
        if (!esPaquete) {
            cmbTamano.setValue(null);
            chkProteccion.setSelected(false);
        }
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
        String texto = txtBuscar.getText() != null ? txtBuscar.getText().trim().toLowerCase() : "";
        ObservableList<OrdenEnvio> resultado = FXCollections.observableArrayList();
        for (OrdenEnvio orden : ordenesObs) {
            String codigo = orden.getCodigo() != null ? orden.getCodigo().toLowerCase() : "";
            String nombre = (orden.getRemitente() != null && orden.getRemitente().getNombre() != null)
                    ? orden.getRemitente().getNombre().toLowerCase()
                    : "";
            if (codigo.contains(texto) || nombre.contains(texto)) {
                resultado.add(orden);
            }
        }
        tablaOrdenes.setItems(resultado);
    }

    @FXML
    private void abrirVentanaRemitentes() {
        try {
            URL fxmlUrl = getClass().getResource("/cl/duoc/bicilog/view/view-remitente.fxml");
            if (fxmlUrl == null) {
                fxmlUrl = getClass().getResource("/cl.duoc.bicilog.view/view-remitente.fxml");
            }
            if (fxmlUrl == null) {
                mostrarError("Error de vista", "No se encontró view-remitente.fxml.");
                return;
            }

            FXMLLoader loader = new FXMLLoader(fxmlUrl);
            Parent root = loader.load();

            Scene scene = new Scene(root);
            URL cssUrl = getClass().getResource("/css/estilos.css");
            if (cssUrl != null) {
                scene.getStylesheets().add(cssUrl.toExternalForm());
            }

            Stage stage = new Stage();
            stage.setTitle("BICILOG - Gestión de Remitentes");
            stage.setScene(scene);
            stage.initModality(Modality.WINDOW_MODAL);
            if (txtCodigo != null && txtCodigo.getScene() != null) {
                stage.initOwner(txtCodigo.getScene().getWindow());
            }
            stage.showAndWait();

            cargarRemitentes();
            cargarOrdenes();
        } catch (Exception e) {
            mostrarError("Error al abrir remitentes", e.getMessage());
        }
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
            mostrarError("Dato inválido", "Verifica que cantidad y kilómetros sean números enteros válidos.");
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
            mostrarError("Dato inválido", "Verifica que cantidad y kilómetros sean números enteros válidos.");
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
        String codigo = (existente == null) ? txtCodigo.getText().trim() : existente.getCodigo();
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

        if (TIPO_DOCUMENTOS.equals(tipo)) {
            if (txtKilometros.isDisabled() || chkPrioridad.isDisabled()) {
                throw new IllegalStateException("Los campos de EnvioDocumentos no están habilitados.");
            }
            String kmTexto = txtKilometros.getText().trim();
            if (kmTexto.isEmpty()) {
                throw new IllegalArgumentException("Debes ingresar los kilómetros del envío.");
            }
            int km = Integer.parseInt(kmTexto);
            boolean prioridad = chkPrioridad.isSelected();
            // No se leen ni procesan cmbTamano ni chkProteccion porque están deshabilitados
            return new EnvioDocumentos(codigo, descripcion, cantidad, estado, remitente, km, prioridad);

        } else if (TIPO_PAQUETE.equals(tipo) || "EnvioPaquetes".equals(tipo)) {
            if (cmbTamano.isDisabled() || chkProteccion.isDisabled()) {
                throw new IllegalStateException("Los campos de EnvioPaquete no están habilitados.");
            }
            String tamanoSeleccionado = cmbTamano.getValue();
            if (tamanoSeleccionado == null || tamanoSeleccionado.isBlank()) {
                throw new IllegalArgumentException("Debes seleccionar el tamaño del paquete.");
            }
            boolean esMediano = "Mediano".equals(tamanoSeleccionado);
            boolean proteccionReforzada = chkProteccion.isSelected();
            // No se leen ni procesan txtKilometros ni chkPrioridad porque están deshabilitados
            return new EnvioPaquetes(codigo, descripcion, cantidad, estado, remitente, proteccionReforzada, esMediano);
        }

        throw new IllegalArgumentException("Tipo de envío no soportado.");
    }

    private void cargarOrdenEnFormulario(OrdenEnvio orden) {
        txtCodigo.setText(orden.getCodigo());
        txtCodigo.setDisable(true);
        txtDescripcion.setText(orden.getDescripcion());
        txtCantidad.setText(String.valueOf(orden.getCantidadEnvios()));

        String tipoOrden = (orden instanceof EnvioDocumentos) ? TIPO_DOCUMENTOS : TIPO_PAQUETE;
        cmbTipoEnvio.setValue(tipoOrden);
        cmbTipoEnvio.setDisable(true);
        actualizarCamposPorTipoEnvio(tipoOrden);

        if (orden instanceof EnvioDocumentos doc) {
            txtKilometros.setText(String.valueOf(doc.getKilometro()));
            chkPrioridad.setSelected(doc.isPrioridad());
        } else if (orden instanceof EnvioPaquetes paq) {
            cmbTamano.setValue(paq.isTamaño() ? "Mediano" : "Pequeño");
            chkProteccion.setSelected(paq.isProteccion());
        }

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
        actualizarCamposPorTipoEnvio(null);
        cmbEstado.setValue("Pendiente");
        cmbEstado.setDisable(true);
        cmbRemitente.setValue(null);
        tablaOrdenes.getSelectionModel().clearSelection();
        btnGuardarOrden.setDisable(false);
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