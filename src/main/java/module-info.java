module tracker.ofertas.laborales {
    requires javafx.controls;
    requires javafx.fxml;
    requires static lombok;
    requires java.sql;
    requires org.xerial.sqlitejdbc;
    requires org.hibernate.orm.core;
    requires org.hibernate.orm.community.dialects;
    requires jakarta.persistence;
    requires java.naming;

    opens com.example.tracker.datos.modelo to org.hibernate.orm.core;
    opens com.example.tracker to javafx.fxml;
    exports com.example.tracker;
    exports com.example.tracker.presentacion.controllers;
    opens com.example.tracker.presentacion.controllers to javafx.fxml;

}