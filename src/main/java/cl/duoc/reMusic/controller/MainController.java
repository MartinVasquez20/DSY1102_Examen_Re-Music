package cl.duoc.reMusic.controller;

import cl.duoc.reMusic.repository.DiscoRepository;
import cl.duoc.reMusic.dao.PersistenciaException;
import cl.duoc.reMusic.model.BoxSet;
import cl.duoc.reMusic.model.CdEstandar;
import cl.duoc.reMusic.model.Consignador;
import cl.duoc.reMusic.model.Disco;
import cl.duoc.reMusic.model.EdicionEspecial;
import javafx.beans.property.SimpleObjectProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.transformation.FilteredList;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Modality;
import javafx.stage.Stage;
import javafx.scene.control.ButtonType;

import java.io.IOException;

import java.util.Locale;


public class MainController {
    private static final Locale LOCALE_CL = Locale.forLanguageTag("es-CL");

    private final DiscoRepository repo;

    @FXML private ComboBox<String> cmbTipo;
    @FXML private TextField txtCodigo;
    @FXML private TextField txtTitulo;
    @FXML private TextField txtArtista;
    @FXML private TextField txtAnio;
    @FXML private ComboBox<String> cmbCondicion;
    @FXML private ComboBox<String> cmbEstado;
    @FXML private TextField txtPistas;
    @FXML private CheckBox chkCaratula;
    @FXML private TextField txtCdsEdicion;
    @FXML private CheckBox chkLibreto;
    @FXML private TextField txtCdsBox;
    @FXML private CheckBox chkNumerado;
    @FXML private Button btnRegistrar;
    @FXML private Button btnCancelar;
    @FXML private Button btnEditar;
    @FXML private Button btnEliminar;
    @FXML private TextField txtBuscar;
    @FXML private ComboBox<String> cmbFiltroTipo;

    @FXML private TableView<Disco> tabla;
    @FXML private TableColumn<Disco, String> colCodigo;
    @FXML private TableColumn<Disco, String> colTipo;
    @FXML private TableColumn<Disco, String> colTitulo;
    @FXML private TableColumn<Disco, String> colArtista;
    @FXML private TableColumn<Disco, Integer> colAnio;
    @FXML private TableColumn<Disco, String> colCondicion;
    @FXML private TableColumn<Disco, String> colEstado;
    @FXML private TableColumn<Disco, String> colValor;

    @FXML private Label lblMensaje;

    private Disco enEdicion;
    @FXML private Label lblConsignador;
    private Consignador consignadorElegido;
    private static final String TODOS = "Todos";

    public MainController(DiscoRepository repo) {
        this.repo = repo;
        ;
    }

