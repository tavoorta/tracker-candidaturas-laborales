package com.example.tracker.presentacion.celdas;

import com.example.tracker.datos.modelo.Contacto;
import javafx.scene.control.TableCell;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;

/**
 * Celda de la columna de icono de la tarjeta "Contactos": cada contacto lleva el icono de persona.
 */
public class CeldaContacto extends TableCell<Contacto, Contacto> {

    private final ImageView icono;

    /** Crea la celda con el icono de contacto. */
    public CeldaContacto() {
        icono = new ImageView(new Image(getClass().getResourceAsStream("/images/icon-actividad-contacto.png")));
        icono.setFitWidth(20.0);
        icono.setFitHeight(20.0);
    }

    @Override
    protected void updateItem(Contacto contacto, boolean empty) {
        super.updateItem(contacto, empty);
        if (empty || contacto == null) {
            setGraphic(null);
            return;
        }
        setGraphic(icono);
    }
}
