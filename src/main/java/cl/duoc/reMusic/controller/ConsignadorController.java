package cl.duoc.reMusic.controller;

import cl.duoc.reMusic.model.Consignador;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

public class ConsignadorController {

    @FXML private TextField txtRut;
    @FXML private TextField txtNombre;
    @FXML private TextField txtTelefono;

    private Consignador resultado;

    // Datos que llegan desde el controlador principal
    public void setConsignador(Consignador consignador) {
        if (consignador != null) {
            txtRut.setText(consignador.getRut());
            txtNombre.setText(consignador.getNombre());
            txtTelefono.setText(consignador.getTelefono());
        }
    }

    // Datos que vuelven al controlador principal
    public Consignador getResultado() {
        return resultado;
    }

    @FXML
    private void onAceptar() {
        try {
            resultado = new Consignador(txtRut.getText(), txtNombre.getText(), txtTelefono.getText());
            cerrar();
        } catch (IllegalArgumentException e) {
            new Alert(Alert.AlertType.WARNING, e.getMessage()).showAndWait();
        }
    }

    @FXML
    private void onCancelar() {
        resultado = null;
        cerrar();
    }

    private void cerrar() {
        ((Stage) txtRut.getScene().getWindow()).close();
    }
}