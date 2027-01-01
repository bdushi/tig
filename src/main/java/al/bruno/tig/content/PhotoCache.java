package al.bruno.tig.content;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.nio.file.attribute.FileTime;
import java.time.Duration;
import java.time.Instant;
import java.util.Set;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.Collectors;

/**
 * Keeps copies of Contentful's photos, so the website can show them without Contentful.
 * A changed photo gets a new address in Contentful, so a saved file never has to be updated.
 */
final class PhotoCache {
    static final String URL = "/media/";
    private static final Duration KEEP_UNUSED = Duration.ofDays(7);
    private static final Logger log = LoggerFactory.getLogger(PhotoCache.class);

    private final Path directory;
    private final PhotoDownloader downloader;

    PhotoCache(Path directory, PhotoDownloader downloader) {
        this.directory = directory;
        this.downloader = downloader;
    }

    /** The photo with the addresses of the saved files. Files that are missing still come from Contentful. */
    Photo local(Photo photo) {
        return new Photo(local(photo.url()), local(photo.thumbnailUrl()), photo.alt());
    }

    private String local(String url) {
        return Files.exists(file(url)) ? URL + file(url).getFileName() : url;
    }

    private Path file(String url) {
        return directory.resolve(Hash.of(url) + (url.contains("fm=png") ? ".png" : ".webp"));
    }

    /** Downloads missing files, a few at a time. Those that fail are tried again next time. */
    void download(Set<String> urls) throws IOException {
        Files.createDirectories(directory);
        var missing = urls.stream().filter(url -> !Files.exists(file(url))).toList();
        if (missing.isEmpty()) {
            return;
        }
        var failed = new AtomicInteger();
        try (var executor = Executors.newFixedThreadPool(4)) {
            missing.forEach(url -> executor.submit(() -> {
                try {
                    write(file(url), downloader.download(url));
                } catch (IOException | RuntimeException e) {
                    failed.incrementAndGet();
                    log.warn("Could not save photo: {}", e.toString());
                }
                return null;
            }));
        }
        log.info("Saved {} photos from Contentful, {} failed", missing.size() - failed.get(), failed);
    }

    /** Deletes files that have not been used for a week. Until then an open page may still show them. */
    void deleteUnused(Set<String> urls) throws IOException {
        var used = urls.stream().map(this::file).collect(Collectors.toSet());
        var now = Instant.now();
        try (var files = Files.newDirectoryStream(directory, "*.{webp,png}")) {
            for (var file : files) {
                var lastUsed = Files.getLastModifiedTime(file).toInstant();
                if (used.contains(file)) {
                    if (lastUsed.isBefore(now.minus(Duration.ofDays(1)))) {
                        Files.setLastModifiedTime(file, FileTime.from(now));
                    }
                } else if (lastUsed.isBefore(now.minus(KEEP_UNUSED))) {
                    Files.delete(file);
                }
            }
        }
    }

    /** Never leaves a half-written file, even when the application is stopped. */
    static void write(Path file, byte[] data) throws IOException {
        var temporary = Files.createTempFile(file.getParent(), "new", ".tmp");
        try {
            Files.write(temporary, data);
            Files.move(temporary, file, StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING);
        } finally {
            Files.deleteIfExists(temporary);
        }
    }
}
