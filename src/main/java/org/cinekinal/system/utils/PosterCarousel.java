package org.cinekinal.system.utils;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import java.util.concurrent.CompletableFuture;
import javafx.animation.FadeTransition;
import javafx.animation.Interpolator;
import javafx.animation.KeyFrame;
import javafx.animation.SequentialTransition;
import javafx.animation.Timeline;
import javafx.application.Platform;
import javafx.geometry.Pos;
import javafx.scene.image.ImageView;
import javafx.scene.layout.StackPane;
import javafx.util.Duration;
import org.cinekinal.system.model.Showtime;
import org.cinekinal.system.repository.ShowtimeRepository;

/**
 * Carrusel automatico de posters de la cartelera vigente.
 *
 * <p>Se usa tanto en el Login como en el Registro. La consulta se ejecuta
 * en segundo plano y el carrusel se detiene de forma segura cuando su panel
 * sale de la escena o cuando el controlador lo solicita.</p>
 */
public final class PosterCarousel {

    private static final Duration SLIDE_INTERVAL = Duration.seconds(5);
    private static final Duration FADE_OUT = Duration.millis(650);
    private static final Duration FADE_IN = Duration.millis(850);

    private final StackPane carouselPane;
    private final List<ImageView> slides = new ArrayList<>();

    private int currentSlide = 0;
    private Timeline carouselTimeline;
    private SequentialTransition activeTransition;
    private boolean active;
    private boolean sceneListenerAttached;

    public PosterCarousel(StackPane carouselPane) {
        this.carouselPane = carouselPane;
    }

    /**
     * Inicia la carga de la cartelera y el ciclo automatico del carrusel.
     */
    public void start() {
        if (carouselPane == null) {
            return;
        }

        stop();
        active = true;
        attachSceneLifecycle();

        carouselPane.setMouseTransparent(true);
        carouselPane.getChildren().clear();
        slides.clear();
        currentSlide = 0;

        CompletableFuture.supplyAsync(() -> {
            try {
                return new ShowtimeRepository().getBillboardFresh();
            } catch (RuntimeException e) {
                System.out.println("Aviso al cargar el carrusel de acceso: " + e.getMessage());
                return List.<Showtime>of();
            }
        }).thenAccept(billboard -> Platform.runLater(() -> buildCarousel(billboard)));
    }

    /**
     * Detiene el carrusel y descarta cualquier carga que aun este en curso.
     */
    public void stop() {
        active = false;
        stopAnimation();
    }

    private void attachSceneLifecycle() {
        if (sceneListenerAttached) {
            return;
        }
        sceneListenerAttached = true;
        carouselPane.sceneProperty().addListener((observable, oldScene, newScene) -> {
            if (newScene == null) {
                stop();
            }
        });
    }

    private void buildCarousel(List<Showtime> billboard) {
        if (!active || carouselPane == null) {
            return;
        }

        carouselPane.getChildren().clear();
        slides.clear();

        if (billboard == null || billboard.isEmpty()) {
            // Sin cartelera vigente: se usan los posters locales del catalogo
            // para que el panel visual nunca quede vacio.
            addSlide(null, "Spider-Man: Across the Spider-Verse");
            addSlide(null, "Interstellar");
            addSlide(null, "Evangelion: 3.0+1.0 Thrice Upon a Time");
        } else {
            Set<String> seen = new LinkedHashSet<>();
            for (Showtime showtime : billboard) {
                String key = showtime.getMovieId() != null && !showtime.getMovieId().isBlank()
                        ? showtime.getMovieId()
                        : (showtime.getMovieTitle() != null ? showtime.getMovieTitle() : showtime.getPosterUrl());
                if (key == null || !seen.add(key)) {
                    continue;
                }
                addSlide(showtime.getPosterUrl(), showtime.getMovieTitle());
            }
        }

        if (slides.isEmpty()) {
            return;
        }

        slides.forEach(slide -> slide.setOpacity(0));
        slides.get(0).setOpacity(1);
        currentSlide = 0;
        startCarousel();
    }

    private void addSlide(String posterUrl, String movieTitle) {
        ImageView slide = createSlide();
        PosterLoader.loadLarge(slide, posterUrl, movieTitle);
        slides.add(slide);
        carouselPane.getChildren().add(slide);
    }

    private ImageView createSlide() {
        ImageView slide = new ImageView();
        slide.setPreserveRatio(false);
        slide.setSmooth(true);
        slide.setMouseTransparent(true);
        slide.fitWidthProperty().bind(carouselPane.widthProperty());
        slide.fitHeightProperty().bind(carouselPane.heightProperty());
        StackPane.setAlignment(slide, Pos.CENTER);
        return slide;
    }

    private void startCarousel() {
        stopAnimation();
        if (slides.size() <= 1) {
            return;
        }
        carouselTimeline = new Timeline(new KeyFrame(SLIDE_INTERVAL, event -> showNextSlide()));
        carouselTimeline.setCycleCount(Timeline.INDEFINITE);
        carouselTimeline.play();
    }

    private void showNextSlide() {
        if (!active || slides.size() <= 1) {
            return;
        }

        ImageView current = slides.get(currentSlide);
        int nextIndex = (currentSlide + 1) % slides.size();
        ImageView next = slides.get(nextIndex);

        FadeTransition fadeOut = new FadeTransition(FADE_OUT, current);
        fadeOut.setFromValue(current.getOpacity());
        fadeOut.setToValue(0);
        fadeOut.setInterpolator(Interpolator.EASE_BOTH);

        FadeTransition fadeIn = new FadeTransition(FADE_IN, next);
        fadeIn.setFromValue(0);
        fadeIn.setToValue(1);
        fadeIn.setInterpolator(Interpolator.EASE_BOTH);

        activeTransition = new SequentialTransition(fadeOut, fadeIn);
        activeTransition.setOnFinished(event -> currentSlide = nextIndex);
        activeTransition.play();
    }

    private void stopAnimation() {
        if (carouselTimeline != null) {
            carouselTimeline.stop();
            carouselTimeline = null;
        }
        if (activeTransition != null) {
            activeTransition.stop();
            activeTransition = null;
        }
    }
}
