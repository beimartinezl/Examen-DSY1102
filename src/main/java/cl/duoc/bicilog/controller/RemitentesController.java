package cl.duoc.bicilog.controller;

import cl.duoc.bicilog.dao.PersistenciaException;
import cl.duoc.bicilog.model.Remitente;
import cl.duoc.bicilog.repository.RemitenteRepository;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;

import java.util.List;

public class RemitentesController {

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

    @FXML private TextField txtBuscarRemitente;

    @FXML private TableView<Remitente> tablaRemitentes;
    @FXML private TableColumn<Remitente, String> colCodRemitente;
    @FXML private TableColumn<Remitente, String> colNombre;
    @FXML private TableColumn<Remitente, String> colApellido;
    @FXML private TableColumn<Remitente, String> colTelefono;
    @FXML private TableColumn<Remitente, String> colCorreo;
    @FXML private TableColumn<Remitente, String> colDireccion;

    private final RemitenteRepository remitenteRepository = new RemitenteRepository();
    private final ObservableList<Remitente> remitentesObs = FXCollections.observableArrayList();

    @FXML
    public void initialize() {
        configurarColumnas();
        configurarEventos();
        cargarRemitentes();
    }

    private void configurarColumnas() {
        colCodRemitente.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getCodigoRemitente()));
        colNombre.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getNombre()));
        colApellido.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getApellido()));
        colTelefono.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getTelefono()));
        colCorreo.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getCorreo()));
        colDireccion.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getDireccion()));
        tablaRemitentes.setItems(remitentesObs);
    }

    private void configurarEventos() {
        txtBuscarRemitente.textProperty().addListener((obs, anterior, actual) -> buscarRemitente());
        btnGuardarRemitente.setOnAction(e -> guardarRemitente());
        btnEditarRemitente.setOnAction(e -> editarRemitente());
        btnEliminarRemitente.setOnAction(e -> eliminarRemitente());
        btnLimpiarRemitente.setOnAction(e -> limpiarFormulario());

        tablaRemitentes.getSelectionModel().selectedItemProperty().addListener((obs, oldSel, newSel) -> {
            if (newSel != null) {
                cargarEnFormulario(newSel);
            }
        });
    }

    private void cargarRemitentes() {
        try {
            List<Remitente> lista = remitenteRepository.obtenerTodos();
            remitentesObs.setAll(lista);
            buscarRemitente();
        } catch (PersistenciaException e) {
            mostrarError("Error al cargar remitentes", e.getMessage());
        }
    }

    private void buscarRemitente() {
        String texto = txtBuscarRemitente.getText() != null
                ? txtBuscarRemitente.getText().trim().toLowerCase()
                : "";
        ObservableList<Remitente> filtrados = FXCollections.observableArrayList();
        for (Remitente r : remitentesObs) {
            String codigo = r.getCodigoRemitente() != null ? r.getCodigoRemitente().toLowerCase() : "";
            String nombre = r.getNombre() != null ? r.getNombre().toLowerCase() : "";
            if (codigo.contains(texto) || nombre.contains(texto)) {
                filtrados.add(r);
            }
        }
        tablaRemitentes.setItems(filtrados);
    }

    private void guardarRemitente() {
        try {
            Remitente remitente = construirDesdeFormulario();
            remitenteRepository.guardar(remitente);
            cargarRemitentes();
            limpiarFormulario();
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
            Remitente remitente = construirDesdeFormulario();
            remitenteRepository.actualizar(remitente);
            cargarRemitentes();
            limpiarFormulario();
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
            limpiarFormulario();
            mostrarInfo("Remitente eliminado", "Se eliminó el remitente " + codigo);
        } catch (PersistenciaException e) {
            mostrarError("Error al eliminar remitente", e.getMessage());
        }
    }

    private Remitente construirDesdeFormulario() {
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

    private void cargarEnFormulario(Remitente r) {
        txtCodigoRemitente.setText(r.getCodigoRemitente());
        txtNombre.setText(r.getNombre());
        txtApellido.setText(r.getApellido());
        txtTelefono.setText(r.getTelefono());
        txtCorreo.setText(r.getCorreo());
        txtDireccion.setText(r.getDireccion());
    }

    private void limpiarFormulario() {
        txtCodigoRemitente.clear();
        txtNombre.clear();
        txtApellido.clear();
        txtTelefono.clear();
        txtCorreo.clear();
        txtDireccion.clear();
        tablaRemitentes.getSelectionModel().clearSelection();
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