package org.cinekinal.system.controller;

import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.Button;

/**
 * Componente reutilizable: boton primario (naranja, accion principal).
 */
public class PrimaryButtonController implements Initializable {

    @FXML private Button button;

    @Override
    public void initialize(java.net.URL location, java.util.ResourceBundle resources) {
        button.getStyleClass().add("eva-button-primary");
    }
}