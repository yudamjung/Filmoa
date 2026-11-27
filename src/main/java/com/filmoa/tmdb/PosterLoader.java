package com.filmoa.tmdb;

import javax.imageio.ImageIO;
import javax.swing.SwingUtilities;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.io.InputStream;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.function.Consumer;
import java.util.regex.Pattern;

/**
 * TMDB 이미지 CDN에서 포스터를 비동기로 받아 메모리에 캐시한다.
 * 이미지 주소(image.tmdb.org)는 API 키 없이 받을 수 있고, poster_path는 TMDB 검색 결과(S02)에서 얻어 DB에 저장한다.
 * TODO(TMDB): 받은 포스터를 로컬 디스크에도 캐시해 오프라인에서도 보이게 한다.
 */
public final class PosterLoader {

    /** 카드 폭 147px(레티나 2배)에 맞는 크기. */
    private static final String IMAGE_BASE = "https://image.tmdb.org/t/p/w342";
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

    /** 이미 받아 둔 포스터. 없으면 null. */
    public BufferedImage cached(String posterPath) {
        return posterPath == null ? null : cache.get(posterPath);
    }

    /**
     * 포스터를 받아 EDT에서 onLoaded를 부른다. 실패하면 onFailed를 부른다(카드는 자리 색을 유지).
     */
    public void load(String posterPath, Consumer<BufferedImage> onLoaded, Runnable onFailed) {
        if (!isTmdbPath(posterPath)) {
            return;
        }
        BufferedImage hit = cache.get(posterPath);
        if (hit != null) {
            onLoaded.accept(hit);
            return;
        }
        executor.submit(() -> {
            try {
                BufferedImage image = download(posterPath);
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
