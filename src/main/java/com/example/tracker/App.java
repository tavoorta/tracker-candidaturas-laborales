package com.example.tracker;
import com.example.tracker.datos.DAO.ActividadDAO;
import com.example.tracker.datos.DAO.ContactoDAO;
import com.example.tracker.datos.DAO.EmpresaDAO;
import com.example.tracker.datos.DAO.EntrevistaDAO;
import com.example.tracker.datos.DAO.NotaDAO;
import com.example.tracker.datos.DAO.OfertaDAO;
import com.example.tracker.datos.data.ImportadorCsv;
import com.example.tracker.datos.data.SessionFactoryProvider;
import com.example.tracker.negocio.ServicioActividad;
import com.example.tracker.negocio.ServicioContacto;
import com.example.tracker.negocio.ServicioEmpresa;
import com.example.tracker.negocio.ServicioEntrevista;
import com.example.tracker.negocio.ServicioNota;
import com.example.tracker.negocio.ServicioOferta;
import javafx.application.Application;
import javafx.stage.Stage;
import org.hibernate.SessionFactory;

/**
 * Arranque de la aplicación: crea la conexión de Hibernate y crea las tablas,
 * los DAO y los servicios, carga los datos iniciales y abre el inicio de sesión.
 */
public class App extends Application {

    @Override
    public void start(Stage stage) {

        SessionFactory sessionFactory = SessionFactoryProvider.getSessionFactory();

        OfertaDAO ofertaDAO = new OfertaDAO(sessionFactory);
        EmpresaDAO empresaDAO = new EmpresaDAO(sessionFactory);
        EntrevistaDAO entrevistaDAO = new EntrevistaDAO(sessionFactory);
        NotaDAO notaDAO = new NotaDAO(sessionFactory);
        ActividadDAO actividadDAO = new ActividadDAO(sessionFactory);
        ContactoDAO contactoDAO = new ContactoDAO(sessionFactory);
        new ImportadorCsv(empresaDAO, ofertaDAO, notaDAO, contactoDAO, sessionFactory)
                .importar("empresas.csv", "candidaturas.csv", "contactos.csv");

        SceneNavigator.setStage(stage);
        ServicioActividad servicioActividad = new ServicioActividad(actividadDAO, sessionFactory);
        ServicioOferta servicioOferta = new ServicioOferta(ofertaDAO, entrevistaDAO, notaDAO, sessionFactory, servicioActividad);
        SceneNavigator.setServicioActividad(servicioActividad);
        SceneNavigator.setServicioOferta(servicioOferta);
        ServicioContacto servicioContacto = new ServicioContacto(contactoDAO, empresaDAO, sessionFactory, servicioActividad);
        SceneNavigator.setServicioContacto(servicioContacto);
        SceneNavigator.setServicioEmpresa(new ServicioEmpresa(empresaDAO, servicioOferta, servicioContacto, sessionFactory));
        SceneNavigator.setServicioEntrevista(new ServicioEntrevista(entrevistaDAO, ofertaDAO, sessionFactory));
        SceneNavigator.setServicioNota(new ServicioNota(notaDAO, ofertaDAO, sessionFactory));

        SceneNavigator.navigateToInjection("login-view.fxml", "MentorIA - Iniciar sesión");
        stage.show();
    }

}
