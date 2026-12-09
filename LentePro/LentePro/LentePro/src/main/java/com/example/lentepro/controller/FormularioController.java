package com.example.lentepro.controller;

import com.example.lentepro.dao.ArriendoDao;
import com.example.lentepro.dao.ClienteDao;
import com.example.lentepro.model.CamaraMV;
import com.example.lentepro.model.ClienteMV;
import com.example.lentepro.model.EquipoMV;
import com.example.lentepro.model.FocoMV;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

import java.text.NumberFormat;
import java.util.Locale;

public class FormularioController {

    private static final int MAX_CAMARAS_ACTIVAS = 5;
    private static final int MAX_FOCOS_ACTIVOS = 8;

    @FXML private TextField txtRut;
    @FXML private TextField txtDv;
    @FXML private TextField txtNombre;
    @FXML private TextField txtApPaterno;
    @FXML private TextField txtApMaterno;
    @FXML private TextField txtFono;

    @FXML private TextField txtId;
    @FXML private ComboBox<String> cmbTipo;
    @FXML private TextField txtMarca;
    @FXML private TextField txtModelo;
    @FXML private TextField txtDias;
    @FXML private ComboBox<String> cmbEstado;

    @FXML private VBox boxCamara;
    @FXML private TextField txtMegapixeles;
    @FXML private ComboBox<String> cmbTipoLente;

    @FXML private VBox boxFoco;
    @FXML private TextField txtWatts;
    @FXML private ComboBox<String> cmbTipoLuz;

    @FXML private Label lblCostoEstimado;

    private final ArriendoDao arriendoDao = new ArriendoDao();
    private final ClienteDao clienteDao = new ClienteDao();
    private boolean modoEdicion = false;
    private boolean guardadoExitoso = false;

    private final NumberFormat formatoPesos = NumberFormat.getCurrencyInstance(new Locale("es", "CL"));

    @FXML
    public void initialize() {
        cmbTipo.setItems(FXCollections.observableArrayList("Cámara", "Foco"));
        cmbEstado.setItems(FXCollections.observableArrayList("Reservado", "En uso", "En revisión", "Devuelto"));
        cmbTipoLente.setItems(FXCollections.observableArrayList("Angular", "Retrato", "Teleobjetivo"));
        cmbTipoLuz.setItems(FXCollections.observableArrayList("Cálida", "Fría", "RGB"));

        cmbTipo.setValue("Cámara");
        cmbEstado.setValue("Reservado");
        cmbEstado.setDisable(true);
        cmbTipoLente.setValue("Angular");
        cmbTipoLuz.setValue("Cálida");

        actualizarCamposPorTipo();

        cmbTipo.valueProperty().addListener((obs, oldV, newV) -> {
            actualizarCamposPorTipo();
            recalcularCostoEnVivo();
        });
        txtDias.textProperty().addListener((obs, oldV, newV) -> recalcularCostoEnVivo());
        cmbTipoLente.valueProperty().addListener((obs, oldV, newV) -> recalcularCostoEnVivo());
        cmbTipoLuz.valueProperty().addListener((obs, oldV, newV) -> recalcularCostoEnVivo());
    }

    public void inicializarDatos(EquipoMV equipo) {
        if (equipo != null) {
            modoEdicion = true;
            txtId.setText(equipo.getId());
            txtId.setDisable(true);
            cmbTipo.setDisable(true);

            txtMarca.setText(equipo.getMarca());
            txtModelo.setText(equipo.getModelo());
            txtDias.setText(String.valueOf(equipo.getDiasArriendo()));
            cmbEstado.setValue(equipo.getEstado());
            cmbEstado.setDisable(false);

            if (equipo instanceof CamaraMV) {
                CamaraMV c = (CamaraMV) equipo;
                cmbTipo.setValue("Cámara");
                txtMegapixeles.setText(String.valueOf(c.getMegaPixeles()));
                cmbTipoLente.setValue(c.getTipo_lente());
            } else if (equipo instanceof FocoMV) {
                FocoMV f = (FocoMV) equipo;
                cmbTipo.setValue("Foco");
                txtWatts.setText(String.valueOf(f.getPotenciaWatts()));
                cmbTipoLuz.setValue(f.getTipoLuz());
            }

            ClienteMV cli = clienteDao.buscarPorRut(equipo.getRut_cliente());
            if (cli != null) {
                txtRut.setText(String.valueOf(cli.getRut()));
                txtDv.setText(cli.getDv());
                txtNombre.setText(cli.getNombre());
                txtApPaterno.setText(cli.getApellidoPaterno());
                txtApMaterno.setText(cli.getApellidoMaterno() != null ? cli.getApellidoMaterno() : "");
                txtFono.setText(String.valueOf(cli.getFono()));
            }
            actualizarCamposPorTipo();
            recalcularCostoEnVivo();
        }
    }

