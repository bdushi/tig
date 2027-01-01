package al.bruno.tig.content;

import org.springframework.boot.context.properties.ConfigurationProperties;

import java.nio.file.Files;
import java.nio.file.Path;

/**
 * @param location       folder with content.json and photos, shown when Contentful is not configured
 * @param cacheDirectory where the latest content and photos from Contentful are saved
 */
@ConfigurationProperties("content")
public record ContentProperties(Path location, Path cacheDirectory) {

    boolean hasLocation() {
        return Files.exists(location.resolve("content.json"));
    }

    /** Served at {@link PhotoCache#URL}. */
    public Path photoDirectory() {
        return cacheDirectory.resolve("photos");
    }
}
