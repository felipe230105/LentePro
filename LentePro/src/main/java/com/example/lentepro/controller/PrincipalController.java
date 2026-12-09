package com.example.lentepro.controller;

import com.example.lentepro.HelloApplication;
import com.example.lentepro.dao.ArriendoDao;
import com.example.lentepro.dao.ClienteDao;
import com.example.lentepro.model.CalibrableMV;
import com.example.lentepro.model.CamaraMV;
import com.example.lentepro.model.ClienteMV;
import com.example.lentepro.model.EquipoMV;
import com.example.lentepro.model.FocoMV;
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
import java.text.NumberFormat;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;

public class PrincipalController {

    @FXML private TextField txtBuscar;
    @FXML private ComboBox<String> cmbFiltroTipo;
    @FXML private TableView<EquipoMV> tblEquipos;
    @FXML private TableColumn<EquipoMV, String> colId;
    @FXML private TableColumn<EquipoMV, String> colTipo;
    @FXML private TableColumn<EquipoMV, String> colEquipo;
    @FXML private TableColumn<EquipoMV, String> colDetalle;
    @FXML private TableColumn<EquipoMV, String> colCliente;
    @FXML private TableColumn<EquipoMV, String> colDias;
    @FXML private TableColumn<EquipoMV, String> colEstado;
    @FXML private TableColumn<EquipoMV, String> colCosto;
    @FXML private Label lblTotalEquipos;
    @FXML private Label lblSumaTotal;

    private final ArriendoDao arriendoDao = new ArriendoDao();
    private final ClienteDao clienteDao = new ClienteDao();
    private final ObservableList<EquipoMV> listaMaster = FXCollections.observableArrayList();
    private final Map<Integer, ClienteMV> mapaClientes = new HashMap<>();
    private FilteredList<EquipoMV> listaFiltrada;

    private final NumberFormat formatoPesos = NumberFormat.getCurrencyInstance(new Locale("es", "CL"));

    @FXML
    public void initialize() {
        configurarColumnas();
        configurarEstilosFila();
        cmbFiltroTipo.setItems(FXCollections.observableArrayList("Todos", "Cámara", "Foco"));
        cmbFiltroTipo.setValue("Todos");

        listaFiltrada = new FilteredList<>(listaMaster, p -> true);
        tblEquipos.setItems(listaFiltrada);

        txtBuscar.textProperty().addListener((obs, oldVal, newVal) -> aplicarFiltros());
        cmbFiltroTipo.valueProperty().addListener((obs, oldVal, newVal) -> aplicarFiltros());

        cargarDatos();
    }

