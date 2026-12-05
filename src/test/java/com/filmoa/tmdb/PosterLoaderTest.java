package com.filmoa.tmdb;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import javax.imageio.ImageIO;
import javax.swing.SwingUtilities;
import java.awt.image.BufferedImage;
import java.nio.file.Path;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicReference;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class PosterLoaderTest {

    @Test
    void loadsPosterFileChosenOnThisComputerAndShrinksLargeOnes(@TempDir Path dir) throws Exception {
        Path file = dir.resolve("poster.png");
        ImageIO.write(new BufferedImage(2000, 3000, BufferedImage.TYPE_INT_RGB), "png", file.toFile());
        String path = file.toAbsolutePath().toString();
        assertTrue(PosterLoader.isLocalFile(path));
        assertFalse(PosterLoader.isLocalFile("/abc.jpg"));

        CountDownLatch done = new CountDownLatch(1);
        AtomicReference<BufferedImage> loaded = new AtomicReference<>();
        SwingUtilities.invokeAndWait(() -> PosterLoader.get().load(path, image -> {
            loaded.set(image);
            done.countDown();
        }, done::countDown));

        assertTrue(done.await(10, TimeUnit.SECONDS));
        assertEquals(684, loaded.get().getWidth());
        assertEquals(1026, loaded.get().getHeight());
    }
}
