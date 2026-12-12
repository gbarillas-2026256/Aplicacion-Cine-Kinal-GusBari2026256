package org.cinekinal.system.controller;

import java.net.URL;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.ResourceBundle;
import java.util.Set;
import java.util.concurrent.CompletableFuture;
import javafx.animation.FadeTransition;
import javafx.animation.Interpolator;
import javafx.animation.KeyFrame;
import javafx.animation.SequentialTransition;
import javafx.animation.Timeline;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.image.ImageView;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.StackPane;
import javafx.util.Duration;
import org.cinekinal.system.model.Customer;
import org.cinekinal.system.model.Employee;
import org.cinekinal.system.model.Showtime;
import org.cinekinal.system.repository.ShowtimeRepository;
import org.cinekinal.system.service.CustomerService;
import org.cinekinal.system.service.EmployeeService;
import org.cinekinal.system.utils.AlertInformation;
import org.cinekinal.system.utils.PosterLoader;
import org.cinekinal.system.utils.Session;
import org.cinekinal.system.utils.ViewFactory;

public class LoginController implements Initializable {

    private static final Duration SLIDE_INTERVAL = Duration.seconds(5);
    private static final Duration FADE_OUT = Duration.millis(650);
    private static final Duration FADE_IN = Duration.millis(850);

    @FXML
    private TextField txtUser;
    @FXML
    private PasswordField pwdPassword;
    @FXML
    private StackPane loginVisual;
    @FXML
    private StackPane carouselPane;

    private final AlertInformation alertInfo = new AlertInformation();
    private final EmployeeService employeeService = new EmployeeService();
    private final CustomerService customerService = new CustomerService();

    private final List<ImageView> slides = new ArrayList<>();
    private int currentSlide = 0;
    private Timeline carouselTimeline;
    private SequentialTransition activeTransition;

    @Override
    public void initialize(URL url, ResourceBundle rb) {
        setupCarousel();
        Platform.runLater(this::attachCarouselLifecycle);
    }

    /**
     * Prepara el carrusel con los posters de la cartelera vigente. La
     * consulta se ejecuta en segundo plano y se reconstruye cada vez que se
     * abre el login, de modo que una pelicula nueva aparece automaticamente
     * sin tocar el codigo.
     */
    private void setupCarousel() {
        if (carouselPane == null) {
            return;
        }
        carouselPane.setMouseTransparent(true);
        carouselPane.getChildren().clear();
        slides.clear();
        currentSlide = 0;

        CompletableFuture.supplyAsync(() -> {
            try {
                return new ShowtimeRepository().getBillboardFresh();
            } catch (RuntimeException e) {
                System.out.println("Aviso al cargar el carrusel del login: " + e.getMessage());
                return List.<Showtime>of();
            }
        }).thenAccept(billboard -> Platform.runLater(() -> buildCarousel(billboard)));
    }

    private void buildCarousel(List<Showtime> billboard) {
        if (carouselPane == null || billboard == null || billboard.isEmpty()) {
            return;
        }
        carouselPane.getChildren().clear();
        slides.clear();

        Set<String> seen = new LinkedHashSet<>();
        for (Showtime showtime : billboard) {
            String key = showtime.getMovieId() != null && !showtime.getMovieId().isBlank()
                    ? showtime.getMovieId()
                    : (showtime.getMovieTitle() != null ? showtime.getMovieTitle() : showtime.getPosterUrl());
            if (key == null || !seen.add(key)) {
                continue;
            }
            ImageView slide = createSlide();
            PosterLoader.loadLarge(slide, showtime.getPosterUrl(), showtime.getMovieTitle());
            slides.add(slide);
            carouselPane.getChildren().add(slide);
        }

        if (slides.isEmpty()) {
            return;
        }
        slides.forEach(slide -> slide.setOpacity(0));
        slides.get(0).setOpacity(1);
        currentSlide = 0;
        startCarousel();
    }

    private ImageView createSlide() {
        ImageView slide = new ImageView();
        slide.setPreserveRatio(true);
        slide.setSmooth(true);
        slide.setMouseTransparent(true);
        slide.fitWidthProperty().bind(carouselPane.widthProperty());
        slide.fitHeightProperty().bind(carouselPane.heightProperty());
        return slide;
    }

    private void startCarousel() {
        stopCarousel();
        if (slides.size() <= 1) {
            return;
        }
        carouselTimeline = new Timeline(new KeyFrame(SLIDE_INTERVAL, event -> showNextSlide()));
        carouselTimeline.setCycleCount(Timeline.INDEFINITE);
        carouselTimeline.play();
    }

    private void showNextSlide() {
        if (slides.size() <= 1) {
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

    private void attachCarouselLifecycle() {
        if (loginVisual == null) {
            return;
        }
        loginVisual.sceneProperty().addListener((observable, oldScene, newScene) -> {
            if (newScene == null) {
                stopCarousel();
            }
        });
    }

    private void stopCarousel() {
        if (carouselTimeline != null) {
            carouselTimeline.stop();
            carouselTimeline = null;
        }
        if (activeTransition != null) {
            activeTransition.stop();
            activeTransition = null;
        }
    }

    @FXML
    public void onLogin(MouseEvent event) {
        String username = txtUser.getText().trim();
        String password = pwdPassword.getText().trim();

        if (username.isEmpty() || password.isEmpty()) {
            alertInfo.viewAlert("WARNING", "CAMPOS INCOMPLETOS",
                    "FALTAN DATOS",
                    "Ingresa tu usuario y tu contraseña.");
            return;
        }

        // 1. Try to authenticate as Employee first
        Employee employee = employeeService.login(username, password);
        if (employee != null) {
            stopCarousel();
            Session.loginAsEmployee(employee);
            new ViewFactory().viewMainMenu();
            return;
        }

        // 2. Try to authenticate as Customer
        Customer customer = customerService.login(username, password);
        if (customer != null) {
            stopCarousel();
            Session.loginAsCustomer(customer);
            new ViewFactory().viewMainMenu();
            return;
        }

        // 3. Invalid credentials
        alertInfo.viewAlert("WARNING", "ERROR DE ACCESO",
                "CREDENCIALES INCORRECTAS",
                "El usuario o la contraseña no son correctos.");
    }

    @FXML
    public void onRegister(MouseEvent event) {
        stopCarousel();
        new ViewFactory().viewRegister();
    }
}
