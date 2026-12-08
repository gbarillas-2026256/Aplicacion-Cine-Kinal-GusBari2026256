package org.cinekinal.system.controller;

import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.Button;
import javafx.scene.text.Text;

/**
 * Componente reutilizable: asiento de sala.
 * Estados: libre, ocupado, seleccionado (controlados por CSS styleClass).
 */
public class SeatButtonController extends Button implements Initializable {

    @FXML private Text labelText;

    private String idAsiento;
    private boolean ocupado;

    public void setData(String idAsiento, String fila, int numero, boolean ocupado) {
        this.idAsiento = idAsiento;
        this.ocupado = ocupado;
        setText(fila + numero);
        labelText.setText(fila + numero);
        setDisable(ocupado);
        if (ocupado) {
            getStyleClass().remove("eva-seat-libre");
            getStyleClass().add("eva-seat-ocupado");
        } else {
            getStyleClass().remove("eva-seat-ocupado");
            getStyleClass().add("eva-seat-libre");
        }
    }

    public String getIdAsiento() { return idAsiento; }
    public boolean isOcupado() { return ocupado; }

    public void setSeleccionado(boolean seleccionado) {
        if (ocupado) return;
        if (seleccionado) {
            getStyleClass().remove("eva-seat-libre");
            getStyleClass().add("eva-seat-seleccionado");
        } else {
            getStyleClass().remove("eva-seat-seleccionado");
            getStyleClass().add("eva-seat-libre");
        }
    }

    @Override
    public void initialize(java.net.URL location, java.util.ResourceBundle resources) {
    }

    public void toggle() {
        if (ocupado) return;
        boolean seleccionado = getStyleClass().contains("eva-seat-seleccionado");
        setSeleccionado(!seleccionado);
    }
}