    private void actualizarCamposPorTipo() {
        boolean esCamara = "Cámara".equals(cmbTipo.getValue());
        boxCamara.setDisable(!esCamara);
        boxCamara.setVisible(esCamara);
        boxCamara.setManaged(esCamara);

        boxFoco.setDisable(esCamara);
        boxFoco.setVisible(!esCamara);
        boxFoco.setManaged(!esCamara);
    }

    private void recalcularCostoEnVivo() {
        try {
            int dias = Integer.parseInt(txtDias.getText().trim());
            if (dias < 1 || dias > 30) {
                lblCostoEstimado.setText("Costo estimado: $0");
                return;
            }
            int total;
            if ("Cámara".equals(cmbTipo.getValue())) {
                total = dias * 20000;
                if ("Teleobjetivo".equals(cmbTipoLente.getValue())) total += 5000;
            } else {
                total = dias * 10000;
                if ("RGB".equals(cmbTipoLuz.getValue())) total += 3000;
            }
            lblCostoEstimado.setText("Costo estimado: " + formatoPesos.format(total));
        } catch (NumberFormatException e) {
            lblCostoEstimado.setText("Costo estimado: $0");
        }
    }

    @FXML
    private void onBuscarCliente() {
        try {
            String rutTexto = txtRut.getText().trim();
            if (rutTexto.isEmpty()) {
                mostrarAlerta(Alert.AlertType.WARNING, "RUT vacío", "Ingresa el número de RUT (sin puntos ni dígito verificador) para buscar.");
                return;
            }
            int rut = Integer.parseInt(rutTexto);
            ClienteMV cli = clienteDao.buscarPorRut(rut);
            if (cli != null) {
                txtDv.setText(cli.getDv());
                txtNombre.setText(cli.getNombre());
                txtApPaterno.setText(cli.getApellidoPaterno());
                txtApMaterno.setText(cli.getApellidoMaterno() != null ? cli.getApellidoMaterno() : "");
                txtFono.setText(String.valueOf(cli.getFono()));
                mostrarAlerta(Alert.AlertType.INFORMATION, "Cliente encontrado", "Datos cargados para " + cli.getNombre() + " " + cli.getApellidoPaterno() + ".");
            } else {
                mostrarAlerta(Alert.AlertType.INFORMATION, "Cliente nuevo", "No existe un cliente con ese RUT. Completa sus datos para registrarlo junto con el arriendo.");
            }
        } catch (NumberFormatException e) {
            mostrarAlerta(Alert.AlertType.ERROR, "RUT inválido", "El RUT debe contener solo números (sin puntos ni guión).");
        }
    }

