package com.example.tracker.presentacion.controllers;

import com.example.tracker.common.AppContext;
import com.example.tracker.datos.modelo.Contacto;
import com.example.tracker.negocio.ServicioContacto;
import com.example.tracker.negocio.ServicioEmpresa;
import javafx.event.ActionEvent;
import javafx.fxml.Initializable;
import javafx.scene.control.Alert;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

import java.net.URL;
import java.time.LocalDate;
import java.util.ResourceBundle;

/**
 * Formulario modal de alta de contactos. Si en el {@link AppContext} hay una
 * "empresaContacto", el alta sale con esa empresa elegida.
 */
public class FormularioContactoController implements Initializable {

    private final ServicioContacto servicioContacto;
    private final ServicioEmpresa servicioEmpresa;

    /**
     * @param servicioContacto servicio de contactos
     * @param servicioEmpresa  servicio de empresas
     */
    public FormularioContactoController(ServicioContacto servicioContacto, ServicioEmpresa servicioEmpresa) {
        this.servicioContacto = servicioContacto;
        this.servicioEmpresa = servicioEmpresa;
    }

    //region FXML
    @javafx.fxml.FXML
    private TextField txtNombre;
    @javafx.fxml.FXML
    private TextField txtPuesto;
    @javafx.fxml.FXML
    private ComboBox<String> comboEmpresa;
    @javafx.fxml.FXML
    private TextField txtEmail;
    @javafx.fxml.FXML
    private TextField txtTelefono;
    @javafx.fxml.FXML
    private DatePicker dateFecha;
    @javafx.fxml.FXML
    private TextArea txtNotas;
    //endregion FXML

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        comboEmpresa.getItems().addAll(servicioEmpresa.listarNombresEmpresas());
        dateFecha.setValue(LocalDate.now());

        if (AppContext.getInstance().getDatos().containsKey("empresaContacto")) {
            comboEmpresa.setValue((String) AppContext.getInstance().get("empresaContacto"));
        }
    }

    /**
     * Guarda los datos del formulario y cierra la ventana. Si algún dato no es válido,
     * muestra el error y deja la ventana abierta.
     *
     * @param actionEvent evento del botón
     */
    @javafx.fxml.FXML
    public void guardar(ActionEvent actionEvent) {
        Contacto contacto = new Contacto();

        contacto.setNombre(txtNombre.getText());
        contacto.setPuesto(txtPuesto.getText());
        contacto.setEmpresaActual(servicioEmpresa.buscarEmpresaPorNombre(comboEmpresa.getValue()));
        contacto.setEmail(txtEmail.getText());
        contacto.setTelefono(txtTelefono.getText());
        contacto.setFechaContacto(dateFecha.getValue());
        contacto.setNotas(txtNotas.getText());

        try {
            servicioContacto.guardarContacto(contacto);
            cerrar();
        } catch (RuntimeException e) {
            Alert alerta = new Alert(Alert.AlertType.ERROR);
            alerta.setTitle("Datos no válidos");
            alerta.setHeaderText(null);
            alerta.setContentText(e.getMessage());
            alerta.showAndWait();
        }
    }

    /**
     * Cierra el formulario sin guardar.
     *
     * @param actionEvent evento del botón
     */
    @javafx.fxml.FXML
    public void cancelar(ActionEvent actionEvent) {
        cerrar();
    }

    private void cerrar() {
        Stage ventana = (Stage) txtNombre.getScene().getWindow();
        ventana.close();
    }
}