    @FXML
    private void initialize() {
        cmbTipo.setItems(FXCollections.observableArrayList(CdEstandar.TIPO, EdicionEspecial.TIPO, BoxSet.TIPO));
        cmbTipo.valueProperty().addListener((obs, anterior, actual) -> actualizarCamposPorTipo());
        cmbCondicion.setItems(FXCollections.observableArrayList(Disco.CONDICIONES));
        cmbEstado.setItems(FXCollections.observableArrayList(Disco.ESTADOS));

        colCodigo.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getCodigo()));
        colTipo.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getTipo()));
        colTitulo.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getTitulo()));
        colArtista.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getArtista()));
        colAnio.setCellValueFactory(c -> new SimpleObjectProperty<>(c.getValue().getAnioEdicion()));
        colCondicion.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getCondicion()));
        colEstado.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getEstado()));
        colValor.setCellValueFactory(c -> new SimpleStringProperty(formatearCosto(
                c.getValue().calcularPrecio(
                        repo.cantidadDeDiscos(c.getValue().getConsignador().getRut())))));
        tabla.setPlaceholder(new Label("No hay discos para mostrar"));

        configurarFiltros();
        btnEditar.disableProperty().bind(tabla.getSelectionModel().selectedItemProperty().isNull());
        btnEliminar.disableProperty().bind(tabla.getSelectionModel().selectedItemProperty().isNull());

        limpiarFormulario();
        cargarTabla();
    }

    private void configurarFiltros() {
        cmbFiltroTipo.setItems(FXCollections.observableArrayList(
                TODOS, CdEstandar.TIPO, EdicionEspecial.TIPO, BoxSet.TIPO));
        cmbFiltroTipo.setValue(TODOS);

        FilteredList<Disco> filtrados = new FilteredList<>(repo.getDiscos(), d -> true);
        Runnable aplicarFiltro = () -> {
            String texto = txtBuscar.getText() == null ? "" : txtBuscar.getText().trim().toLowerCase();
            String tipo = cmbFiltroTipo.getValue();
            filtrados.setPredicate(d -> {
                boolean coincideTipo = tipo == null || TODOS.equals(tipo) || d.getTipo().equals(tipo);
                boolean coincideTexto = texto.isEmpty() || d.getCodigo().toLowerCase().contains(texto) || d.getTitulo().toLowerCase().contains(texto) || d.getArtista().toLowerCase().contains(texto);
                return coincideTipo && coincideTexto;
            });
        };
        txtBuscar.textProperty().addListener((obs,
                                              anterior,
                                              actual) -> aplicarFiltro.run());
        cmbFiltroTipo.valueProperty().addListener((obs,
                                                   anterior,
                                                   actual) -> aplicarFiltro.run());
        tabla.setItems(filtrados);
    }

    @FXML
    private void onRegistrar() {
        Disco disco;
        try {
            disco = crearDesdeFormulario();
        } catch (IllegalArgumentException e) {
            mostrarError(e.getMessage());
            return;
        }
        try {
            repo.guardarConsignador(disco.getConsignador());
            boolean esNuevo = (enEdicion == null);
            if (esNuevo) {
                repo.registrar(disco);
            } else {
                repo.editar(disco);
            }
            tabla.refresh();
            limpiarFormulario();
            mostrarExito(describir(disco) + (esNuevo ? " registrado" : " actualizado") + " correctamente.");
        } catch (PersistenciaException e) {
            e.printStackTrace();
            mostrarError(e.getMessage());
        }
    }

    @FXML
    private void onEditar() {
        Disco seleccionada = tabla.getSelectionModel().getSelectedItem();
        if (seleccionada == null) {
            mostrarError("Seleccione un disco de la tabla para editar");
            return;
        }
        limpiarFormulario();
        enEdicion = seleccionada;
        cmbTipo.setValue(seleccionada.getTipo());
        cmbTipo.setDisable(true);
        txtCodigo.setText(seleccionada.getCodigo());
        txtCodigo.setDisable(true);
        txtTitulo.setText(seleccionada.getTitulo());
        txtArtista.setText(seleccionada.getArtista());
        txtAnio.setText(String.valueOf(seleccionada.getAnioEdicion()));
        cmbCondicion.setValue(seleccionada.getCondicion());
        cmbEstado.setValue(seleccionada.getEstado());
        mostrarConsignador(seleccionada.getConsignador());

        if (seleccionada instanceof CdEstandar cdEstandar) {
            txtPistas.setText(String.valueOf(cdEstandar.getCantidadPistas()));
            chkCaratula.setSelected(cdEstandar.isCaratulaOriginal());
        } else if (seleccionada instanceof EdicionEspecial edicionEspecial) {
            txtCdsEdicion.setText(String.valueOf(edicionEspecial.getCantidadCds()));
            chkLibreto.setSelected(edicionEspecial.isIncluyeLibreto());
        } else if (seleccionada instanceof BoxSet boxSet) {
            txtCdsBox.setText(String.valueOf(boxSet.getCantidadCds()));
            chkNumerado.setSelected(boxSet.isNumerado());
        }
        btnRegistrar.setText("Guardar cambios");
        btnCancelar.setDisable(false);
        txtTitulo.requestFocus();
        mostrarMensaje("Editando " + describir(seleccionada) + " Modifica los datos y presiona guardar cambios");
    }

    @FXML
    private void onCancelar() {
        limpiarFormulario();
        mostrarInfo("Edicion cancelada");
    }

    @FXML
    private void onEliminar() {
        Disco seleccionada = tabla.getSelectionModel().getSelectedItem();
        if (seleccionada == null) {
            mostrarError("Seleccione un disco de la tabla para eliminar");
            return;
        }
        try {
            repo.eliminar(seleccionada);
            if (enEdicion != null && enEdicion.getCodigo().equals(seleccionada.getCodigo())) {
                limpiarFormulario();
            }
            tabla.refresh();
            mostrarExito(describir(seleccionada) + " Eliminado correctamente");
        } catch (PersistenciaException e) {
            mostrarError(e.getMessage());
        }
    }

    private Disco crearDesdeFormulario() {
        String tipo = cmbTipo.getValue();
        if (tipo == null) {
            throw new IllegalArgumentException("Seleccione el tipo de disco");
        }
        String codigo = txtCodigo.getText();
        String titulo = txtTitulo.getText();
        String artista = txtArtista.getText();
        int anio = leerEntero(txtAnio, "El año de edición");
        String condicion = cmbCondicion.getValue();
        String estado = cmbEstado.getValue();
        if (consignadorElegido == null) {
            throw new IllegalArgumentException("Seleccione o registre el consignador del disco.");
        }
        Consignador consignador = consignadorElegido;

        if (tipo.equals(CdEstandar.TIPO)) {
            return new CdEstandar(codigo, titulo, artista, anio, condicion, estado, consignador,
                    leerEntero(txtPistas, "La cantidad de pistas"), chkCaratula.isSelected());
        }
        if (tipo.equals(EdicionEspecial.TIPO)) {
            return new EdicionEspecial(codigo, titulo, artista, anio, condicion, estado, consignador,
                    leerEntero(txtCdsEdicion, "La cantidad de CDs"), chkLibreto.isSelected());
        }
        if ((tipo.equals(BoxSet.TIPO))) {
            return new BoxSet(codigo, titulo, artista, anio, condicion, estado, consignador,
                    leerEntero(txtCdsBox, "La cantidad de CDs"), chkNumerado.isSelected());
        }
        throw new IllegalArgumentException("Tipo de disco desconocido: " + tipo);
    }

    private int leerEntero(TextField campo, String nombre) {
        String texto = campo.getText() == null ? "" : campo.getText().trim();
        if (texto.isEmpty()) {
            throw new IllegalArgumentException(nombre + " No puede estar vacio");
        }
        try {
            return Integer.parseInt(texto);
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(nombre + " Debe ser un numero entero");
        }
    }

    private void cargarTabla() {
        try {
            repo.cargar();
        } catch (PersistenciaException e) {
            mostrarError("Error al leer la informacion " + e.getMessage());
        }
    }

    private void actualizarCamposPorTipo() {
        String tipo = cmbTipo.getValue();
        boolean esCd = CdEstandar.TIPO.equals(tipo);
        boolean esEdicion = EdicionEspecial.TIPO.equals(tipo);
        boolean esBox = BoxSet.TIPO.equals(tipo);
        txtPistas.setDisable(!esCd);
        chkCaratula.setDisable(!esCd);
        txtCdsEdicion.setDisable(!esEdicion);
        chkLibreto.setDisable(!esEdicion);
        txtCdsBox.setDisable(!esBox);
        chkNumerado.setDisable(!esBox);
    }

    private void limpiarFormulario() {
        enEdicion = null;
        cmbTipo.setDisable(false);
        cmbTipo.setValue(null);
        txtCodigo.setDisable(false);
        txtCodigo.clear();
        txtTitulo.clear();
        txtArtista.clear();
        txtAnio.clear();
        cmbCondicion.setValue(null);
        cmbEstado.setValue(null);
        txtPistas.clear();
        chkCaratula.setSelected(false);
        txtCdsEdicion.clear();
        chkLibreto.setSelected(false);
        txtCdsBox.clear();
        chkNumerado.setSelected(false);
        mostrarConsignador(null);
        btnRegistrar.setText("Registrar");
        btnCancelar.setDisable(true);
        actualizarCamposPorTipo();
    }

    private String describir(Disco disco) {
        return disco.getTipo() + " " + disco.getCodigo() + " (" + disco.getTitulo() + ")";
    }

    private void mostrarMensaje(String mensaje) {
        lblMensaje.setText(mensaje);
    }

    private void mostrarInfo(String mensaje) {
        mostrarMensaje(mensaje);
    }

    private void mostrarExito(String mensaje) {
        mostrarMensaje(mensaje);
    }

    private void mostrarError(String mensaje) {
        new Alert(Alert.AlertType.WARNING, mensaje).showAndWait();
    }

    private String formatearCosto(double costo) {
        return String.format(LOCALE_CL, "$%,.0f", costo);
    }

    @FXML
    private void onElegirConsignador() {
        try {
            FXMLLoader loader = new FXMLLoader(
                    getClass().getResource("/cl/duoc/reMusic/view/consignador-view.fxml"));
            Parent raiz = loader.load();
            ConsignadorController ctrl = loader.getController();
            ctrl.setConsignador(consignadorElegido);

            Stage ventana = new Stage();
            ventana.initModality(Modality.APPLICATION_MODAL);
            ventana.initOwner(tabla.getScene().getWindow());
            ventana.setTitle("Consignador");
            ventana.setResizable(false);
            ventana.setScene(new Scene(raiz));
            ventana.showAndWait();

            Consignador resultado = ctrl.getResultado();
            if (resultado != null) {
                try {
                    Consignador existente = repo.buscarConsignador(resultado.getRut());
                    boolean datosDistintos = existente != null
                            && (!existente.getNombre().equals(resultado.getNombre())
                            || !existente.getTelefono().equals(resultado.getTelefono()));
                    if (datosDistintos) {
                        Alert confirmar = new Alert(Alert.AlertType.CONFIRMATION,
                                "El RUT " + resultado.getRut() + " ya está registrado a nombre de "
                                        + existente.getNombre() + ". ¿Desea actualizar sus datos?");
                        if (confirmar.showAndWait().filter(b -> b == ButtonType.OK).isEmpty()) {
                            return;
                        }
                    }
                } catch (PersistenciaException e) {
                    mostrarError(e.getMessage());
                    return;
                }
                mostrarConsignador(resultado);
            }
        } catch (IOException e) {
            mostrarError("No se pudo abrir la ventana del consignador.");
        }
    }

    private void mostrarConsignador(Consignador consignador) {
        consignadorElegido = consignador;
        lblConsignador.setText(consignador == null
                ? "Sin consignador"
                : consignador.getNombre() + " (" + consignador.getRut() + ")");
    }
}




