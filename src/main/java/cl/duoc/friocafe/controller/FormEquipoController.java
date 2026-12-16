package cl.duoc.friocafe.controller;

import cl.duoc.friocafe.exception.ValidacionNegocioException;
import cl.duoc.friocafe.model.*;
import cl.duoc.friocafe.persistence.EquipoRepository;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.stage.Stage;

import java.sql.SQLException;

public class FormEquipoController {

    @FXML private ComboBox<String> cmbTipo;
    @FXML private TextField txtCodigo;
    @FXML private TextField txtMarca;
    @FXML private TextField txtModelo;
    @FXML private TextField txtDias;
    @FXML private ComboBox<EstadoArriendo> cmbEstado;

    // Datos Cliente (C4 / RF1)
    @FXML private ComboBox<Cliente> cmbClienteExistente;
    @FXML private TextField txtRutCliente;
    @FXML private TextField txtNombreCliente;
    @FXML private TextField txtTelefonoCliente;

    // Datos Propios Congelador (RF6)
    @FXML private TextField txtLitros;
    @FXML private ComboBox<String> cmbPuerta;

    // Datos Propios Cafetera (RF6)
    @FXML private TextField txtBoquillas;
    @FXML private CheckBox chkMolinillo;

    private EquipoRepository repository;
    private EquipoArriendo equipoEdicion;
    private boolean guardadoExitoso = false;

    @FXML
    public void initialize() {
        cmbTipo.setItems(FXCollections.observableArrayList("Congelador", "Cafetera"));
        cmbEstado.setItems(FXCollections.observableArrayList(EstadoArriendo.values()));
        cmbPuerta.setItems(FXCollections.observableArrayList("VIDRIO", "SOLIDA"));

        // Habilitar solo campos del tipo elegido (RF6)
        cmbTipo.valueProperty().addListener((obs, oldVal, newVal) -> actualizarCamposPorTipo(newVal));

        // Autocompletar si elige cliente existente (RF1)
        cmbClienteExistente.valueProperty().addListener((obs, oldVal, cli) -> {
            if (cli != null) {
                txtRutCliente.setText(cli.getRut());
                txtNombreCliente.setText(cli.getNombre());
                txtTelefonoCliente.setText(cli.getTelefono());
            }
        });
    }

    public void inicializarDatos(EquipoRepository repository, EquipoArriendo equipo) {
        this.repository = repository;
        this.equipoEdicion = equipo;

        try {
            cmbClienteExistente.setItems(FXCollections.observableArrayList(repository.obtenerClientes()));
        } catch (SQLException ignored) {}

        if (equipo == null) {
            cmbTipo.setValue("Congelador");
            cmbEstado.setValue(EstadoArriendo.DISPONIBLE); // C6: inicia en el primer estado
            cmbEstado.setDisable(true);
            cmbPuerta.setValue("VIDRIO");
        } else {
            // Modo Edición (RF4)
            txtCodigo.setText(equipo.getCodigo());
            txtCodigo.setDisable(true); // C5 / RF4: no editable
            cmbTipo.setDisable(true);
            txtMarca.setText(equipo.getMarca());
            txtModelo.setText(equipo.getModelo());
            txtDias.setText(String.valueOf(equipo.getDiasArriendo()));
            cmbEstado.setValue(equipo.getEstado());

            txtRutCliente.setText(equipo.getCliente().getRut());
            txtNombreCliente.setText(equipo.getCliente().getNombre());
            txtTelefonoCliente.setText(equipo.getCliente().getTelefono());

            if (equipo instanceof CongeladorBebidas c) {
                cmbTipo.setValue("Congelador");
                txtLitros.setText(String.valueOf(c.getCapacidadLitros()));
                cmbPuerta.setValue(c.getTipoPuerta());
            } else if (equipo instanceof MaquinaCafe m) {
                cmbTipo.setValue("Cafetera");
                txtBoquillas.setText(String.valueOf(m.getCantidadBoquillas()));
                chkMolinillo.setSelected(m.isTieneMolinilloIntegrado());
            }
        }
        actualizarCamposPorTipo(cmbTipo.getValue());
    }

    private void actualizarCamposPorTipo(String tipo) {
        boolean esCongelador = "Congelador".equals(tipo);
        txtLitros.setDisable(!esCongelador);
        cmbPuerta.setDisable(!esCongelador);

        txtBoquillas.setDisable(esCongelador);
        chkMolinillo.setDisable(esCongelador);
    }

