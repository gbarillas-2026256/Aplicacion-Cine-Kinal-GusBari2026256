package org.cinekinal.system.controller;

import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.text.Text;

/**
 * Componente reutilizable: tarjeta de pelicula para la cartelera.
 * Muestra poster, titulo y metadatos (genero, clasificacion, duracion).
 */
public class MovieCardController implements Initializable {

    @FXML private ImageView posterView;
    @FXML private Text titleText;
    @FXML private Text metaText;

    private String idPelicula;

    public void setData(String idPelicula, String titulo, String genero,
                        String clasificacion, int duracionMin, String posterPath) {
        this.idPelicula = idPelicula;
        titleText.setText(titulo);
        metaText.setText(String.format("%s - %s - %d min", genero, clasificacion, duracionMin));
        if (posterPath != null && !posterPath.isBlank()) {
            Image img = new Image(getClass().getResourceAsStream(posterPath));
            posterView.setImage(img);
        }
    }

    public String getIdPelicula() { return idPelicula; }

    @Override
    public void initialize(java.net.URL location, java.util.ResourceBundle resources) {
    }

    private java.util.function.Consumer<String> onCardClick;

    public void setOnCardClick(java.util.function.Consumer<String> handler) {
        this.onCardClick = handler;
    }
}