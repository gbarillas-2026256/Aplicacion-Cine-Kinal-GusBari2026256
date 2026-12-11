package org.cinekinal.system.controller;

import java.net.URL;
import java.util.ResourceBundle;
import java.util.function.Consumer;
import javafx.animation.ScaleTransition;
import javafx.beans.binding.Bindings;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.Label;
import javafx.scene.image.ImageView;
import javafx.scene.layout.VBox;
import javafx.scene.shape.Rectangle;
import javafx.util.Duration;
import org.cinekinal.system.utils.PosterLoader;

/**
 * Componente reutilizable: tarjeta de pelicula para la cartelera.
 * Muestra poster, titulo, clasificacion y metadatos (genero, duracion).
 */
public class MovieCardController implements Initializable {

    @FXML private VBox cardRoot;
    @FXML private ImageView posterView;
    @FXML private Label titleText;
    @FXML private Label metaText;
    @FXML private Label ratingBadge;

    private String idPelicula;
    private Consumer<String> onCardClick;

    public void setData(String idPelicula, String titulo, String genero,
                        String clasificacion, int duracionMin, String posterPath) {
        this.idPelicula = idPelicula;
        titleText.setText(titulo);
        metaText.setText(String.format("%s · %d min",
                genero != null && !genero.isBlank() ? genero : "Cine", duracionMin));
        ratingBadge.setText(clasificacion != null && !clasificacion.isBlank() ? clasificacion : "N/D");
        PosterLoader.load(posterView, posterPath, titulo);
    }

    public String getIdPelicula() {
        return idPelicula;
    }

    public void setOnCardClick(Consumer<String> handler) {
        this.onCardClick = handler;
    }

    public void setSelected(boolean selected) {
        if (cardRoot == null) {
            return;
        }
        if (selected) {
            if (!cardRoot.getStyleClass().contains("movie-card-selected")) {
                cardRoot.getStyleClass().add("movie-card-selected");
            }
        } else {
            cardRoot.getStyleClass().remove("movie-card-selected");
        }
    }

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        if (posterView != null) {
            Rectangle clip = new Rectangle();
            clip.setArcWidth(16);
            clip.setArcHeight(16);
            clip.widthProperty().bind(Bindings.createDoubleBinding(
                    () -> posterView.getLayoutBounds().getWidth(), posterView.layoutBoundsProperty()));
            clip.heightProperty().bind(Bindings.createDoubleBinding(
                    () -> posterView.getLayoutBounds().getHeight(), posterView.layoutBoundsProperty()));
            posterView.setClip(clip);
        }

        if (cardRoot != null) {
            cardRoot.setOnMouseClicked(event -> {
                if (onCardClick != null && idPelicula != null) {
                    onCardClick.accept(idPelicula);
                }
            });
            cardRoot.setOnMouseEntered(event -> animateScale(1.035));
            cardRoot.setOnMouseExited(event -> animateScale(1.0));
        }
    }

    private void animateScale(double target) {
        ScaleTransition transition = new ScaleTransition(Duration.millis(130), cardRoot);
        transition.setToX(target);
        transition.setToY(target);
        transition.play();
    }
}