    @FXML
    private void onGuardar() {
        try {
            EquipoArriendo equipoValidado = construirYValidarEquipo();
            if (equipoEdicion == null) {
                repository.registrar(equipoValidado);
            } else {
                repository.actualizar(equipoValidado);
            }
            guardadoExitoso = true;
            cerrarVentana();
        } catch (ValidacionNegocioException | SQLException e) {
            Alert alert = new Alert(Alert.AlertType.ERROR, e.getMessage(), ButtonType.OK);
            alert.setTitle("Error de Validación");
            alert.setHeaderText(null);
            alert.showAndWait();
        }
    }

    private EquipoArriendo construirYValidarEquipo() throws ValidacionNegocioException {
        String tipo = cmbTipo.getValue();
        String codigo = txtCodigo.getText() == null ? "" : txtCodigo.getText().trim().toUpperCase();
        String marca = txtMarca.getText() == null ? "" : txtMarca.getText().trim();
        String modelo = txtModelo.getText() == null ? "" : txtModelo.getText().trim();

        // Validación formato código (C5)
        if (!codigo.matches("^(CON|CAF)-\\d{4}$")) {
            throw new ValidacionNegocioException("El código debe tener formato CON-1234 o CAF-1234.");
        }
        if ("Congelador".equals(tipo) && !codigo.startsWith("CON-")) {
            throw new ValidacionNegocioException("Un Congelador debe tener código iniciado en CON-.");
        }
        if ("Cafetera".equals(tipo) && !codigo.startsWith("CAF-")) {
            throw new ValidacionNegocioException("Una Cafetera debe tener código iniciado en CAF-.");
        }
        if (marca.isEmpty() || modelo.isEmpty()) {
            throw new ValidacionNegocioException("Marca y modelo son campos obligatorios.");
        }

        int dias;
        try {
            dias = Integer.parseInt(txtDias.getText().trim());
        } catch (NumberFormatException e) {
            throw new ValidacionNegocioException("Los días de arriendo deben ser un número entero.");
        }
        if (dias < 1 || dias > 365) {
            throw new ValidacionNegocioException("Los días de arriendo deben estar entre 1 y 365.");
        }

        // Validación Cliente (C4 / C7)
        String rut = txtRutCliente.getText() == null ? "" : txtRutCliente.getText().trim().toUpperCase();
        String nombreCli = txtNombreCliente.getText() == null ? "" : txtNombreCliente.getText().trim();
        String telCli = txtTelefonoCliente.getText() == null ? "" : txtTelefonoCliente.getText().trim();

        if (!rut.matches("^\\d{7,8}-[0-9K]$")) {
            throw new ValidacionNegocioException("El RUT del cliente debe tener formato 12345678-9 o 12345678-K.");
        }
        if (nombreCli.isEmpty()) {
            throw new ValidacionNegocioException("El nombre del cliente es obligatorio.");
        }
        if (!telCli.matches("^\\d{9}$")) {
            throw new ValidacionNegocioException("El teléfono del cliente debe tener exactamente 9 dígitos.");
        }

        Cliente cliente = new Cliente(rut, nombreCli, telCli);
        EstadoArriendo estado = cmbEstado.getValue();

        if ("Congelador".equals(tipo)) {
            int litros;
            try {
                litros = Integer.parseInt(txtLitros.getText().trim());
            } catch (NumberFormatException e) {
                throw new ValidacionNegocioException("La capacidad en litros debe ser un número entero.");
            }
            if (litros < 100 || litros > 1000) {
                throw new ValidacionNegocioException("La capacidad del congelador debe estar entre 100 y 1000 litros.");
            }
            if (cmbPuerta.getValue() == null) {
                throw new ValidacionNegocioException("Debe seleccionar el tipo de puerta.");
            }
            return new CongeladorBebidas(codigo, marca, modelo, dias, estado, cliente, litros, cmbPuerta.getValue());
        } else {
            int boquillas;
            try {
                boquillas = Integer.parseInt(txtBoquillas.getText().trim());
            } catch (NumberFormatException e) {
                throw new ValidacionNegocioException("La cantidad de boquillas debe ser un número entero.");
            }
            if (boquillas < 1 || boquillas > 4) {
                throw new ValidacionNegocioException("La cafetera debe tener entre 1 y 4 boquillas.");
            }
            return new MaquinaCafe(codigo, marca, modelo, dias, estado, cliente, boquillas, chkMolinillo.isSelected());
        }
    }

    @FXML
    private void onCancelar() {
        cerrarVentana();
    }

    private void cerrarVentana() {
        ((Stage) txtCodigo.getScene().getWindow()).close();
    }

    public boolean isGuardadoExitoso() {
        return guardadoExitoso;
    }
}