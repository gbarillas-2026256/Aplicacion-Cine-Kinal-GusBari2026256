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
    private static final double LARGE_WIDTH = 960;

    private PosterLoader() {
    }

    public static void load(ImageView view, String posterUrl, String movieTitle) {
        load(view, posterUrl, movieTitle, REQUESTED_WIDTH);
    }

    /**
     * Carga una imagen en alta resolucion para fondos, carruseles y
     * paneles grandes. Mantiene el mismo respaldo local que {@link #load}.
     */
    public static void loadLarge(ImageView view, String posterUrl, String movieTitle) {
        load(view, posterUrl, movieTitle, LARGE_WIDTH);
    }

    private static void load(ImageView view, String posterUrl, String movieTitle, double requestedWidth) {
        if (view == null) {
            return;
        }
        view.setImage(null);
        CompletableFuture.supplyAsync(() -> tryLoad(posterUrl, movieTitle, requestedWidth))
                .thenAccept(image -> Platform.runLater(() -> {
                    if (image != null) {
                        view.setImage(image);
                    }
                }));
    }

    private static Image tryLoad(String posterUrl, String movieTitle, double requestedWidth) {
        Image remote = loadFromUrl(posterUrl, requestedWidth);
        if (remote != null) {
            return remote;
        }
        return loadFromClasspath(fallbackFor(movieTitle), requestedWidth);
    }

    private static Image loadFromUrl(String posterUrl, double requestedWidth) {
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
                        Image image = new Image(in, requestedWidth, 0, true, true);
                        return image.isError() ? null : image;
                    }
                }
            } else {
                return loadFromClasspath(posterUrl, requestedWidth);
            }
        } catch (Exception ignored) {
            // La tarjeta conserva su fondo mientras no haya imagen.
        }
        return null;
    }

    private static Image loadFromClasspath(String resourcePath, double requestedWidth) {
        if (resourcePath == null || resourcePath.isBlank()) {
            return null;
        }
        try (InputStream in = PosterLoader.class.getResourceAsStream(resourcePath)) {
            if (in == null) {
                return null;
            }
            Image image = new Image(in, requestedWidth, 0, true, true);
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