    private void configurarColumnas() {
        colId.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getId()));

        colTipo.setCellValueFactory(data -> {
            if (data.getValue() instanceof CamaraMV) return new SimpleStringProperty("Cámara");
            if (data.getValue() instanceof FocoMV) return new SimpleStringProperty("Foco");
            return new SimpleStringProperty("-");
        });

        colEquipo.setCellValueFactory(data ->
                new SimpleStringProperty(data.getValue().getMarca() + " " + data.getValue().getModelo()));

        colDetalle.setCellValueFactory(data -> {
            EquipoMV eq = data.getValue();
            if (eq instanceof CamaraMV) {
                CamaraMV c = (CamaraMV) eq;
                return new SimpleStringProperty(c.getMegaPixeles() + " MP | Lente " + c.getTipo_lente());
            } else if (eq instanceof FocoMV) {
                FocoMV f = (FocoMV) eq;
                return new SimpleStringProperty(f.getPotenciaWatts() + " W | Luz " + f.getTipoLuz());
            }
            return new SimpleStringProperty("-");
        });

        colCliente.setCellValueFactory(data -> {
            int rut = data.getValue().getRut_cliente();
            ClienteMV cli = mapaClientes.get(rut);
            if (cli != null) {
                return new SimpleStringProperty(rut + "-" + cli.getDv() + " (" + cli.getNombre() + " " + cli.getApellidoPaterno() + ")");
            }
            return new SimpleStringProperty(String.valueOf(rut));
        });

        colDias.setCellValueFactory(data ->
                new SimpleStringProperty(data.getValue().getDiasArriendo() + " días"));

        colEstado.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getEstado()));

        colCosto.setCellValueFactory(data ->
                new SimpleStringProperty(formatoPesos.format(data.getValue().calcularCostoTotal())));
    }

    private void configurarEstilosFila() {
        tblEquipos.setRowFactory(tv -> new TableRow<EquipoMV>() {
            @Override
            protected void updateItem(EquipoMV item, boolean empty) {
                super.updateItem(item, empty);
                getStyleClass().removeAll("fila-reservado", "fila-en-uso", "fila-revision", "fila-devuelto");
                if (item != null && !empty && item.getEstado() != null) {
                    switch (item.getEstado()) {
                        case "Reservado":
                            getStyleClass().add("fila-reservado");
                            break;
                        case "En uso":
                            getStyleClass().add("fila-en-uso");
                            break;
                        case "En revisión":
                            getStyleClass().add("fila-revision");
                            break;
                        case "Devuelto":
                            getStyleClass().add("fila-devuelto");
                            break;
                    }
                }
            }
        });
    }

    public void cargarDatos() {
        mapaClientes.clear();
        for (ClienteMV c : clienteDao.listarTodos()) {
            mapaClientes.put(c.getRut(), c);
        }

        List<EquipoMV> equipos = arriendoDao.listarTodos();
        listaMaster.setAll(equipos);
        aplicarFiltros();
    }

    private void aplicarFiltros() {
        String texto = txtBuscar.getText() == null ? "" : txtBuscar.getText().trim().toLowerCase();
        String tipoSeleccionado = cmbFiltroTipo.getValue();

        listaFiltrada.setPredicate(equipo -> {
            boolean coincideTipo = true;
            if (tipoSeleccionado != null && !tipoSeleccionado.equals("Todos")) {
                if (tipoSeleccionado.equals("Cámara")) {
                    coincideTipo = equipo instanceof CamaraMV;
                } else if (tipoSeleccionado.equals("Foco")) {
                    coincideTipo = equipo instanceof FocoMV;
                }
            }

            boolean coincideTexto = true;
            if (!texto.isEmpty()) {
                String id = equipo.getId().toLowerCase();
                String rutStr = String.valueOf(equipo.getRut_cliente());
                ClienteMV cli = mapaClientes.get(equipo.getRut_cliente());
                String nombreCli = cli != null
                        ? (cli.getNombre() + " " + cli.getApellidoPaterno()).toLowerCase()
                        : "";
                coincideTexto = id.contains(texto) || rutStr.contains(texto) || nombreCli.contains(texto);
            }

            return coincideTipo && coincideTexto;
        });

        actualizarIndicadores();
    }

    private void actualizarIndicadores() {
        int cantidad = listaFiltrada.size();
        int suma = listaFiltrada.stream().mapToInt(EquipoMV::calcularCostoTotal).sum();
        lblTotalEquipos.setText("Equipos mostrados: " + cantidad);
        lblSumaTotal.setText("Total acumulado: " + formatoPesos.format(suma));
    }

    @FXML
    private void onNuevoArriendo() {
        abrirFormulario(null);
    }

    @FXML
    private void onEditarArriendo() {
        EquipoMV seleccionado = tblEquipos.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            mostrarAlerta(Alert.AlertType.WARNING, "Sin selección", "Selecciona un equipo de la tabla para editar.");
            return;
        }
        abrirFormulario(seleccionado);
    }

    @FXML
    private void onEliminarArriendo() {
        EquipoMV seleccionado = tblEquipos.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            mostrarAlerta(Alert.AlertType.WARNING, "Sin selección", "Selecciona un equipo de la tabla para eliminar.");
            return;
        }

        Alert confirmacion = new Alert(Alert.AlertType.CONFIRMATION);
        confirmacion.setTitle("Confirmar eliminación");
        confirmacion.setHeaderText("¿Eliminar el arriendo " + seleccionado.getId() + "?");
        confirmacion.setContentText("Equipo: " + seleccionado.getMarca() + " " + seleccionado.getModelo() + "\nEsta acción no se puede deshacer.");

        Optional<ButtonType> resultado = confirmacion.showAndWait();
        if (resultado.isPresent() && resultado.get() == ButtonType.OK) {
            arriendoDao.eliminar(seleccionado.getId());
            cargarDatos();
            mostrarAlerta(Alert.AlertType.INFORMATION, "Eliminado", "El registro fue eliminado correctamente.");
        }
    }

    @FXML
    private void onCalibrarSensor() {
        EquipoMV seleccionado = tblEquipos.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            mostrarAlerta(Alert.AlertType.WARNING, "Sin selección", "Selecciona una cámara de la tabla para calibrar su sensor.");
            return;
        }

        if (seleccionado instanceof CalibrableMV) {
            CalibrableMV calibrable = (CalibrableMV) seleccionado;
            String mensaje = calibrable.calibrarSensor();
            mostrarAlerta(Alert.AlertType.INFORMATION, "Calibración de Sensor (C3)", mensaje);
        } else {
            mostrarAlerta(Alert.AlertType.WARNING, "No aplicable", "El equipo seleccionado es un Foco y no implementa la interfaz Calibrable.");
        }
    }

    private void abrirFormulario(EquipoMV equipoEditar) {
        try {
            FXMLLoader loader = new FXMLLoader(HelloApplication.class.getResource("formulario-view.fxml"));
            Scene scene = new Scene(loader.load());
            scene.getStylesheets().add(HelloApplication.class.getResource("estilos.css").toExternalForm());

            FormularioController controller = loader.getController();
            controller.inicializarDatos(equipoEditar);

            Stage modal = new Stage();
            modal.setTitle(equipoEditar == null ? "Nuevo Arriendo - LentePro" : "Editar Arriendo " + equipoEditar.getId());
            modal.initModality(Modality.APPLICATION_MODAL);
            modal.initOwner(tblEquipos.getScene().getWindow());
            modal.setScene(scene);
            modal.setResizable(false);
            modal.showAndWait();

            if (controller.isGuardadoExitoso()) {
                cargarDatos();
            }
        } catch (IOException e) {
            e.printStackTrace();
            mostrarAlerta(Alert.AlertType.ERROR, "Error de vista", "No se pudo abrir el formulario: " + e.getMessage());
        }
    }

    private void mostrarAlerta(Alert.AlertType tipo, String titulo, String mensaje) {
        Alert alert = new Alert(tipo);
        alert.setTitle(titulo);
        alert.setHeaderText(null);
        alert.setContentText(mensaje);
        alert.showAndWait();
    }
}