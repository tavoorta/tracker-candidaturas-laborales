package com.example.tracker;

import com.example.tracker.common.AppContext;
import com.example.tracker.presentacion.controllers.CandidaturasController;
import com.example.tracker.presentacion.controllers.DashboardController;
import com.example.tracker.presentacion.controllers.DetalleOfertaController;
import com.example.tracker.presentacion.controllers.EmpresasController;
import com.example.tracker.presentacion.controllers.FormularioContactoController;
import com.example.tracker.presentacion.controllers.FormularioEmpresaController;
import com.example.tracker.presentacion.controllers.FormularioEntrevistaController;
import com.example.tracker.presentacion.controllers.FormularioOfertaController;
import com.example.tracker.presentacion.controllers.LoginController;
import com.example.tracker.presentacion.controllers.ShellController;
import com.example.tracker.negocio.ServicioActividad;
import com.example.tracker.negocio.ServicioContacto;
import com.example.tracker.negocio.ServicioEmpresa;
import com.example.tracker.negocio.ServicioEntrevista;
import com.example.tracker.negocio.ServicioNota;
import com.example.tracker.negocio.ServicioOferta;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.layout.StackPane;
import javafx.stage.Modality;
import javafx.stage.Stage;

import java.io.IOException;

/** Navegación entre vistas: carga cada FXML y crea su controlador con el servicio que necesita. */
public class SceneNavigator {

    private static Stage stage;
    private static StackPane contenido;

    private static ServicioOferta servicioOferta;
    private static ServicioEmpresa servicioEmpresa;
    private static ServicioEntrevista servicioEntrevista;
    private static ServicioNota servicioNota;
    private static ServicioActividad servicioActividad;
    private static ServicioContacto servicioContacto;

    /**
     * @param stage ventana principal de la aplicación
     */
    public static void setStage(Stage stage) {
        SceneNavigator.stage = stage;
    }

    /**
     * @param contenido zona central del shell donde se cargan las vistas
     */
    public static void setContenido(StackPane contenido) {
        SceneNavigator.contenido = contenido;
    }

    /**
     * @param servicioOferta servicio de candidaturas
     */
    public static void setServicioOferta(ServicioOferta servicioOferta) {
        SceneNavigator.servicioOferta = servicioOferta;
    }

    /**
     * @param servicioEmpresa servicio de empresas
     */
    public static void setServicioEmpresa(ServicioEmpresa servicioEmpresa) {
        SceneNavigator.servicioEmpresa = servicioEmpresa;
    }

    /**
     * @param servicioEntrevista servicio de entrevistas
     */
    public static void setServicioEntrevista(ServicioEntrevista servicioEntrevista) {
        SceneNavigator.servicioEntrevista = servicioEntrevista;
    }

    /**
     * @param servicioNota servicio de notas
     */
    public static void setServicioNota(ServicioNota servicioNota) {
        SceneNavigator.servicioNota = servicioNota;
    }

    /**
     * @param servicioActividad servicio de actividad reciente
     */
    public static void setServicioActividad(ServicioActividad servicioActividad) {
        SceneNavigator.servicioActividad = servicioActividad;
    }

    /**
     * @param servicioContacto servicio de contactos
     */
    public static void setServicioContacto(ServicioContacto servicioContacto) {
        SceneNavigator.servicioContacto = servicioContacto;
    }

    /**
     * Cambia la vista principal de la ventana.
     *
     * @param fxml  nombre del archivo FXML
     * @param title título de la ventana
     */
    public static void navigateToInjection(String fxml, String title) {

        FXMLLoader fxmlLoader = crearLoader(fxml);

        try {
            stage.setTitle(title);
            if (stage.getScene() == null) {
                stage.setScene(new Scene(fxmlLoader.load(), 1200, 720));
            } else {
                stage.getScene().setRoot(fxmlLoader.load());
            }
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    /**
     * Carga una vista en la zona central del shell.
     *
     * @param fxml nombre del archivo FXML
     */
    public static void navigateToContenido(String fxml) {

        FXMLLoader fxmlLoader = crearLoader(fxml);

        try {
            contenido.getChildren().clear();
            contenido.getChildren().add(fxmlLoader.load());
            AppContext.getInstance().put("vistaActual", fxml);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    /**
     * Abre la vista en una ventana modal y espera a que se cierre.
     *
     * @param fxml  nombre del archivo FXML
     * @param title título de la ventana
     */
    public static void abrirModal(String fxml, String title) {

        FXMLLoader fxmlLoader = crearLoader(fxml);

        try {
            Stage modal = new Stage();
            modal.initOwner(stage);
            modal.initModality(Modality.APPLICATION_MODAL);
            modal.setTitle(title);
            modal.setScene(new Scene(fxmlLoader.load()));
            modal.showAndWait();
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    /** Crea el FXMLLoader de la vista con un controllerFactory que crea cada controlador con su servicio. */
    private static FXMLLoader crearLoader(String fxml) {

        FXMLLoader fxmlLoader = new FXMLLoader(App.class.getResource("/views/" + fxml));

        fxmlLoader.setControllerFactory(type -> {
            return switch (fxml) {
                case "login-view.fxml" -> new LoginController();
                case "shell-view.fxml" -> new ShellController();
                case "dashboard-view.fxml" -> new DashboardController(servicioOferta, servicioEntrevista, servicioActividad);
                case "candidaturas-view.fxml" -> new CandidaturasController(servicioOferta);
                case "formulario-oferta-view.fxml" -> new FormularioOfertaController(servicioOferta, servicioEmpresa);
                case "detalle-oferta-view.fxml" -> new DetalleOfertaController(servicioEntrevista, servicioNota, servicioContacto);
                case "formulario-entrevista-view.fxml" -> new FormularioEntrevistaController(servicioEntrevista);
                case "empresas-view.fxml" -> new EmpresasController(servicioEmpresa);
                case "formulario-empresa-view.fxml" -> new FormularioEmpresaController(servicioEmpresa);
                case "formulario-contacto-view.fxml" -> new FormularioContactoController(servicioContacto, servicioEmpresa);
                default -> throw new IllegalArgumentException("Error con fxml: " + fxml);
            };
        });
        return fxmlLoader;
    }
}
