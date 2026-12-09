module com.example.lentepro {
    requires javafx.controls;
    requires javafx.fxml;
    requires java.sql;

    opens com.example.lentepro to javafx.fxml;
    opens com.example.lentepro.controller to javafx.fxml;
    opens com.example.lentepro.model to javafx.base;

    exports com.example.lentepro;
    exports com.example.lentepro.connection;
    exports com.example.lentepro.controller;
    exports com.example.lentepro.dao;
    exports com.example.lentepro.model;
}