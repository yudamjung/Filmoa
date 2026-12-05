package com.filmoa.tmdb;

import javax.imageio.ImageIO;
import javax.swing.SwingUtilities;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.io.InputStream;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.file.Path;
import java.time.Duration;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.function.Consumer;
import java.util.regex.Pattern;

public final class PosterLoader {

    private static final String IMAGE_BASE = "https://image.tmdb.org/t/p/w342";
    private static final int LOCAL_MAX_WIDTH = 684;
    private static final Pattern TMDB_PATH = Pattern.compile("^/[A-Za-z0-9_-]+\\.(jpg|jpeg|png)$");

    private static final PosterLoader INSTANCE = new PosterLoader();

    private final HttpClient http = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(5))
            .followRedirects(HttpClient.Redirect.NORMAL)
            .build();
    private final ExecutorService executor = Executors.newFixedThreadPool(4, r -> {
        Thread thread = new Thread(r, "poster-loader");
        thread.setDaemon(true);
        return thread;
    });
    private final Map<String, BufferedImage> cache = new ConcurrentHashMap<>();

    private PosterLoader() {
    }

    public static PosterLoader get() {
        return INSTANCE;
    }

    public static boolean isTmdbPath(String posterPath) {
        return posterPath != null && TMDB_PATH.matcher(posterPath).matches();
    }

    /** '파일 직접 고르기'로 넣은 포스터. 이 컴퓨터의 파일 경로(절대 경로)로 저장된다. */
    public static boolean isLocalFile(String posterPath) {
        return posterPath != null && !isTmdbPath(posterPath) && Path.of(posterPath).isAbsolute();
    }

    public BufferedImage cached(String posterPath) {
        return posterPath == null ? null : cache.get(posterPath);
    }

    public void load(String posterPath, Consumer<BufferedImage> onLoaded, Runnable onFailed) {
        if (!isTmdbPath(posterPath) && !isLocalFile(posterPath)) {
            return;
        }
        BufferedImage hit = cache.get(posterPath);
        if (hit != null) {
            onLoaded.accept(hit);
            return;
        }
        executor.submit(() -> {
            try {
                BufferedImage image = isTmdbPath(posterPath) ? download(posterPath) : readFile(posterPath);
                cache.put(posterPath, image);
                SwingUtilities.invokeLater(() -> onLoaded.accept(image));
            } catch (IOException | InterruptedException e) {
                if (e instanceof InterruptedException) {
                    Thread.currentThread().interrupt();
                }
                SwingUtilities.invokeLater(onFailed);
            }
        });
    }

    private static BufferedImage readFile(String posterPath) throws IOException {
        BufferedImage image = ImageIO.read(Path.of(posterPath).toFile());
        if (image == null) {
            throw new IOException("unsupported image " + posterPath);
        }
        return shrink(image);
    }

    private static BufferedImage shrink(BufferedImage image) {
        if (image.getWidth() <= LOCAL_MAX_WIDTH) {
            return image;
        }
        int height = Math.round(image.getHeight() * (LOCAL_MAX_WIDTH / (float) image.getWidth()));
        BufferedImage small = new BufferedImage(LOCAL_MAX_WIDTH, height, BufferedImage.TYPE_INT_RGB);
        Graphics2D g = small.createGraphics();
        g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BICUBIC);
        g.drawImage(image, 0, 0, LOCAL_MAX_WIDTH, height, null);
        g.dispose();
        return small;
    }

    private BufferedImage download(String posterPath) throws IOException, InterruptedException {
        HttpRequest request = HttpRequest.newBuilder(URI.create(IMAGE_BASE + posterPath))
                .timeout(Duration.ofSeconds(10))
                .GET()
                .build();
        HttpResponse<InputStream> response = http.send(request, HttpResponse.BodyHandlers.ofInputStream());
        try (InputStream body = response.body()) {
            if (response.statusCode() != 200) {
                throw new IOException("TMDB image HTTP " + response.statusCode());
            }
            BufferedImage image = ImageIO.read(body);
            if (image == null) {
                throw new IOException("unsupported image " + posterPath);
            }
            return image;
        }
    }
}