    @FXML
    private void onGuardar() {
        try {
            int rut = parsearEntero(txtRut.getText(), "El RUT del cliente debe ser numérico.");
            if (rut <= 0) {
                throw new IllegalArgumentException("El RUT del cliente debe ser mayor a 0.");
            }
            String dv = txtDv.getText() == null ? "" : txtDv.getText().trim().toUpperCase();
            int fono = parsearEntero(txtFono.getText(), "El teléfono debe contener solo números.");
            if (String.valueOf(fono).length() != 9) {
                throw new IllegalArgumentException("El teléfono debe tener exactamente 9 dígitos (ej: 912345678).");
            }

            ClienteMV cliente = new ClienteMV(
                    txtNombre.getText().trim(),
                    txtApPaterno.getText().trim(),
                    txtApMaterno.getText().trim(),
                    dv,
                    rut,
                    fono
            );

            String idEquipo = txtId.getText() == null ? "" : txtId.getText().trim().toUpperCase();
            if (!modoEdicion && arriendoDao.buscarPorId(idEquipo) != null) {
                throw new IllegalArgumentException("Ya existe un equipo registrado con el código " + idEquipo + ".");
            }

            int dias = parsearEntero(txtDias.getText(), "Los días de arriendo deben ser un número entero (1 a 30).");
            String marca = txtMarca.getText().trim();
            String modelo = txtModelo.getText().trim();
            String estado = cmbEstado.getValue();

            EquipoMV equipo;
            if ("Cámara".equals(cmbTipo.getValue())) {
                int mp = parsearEntero(txtMegapixeles.getText(), "Los megapíxeles deben ser un número entero (12 a 100).");
                String lente = cmbTipoLente.getValue();
                equipo = new CamaraMV(idEquipo, marca, modelo, estado, dias, rut, mp, lente);
            } else {
                int watts = parsearEntero(txtWatts.getText(), "La potencia en watts debe ser un número entero (50 a 1000).");
                String luz = cmbTipoLuz.getValue();
                equipo = new FocoMV(idEquipo, marca, modelo, estado, dias, rut, watts, luz);
            }

            validarCapacidadPorTipoR3(equipo, idEquipo, estado);

            clienteDao.guardarOActualizar(cliente);
            if (modoEdicion) {
                arriendoDao.actualizar(equipo);
            } else {
                arriendoDao.insertar(equipo);
            }

            guardadoExitoso = true;
            cerrarVentana();

        } catch (IllegalArgumentException | IllegalStateException e) {
            mostrarAlerta(Alert.AlertType.ERROR, "Validación de datos", e.getMessage());
        } catch (Exception e) {
            e.printStackTrace();
            mostrarAlerta(Alert.AlertType.ERROR, "Error de base de datos", "No se pudo guardar el registro: " + e.getMessage());
        }
    }

    private void validarCapacidadPorTipoR3(EquipoMV equipo, String idEquipo, String estado) {
        if ("Devuelto".equalsIgnoreCase(estado)) {
            return;
        }

        long activosMismoTipo = arriendoDao.listarTodos().stream()
                .filter(e -> !e.getId().equalsIgnoreCase(idEquipo))
                .filter(e -> !"Devuelto".equalsIgnoreCase(e.getEstado()))
                .filter(e -> (equipo instanceof CamaraMV && e instanceof CamaraMV)
                        || (equipo instanceof FocoMV && e instanceof FocoMV))
                .count();

        if (equipo instanceof CamaraMV && activosMismoTipo >= MAX_CAMARAS_ACTIVAS) {
            throw new IllegalStateException("Regla R3: Capacidad máxima alcanzada (máximo " + MAX_CAMARAS_ACTIVAS + " cámaras activas sin devolver).");
        }
        if (equipo instanceof FocoMV && activosMismoTipo >= MAX_FOCOS_ACTIVOS) {
            throw new IllegalStateException("Regla R3: Capacidad máxima alcanzada (máximo " + MAX_FOCOS_ACTIVOS + " focos activos sin devolver).");
        }
    }

    @FXML
    private void onCancelar() {
        cerrarVentana();
    }

    private int parsearEntero(String texto, String mensajeError) {
        if (texto == null || texto.trim().isEmpty()) {
            throw new IllegalArgumentException(mensajeError);
        }
        try {
            return Integer.parseInt(texto.trim());
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(mensajeError);
        }
    }

    public boolean isGuardadoExitoso() {
        return guardadoExitoso;
    }

    private void cerrarVentana() {
        Stage stage = (Stage) txtId.getScene().getWindow();
        stage.close();
    }

    private void mostrarAlerta(Alert.AlertType tipo, String titulo, String mensaje) {
        Alert alert = new Alert(tipo);
        alert.setTitle(titulo);
        alert.setHeaderText(null);
        alert.setContentText(mensaje);
        alert.showAndWait();
    }
}