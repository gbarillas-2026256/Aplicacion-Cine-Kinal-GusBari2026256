package org.cinekinal.system.utils;

import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URI;
import java.util.concurrent.CompletableFuture;
import javafx.application.Platform;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;

/**
 * Carga asincrona de posters para tarjetas y paneles.
 *
 * Acepta URLs http(s) y rutas de recursos internos. Si la imagen remota
 * falla, usa un poster local de respaldo segun el titulo de la pelicula,
 * de modo que la cartelera siempre se vea completa incluso sin conexion.
 */
public final class PosterLoader {

    private static final String USER_AGENT =
            "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 Chrome/120.0 Safari/537.36";
    private static final double REQUESTED_WIDTH = 420;

    private PosterLoader() {
    }

    public static void load(ImageView view, String posterUrl, String movieTitle) {
        if (view == null) {
            return;
        }
        view.setImage(null);
        CompletableFuture.supplyAsync(() -> tryLoad(posterUrl, movieTitle))
                .thenAccept(image -> Platform.runLater(() -> {
                    if (image != null) {
                        view.setImage(image);
                    }
                }));
    }

    private static Image tryLoad(String posterUrl, String movieTitle) {
        Image remote = loadFromUrl(posterUrl);
        if (remote != null) {
            return remote;
        }
        return loadFromClasspath(fallbackFor(movieTitle));
    }

    private static Image loadFromUrl(String posterUrl) {
        if (posterUrl == null || posterUrl.isBlank()) {
            return null;
        }
        try {
            if (posterUrl.startsWith("http://") || posterUrl.startsWith("https://")) {
                HttpURLConnection connection = (HttpURLConnection) URI.create(posterUrl).toURL().openConnection();
                connection.setRequestProperty("User-Agent", USER_AGENT);
                connection.setConnectTimeout(4000);
                connection.setReadTimeout(6000);
                if (connection.getResponseCode() == 200) {
                    try (InputStream in = connection.getInputStream()) {
                        Image image = new Image(in, REQUESTED_WIDTH, 0, true, true);
                        return image.isError() ? null : image;
                    }
                }
            } else {
                return loadFromClasspath(posterUrl);
            }
        } catch (Exception ignored) {
            // La tarjeta conserva su fondo mientras no haya imagen.
        }
        return null;
    }

    private static Image loadFromClasspath(String resourcePath) {
        if (resourcePath == null || resourcePath.isBlank()) {
            return null;
        }
        try (InputStream in = PosterLoader.class.getResourceAsStream(resourcePath)) {
            if (in == null) {
                return null;
            }
            Image image = new Image(in, REQUESTED_WIDTH, 0, true, true);
            return image.isError() ? null : image;
        } catch (Exception ignored) {
            return null;
        }
    }

    /**
     * Poster local de respaldo para el catalogo inicial de Cine Kinal.
     */
    public static String fallbackFor(String movieTitle) {
        if (movieTitle == null) {
            return null;
        }
        String normalized = movieTitle.toLowerCase();
        if (normalized.contains("spider")) {
            return "/org/cinekinal/system/resources/imagenes/posters/spiderverse_large.jpg";
        }
        if (normalized.contains("evangelion")) {
            return "/org/cinekinal/system/resources/imagenes/posters/evangelion.png";
        }
        if (normalized.contains("interstellar")) {
            return "/org/cinekinal/system/resources/imagenes/posters/interstellar.jpg";
        }
        return null;
    }
}
