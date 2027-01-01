package al.bruno.tig.content;

import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;
import tools.jackson.databind.node.ObjectNode;
import com.sun.net.httpserver.HttpServer;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.net.InetAddress;
import java.net.InetSocketAddress;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.attribute.FileTime;
import java.time.Duration;
import java.time.Instant;
import java.util.List;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Stream;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/** Runs the real Contentful SDK against a local stub of the Content Delivery API that serves content.json. */
class ContentfulContentSourceTest {
    private static final Path FOLDER = Path.of("sites/saldime-tig");
    private static final JsonMapper JSON = new JsonMapper();
    private static final String LOCALES = """
            [{"code":"en-US","name":"English","default":true,"fallbackCode":null,
              "sys":{"id":"l","type":"Locale","version":1}}]""";

    private JsonNode content;
    private HttpServer server;
    private volatile boolean failing;

    @TempDir
    private Path cache;
    private final Set<String> downloads = ConcurrentHashMap.newKeySet();
    private volatile boolean downloadsFail;

    @BeforeEach
    void startServer() throws IOException {
        content = JSON.readTree(FOLDER.resolve("content.json"));
        server = HttpServer.create(new InetSocketAddress(InetAddress.getLoopbackAddress(), 0), 0);
        server.createContext("/", exchange -> {
            var path = exchange.getRequestURI().getPath();
            var body = JSON.writeValueAsBytes(path.endsWith("/locales") ? array(JSON.readTree(LOCALES))
                    : path.endsWith("/content_types") ? array(content.get("contentTypes"))
                    : entries());
            exchange.getResponseHeaders().add("Content-Type", "application/json");
            exchange.sendResponseHeaders(failing ? 500 : 200, body.length);
            try (var out = exchange.getResponseBody()) {
                out.write(body);
            }
        });
        server.start();
    }

    @AfterEach
    void stopServer() {
        server.stop(0);
    }

    @Test
    void givesTheSameSiteAsTheBundledContent() {
        var loaded = ContentMapper.map(new ContentfulContentSource(properties()).load());
        var bundled = new FolderContentSource(FOLDER).load();

        assertThat(loaded.contact()).isEqualTo(bundled.contact());
        assertThat(loaded).usingRecursiveComparison()
                .ignoringFieldsMatchingRegexes(".*[uU]rl")
                .ignoringCollectionOrderInFields("pages")
                .isEqualTo(bundled);
        assertThat(loaded.projects().getFirst().cover().thumbnailUrl())
                .startsWith("https://photos/ImpGazD/img6.jpg?").contains("w=800", "fm=webp");
        assertThat(loaded.settings().icon().url()).contains("icon.png?", "w=512", "fm=png");
    }

    @Test
    void keepsLastContentWhenContentfulFails() {
        rename("Emri i ri");
        var service = service();
        assertThat(service.settings().siteName()).isEqualTo("Emri i ri");

        failing = true;
        service.refresh();

        assertThat(service.settings().siteName()).isEqualTo("Emri i ri");
    }

    @Test
    void restartsWithLatestContentAndPhotosWhenContentfulFails() {
        rename("Emri i ri");
        var before = service();
        before.refresh();
        failing = true;
        downloadsFail = true;

        var after = service();
        after.refresh();

        assertThat(after.settings()).isEqualTo(before.settings());
        assertThat(after.settings().icon().url()).startsWith(PhotoCache.URL).endsWith(".png");
        assertThat(after.pages()).containsExactlyInAnyOrderElementsOf(before.pages());
        assertThat(after.projects()).isEqualTo(before.projects());
        assertThat(after.contact()).isEqualTo(before.contact());
        assertThat(photoUrls(after)).hasSize(2 * 27).allSatisfy(url ->
                assertThat(cache.resolve("photos").resolve(url.substring(PhotoCache.URL.length()))).exists());
    }

    @Test
    void showsPhotosFromContentfulUntilTheyAreSaved() {
        downloadsFail = true;
        var service = service();
        service.refresh();
        assertThat(photoUrls(service)).allSatisfy(url -> assertThat(url).startsWith("https://"));

        downloadsFail = false;
        service.refresh();
        assertThat(photoUrls(service)).allSatisfy(url -> assertThat(url).startsWith(PhotoCache.URL));

        // Saved photos are not downloaded again
        downloads.clear();
        service.refresh();
        assertThat(downloads).isEmpty();
    }

