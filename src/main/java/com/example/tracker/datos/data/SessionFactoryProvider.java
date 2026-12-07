package com.example.tracker.datos.data;

import org.hibernate.SessionFactory;
import org.hibernate.cfg.Configuration;

import java.io.FileReader;
import java.io.IOException;
import java.util.Properties;

/**
 * Crea y guarda la única {@link SessionFactory} de Hibernate: lee hibernate.cfg.xml y toma la
 * URL de la base de datos de la propiedad {@code db.url} de {@code app.properties}.
 */
public class SessionFactoryProvider {

    private static final String archivoConfiguracion = "app.properties";

    private static final SessionFactory SESSION_FACTORY = new Configuration()
            .configure()
            .setProperty("hibernate.connection.url", leerUrl())
            .buildSessionFactory();

    private SessionFactoryProvider() {
    }

    /**
     * @return la única SessionFactory de la aplicación
     */
    public static SessionFactory getSessionFactory() {
        return SESSION_FACTORY;
    }

    private static String leerUrl() {
        Properties propiedades = new Properties();

        try (var lector = new FileReader(archivoConfiguracion)) {
            propiedades.load(lector);
        } catch (IOException e) {
            throw new RuntimeException("No se pudo cargar el fichero de configuración " + archivoConfiguracion, e);
        }

        String url = propiedades.getProperty("db.url");
        if (url == null || url.isBlank()) {
            throw new RuntimeException("Falta la propiedad 'db.url' en " + archivoConfiguracion);
        }
        return url;
    }
}
