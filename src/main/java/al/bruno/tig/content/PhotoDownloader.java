package al.bruno.tig.content;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse.BodyHandlers;
import java.time.Duration;

/** Downloads WebP and PNG images from Contentful's image servers. */
class PhotoDownloader {
    private static final int MAX_BYTES = 20 * 1024 * 1024;

    private final HttpClient client = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(10)).build();

    byte[] download(String url) throws IOException, InterruptedException {
        var uri = URI.create(url);
        // The address comes from the content, so it must not lead to other servers
        if (!"https".equals(uri.getScheme()) || uri.getHost() == null || !uri.getHost().endsWith(".ctfassets.net")) {
            throw new IOException("Not an image address of Contentful: " + url);
        }
        var request = HttpRequest.newBuilder(uri).timeout(Duration.ofSeconds(30)).build();
        var response = client.send(request, BodyHandlers.ofInputStream());
        try (var body = response.body()) {
            var type = response.headers().firstValue("Content-Type").orElse("");
            if (response.statusCode() != 200 || !type.matches("image/(webp|png).*")) {
                throw new IOException("Unexpected answer %d %s: %s".formatted(response.statusCode(), type, url));
            }
            var image = body.readNBytes(MAX_BYTES + 1);
            if (image.length > MAX_BYTES) {
                throw new IOException("Image is too large: " + url);
            }
            return image;
        }
    }
}
