package cl.duoc.friocafe.controller;

import cl.duoc.friocafe.exception.ValidacionNegocioException;
import cl.duoc.friocafe.model.*;
import cl.duoc.friocafe.persistence.EquipoDAOImpl;
import cl.duoc.friocafe.persistence.EquipoRepository;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.stage.Modality;
import javafx.stage.Stage;

import java.io.IOException;
import java.sql.SQLException;
import java.text.NumberFormat;
import java.util.Locale;

public class MainController {

    @FXML private TextField txtBuscar;
    @FXML private ComboBox<String> cmbFiltroTipo;
    @FXML private TableView<EquipoArriendo> tablaEquipos;
    @FXML private TableColumn<EquipoArriendo, String> colCodigo;
    @FXML private TableColumn<EquipoArriendo, String> colTipo;
    @FXML private TableColumn<EquipoArriendo, String> colEquipo;
    @FXML private TableColumn<EquipoArriendo, String> colCliente;
    @FXML private TableColumn<EquipoArriendo, String> colEstado;
    @FXML private TableColumn<EquipoArriendo, String> colCosto;
    @FXML private Label lblTotalRegistros;
    @FXML private Label lblSumaValores;

    private final EquipoRepository repository = new EquipoRepository(new EquipoDAOImpl());
    private final ObservableList<EquipoArriendo> listaObservable = FXCollections.observableArrayList();
    private FilteredList<EquipoArriendo> listaFiltrada;
    private final NumberFormat formatoMoneda = NumberFormat.getCurrencyInstance(Locale.of("es", "CL"));

    @FXML
    public void initialize() {
        configurarColumnas();
        configurarFiltros();
        cargarDatosDesdeBD();
    }

    private void configurarColumnas() {
        colCodigo.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getCodigo()));
        colTipo.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getTipoNombre()));
        colEquipo.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getMarca() + " " + d.getValue().getModelo()));
        colCliente.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getCliente().toString()));
        colEstado.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getEstado().toString()));
        colCosto.setCellValueFactory(d -> new SimpleStringProperty(formatoMoneda.format(d.getValue().calcularCostoArriendo())));

        // Estilo visual por estado en filas (Requisito I2)
        tablaEquipos.setRowFactory(tv -> new TableRow<>() {
            @Override
            protected void updateItem(EquipoArriendo item, boolean empty) {
                super.updateItem(item, empty);
                getStyleClass().removeAll("estado-disponible", "estado-arrendado", "estado-mantencion", "estado-devuelto");
                if (item != null && !empty) {
                    switch (item.getEstado()) {
                        case DISPONIBLE -> getStyleClass().add("estado-disponible");
                        case ARRENDADO -> getStyleClass().add("estado-arrendado");
                        case EN_MANTENCION -> getStyleClass().add("estado-mantencion");
                        case DEVUELTO -> getStyleClass().add("estado-devuelto");
                    }
                }
            }
        });
    }

    private void configurarFiltros() {
        cmbFiltroTipo.setItems(FXCollections.observableArrayList("Todos", "Congelador", "Cafetera"));
        cmbFiltroTipo.setValue("Todos");

        listaFiltrada = new FilteredList<>(listaObservable, p -> true);
        tablaEquipos.setItems(listaFiltrada);

        // Búsqueda dinámica en tiempo real (RF3 + I3)
        txtBuscar.textProperty().addListener((obs, oldVal, newVal) -> aplicarFiltros());
        cmbFiltroTipo.valueProperty().addListener((obs, oldVal, newVal) -> aplicarFiltros());
    }

    private void aplicarFiltros() {
        String texto = txtBuscar.getText() == null ? "" : txtBuscar.getText().trim().toLowerCase();
        String tipoSeleccionado = cmbFiltroTipo.getValue();

        listaFiltrada.setPredicate(eq -> {
            boolean coincideTipo = "Todos".equals(tipoSeleccionado) || eq.getTipoNombre().equals(tipoSeleccionado);
            boolean coincideTexto = texto.isEmpty()
                    || eq.getCodigo().toLowerCase().contains(texto)
                    || eq.getCliente().getNombre().toLowerCase().contains(texto)
                    || eq.getCliente().getRut().toLowerCase().contains(texto);
            return coincideTipo && coincideTexto;
        });
        actualizarIndicadores();
    }

    private void cargarDatosDesdeBD() {
        try {
            listaObservable.setAll(repository.obtenerTodos());
            actualizarIndicadores();
        } catch (SQLException e) {
            mostrarAlerta(Alert.AlertType.ERROR, "Error de Base de Datos", "No se pudieron cargar los datos: " + e.getMessage());
        }
    }

    private void actualizarIndicadores() {
        lblTotalRegistros.setText("Equipos mostrados: " + listaFiltrada.size());
        double suma = listaFiltrada.stream().mapToDouble(EquipoArriendo::calcularCostoArriendo).sum();
        lblSumaValores.setText("Total Arriendos: " + formatoMoneda.format(suma));
    }

    @FXML
    private void onNuevoEquipo() {
        abrirFormulario(null);
    }

    @FXML
    private void onEditarEquipo() {
        EquipoArriendo seleccionado = tablaEquipos.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            mostrarAlerta(Alert.AlertType.WARNING, "Selección requerida", "Selecciona un equipo de la tabla para editar.");
            return;
        }
        abrirFormulario(seleccionado);
    }

    @FXML
    private void onEliminarEquipo() {
        EquipoArriendo seleccionado = tablaEquipos.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            mostrarAlerta(Alert.AlertType.WARNING, "Selección requerida", "Selecciona un equipo de la tabla para eliminar.");
            return;
        }

        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION,
                "¿Seguro que deseas eliminar el equipo " + seleccionado.getCodigo() + "?",
                ButtonType.YES, ButtonType.NO);
        confirm.setTitle("Confirmar eliminación");
        confirm.showAndWait().ifPresent(resp -> {
            if (resp == ButtonType.YES) {
                try {
                    repository.eliminar(seleccionado.getCodigo());
                    cargarDatosDesdeBD();
                } catch (SQLException | ValidacionNegocioException e) {
                    mostrarAlerta(Alert.AlertType.ERROR, "Error al eliminar", e.getMessage());
                }
            }
        });
    }

    private void abrirFormulario(EquipoArriendo equipoEditar) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/cl/duoc/friocafe/view/form_equipo.fxml"));
            Stage modal = new Stage();
            Scene scene = new Scene(loader.load());
            scene.getStylesheets().addAll(tablaEquipos.getScene().getStylesheets());

            FormEquipoController controller = loader.getController();
            controller.inicializarDatos(repository, equipoEditar);

            modal.setTitle(equipoEditar == null ? "Registrar Nuevo Equipo" : "Editar Equipo " + equipoEditar.getCodigo());
            modal.initModality(Modality.APPLICATION_MODAL);
            modal.setScene(scene);
            modal.showAndWait();

            if (controller.isGuardadoExitoso()) {
                cargarDatosDesdeBD();
            }
        } catch (IOException e) {
            mostrarAlerta(Alert.AlertType.ERROR, "Error de Vista", "No se pudo abrir el formulario: " + e.getMessage());
        }
    }

    private void mostrarAlerta(Alert.AlertType tipo, String titulo, String mensaje) {
        Alert alert = new Alert(tipo, mensaje, ButtonType.OK);
        alert.setTitle(titulo);
        alert.setHeaderText(null);
        alert.showAndWait();
    }
}