    @Test
    void deletesPhotosThatWereNotUsedForAWeek() throws IOException {
        var service = service();
        service.refresh();
        var old = FileTime.from(Instant.now().minus(Duration.ofDays(8)));
        var photos = cache.resolve("photos");
        var unused = Files.writeString(photos.resolve("unused.webp"), "x");
        var recent = Files.writeString(photos.resolve("recent.webp"), "x");
        var used = photos.resolve(photoUrls(service).getFirst().substring(PhotoCache.URL.length()));
        Files.setLastModifiedTime(unused, old);
        Files.setLastModifiedTime(used, old);

        service.refresh();

        assertThat(unused).doesNotExist();
        assertThat(recent).exists();
        assertThat(used).exists();
    }

    @Test
    void waitsForContentfulOnTheFirstStart() {
        failing = true;
        var service = service();
        assertThat(service.isAvailable()).isFalse();

        failing = false;
        service.retry();

        assertThat(service.isAvailable()).isTrue();
    }

    @Test
    void worksWithoutUsableCache() throws IOException {
        service();
        try (var files = Files.list(cache)) {
            Files.writeString(files.filter(Files::isRegularFile).findFirst().orElseThrow(), "{broken");
        }
        assertThat(service().settings().siteName()).isEqualTo("Saldime Tig");

        cache = Files.writeString(cache.resolve("file"), "not a folder");
        var service = service();
        service.refresh();
        assertThat(service.settings().siteName()).isEqualTo("Saldime Tig");
    }

    @Test
    void downloadsOnlyFromContentful() {
        var downloader = new PhotoDownloader();
        for (var url : List.of("http://images.ctfassets.net/x", "https://localhost/x", "https://ctfassets.net.example.com/x")) {
            assertThatThrownBy(() -> downloader.download(url)).hasMessageContaining("Not an image address");
        }
    }

    @Test
    void worksWithoutIcon() {
        ((ObjectNode) entry("settings").get("fields")).remove("icon");

        assertThat(service().settings().icon()).isNull();
    }

    private static List<String> photoUrls(ContentService service) {
        return service.projects().stream().flatMap(project -> project.photos().stream())
                .flatMap(photo -> Stream.of(photo.url(), photo.thumbnailUrl())).toList();
    }

    private void rename(String name) {
        ((ObjectNode) entry("settings").at("/fields/siteName")).put("en-US", name);
    }

    private ContentService service() {
        return new ContentService(properties(), new ContentProperties(FOLDER, cache), new PhotoDownloader() {
            @Override
            byte[] download(String url) throws IOException {
                if (downloadsFail) {
                    throw new IOException("down");
                }
                downloads.add(url);
                return url.getBytes();
            }
        });
    }

    private ContentfulProperties properties() {
        return new ContentfulProperties("space", "token", "master", Duration.ofMinutes(5),
                "http://127.0.0.1:%d/".formatted(server.getAddress().getPort()));
    }

    private JsonNode entry(String id) {
        for (var entry : content.get("entries")) {
            if (entry.at("/sys/id").asString().equals(id)) {
                return entry;
            }
        }
        throw new IllegalArgumentException(id);
    }

    private ObjectNode entries() {
        var response = array(delivered(content.get("entries")));
        response.putObject("includes").set("Asset", delivered(content.get("assets")));
        return response;
    }

    /** The Delivery API returns the fields of one locale directly, without the locale level of the import format. */
    private static JsonNode delivered(JsonNode resources) {
        var result = JSON.createArrayNode();
        for (var resource : resources) {
            var copy = (ObjectNode) resource.deepCopy();
            ((ObjectNode) copy.get("sys")).put("locale", "en-US");
            var fields = copy.putObject("fields");
            resource.get("fields").properties().forEach(
                    field -> fields.set(field.getKey(), field.getValue().get("en-US")));
            result.add(copy);
        }
        return result;
    }

    private static ObjectNode array(JsonNode items) {
        var array = JSON.createObjectNode().put("total", items.size()).put("skip", 0).put("limit", 1000);
        array.putObject("sys").put("type", "Array");
        array.set("items", items);
        return array;
    }
}
