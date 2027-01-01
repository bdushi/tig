package al.bruno.tig.content;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import com.sun.net.httpserver.HttpServer;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.net.InetAddress;
import java.net.InetSocketAddress;
import java.time.Duration;

import static org.assertj.core.api.Assertions.assertThat;

/** Runs the real Contentful SDK against a local stub of the Content Delivery API that serves content.json. */
class ContentfulContentSourceTest {
    private static final ObjectMapper JSON = new ObjectMapper();
    private static final String LOCALES = """
            [{"code":"en-US","name":"English","default":true,"fallbackCode":null,
              "sys":{"id":"l","type":"Locale","version":1}}]""";

    private JsonNode content;
    private HttpServer server;
    private volatile boolean failing;

    @BeforeEach
    void startServer() throws IOException {
        content = JSON.readTree(getClass().getResource("/content.json"));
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
        var loaded = new ContentfulContentSource(properties()).load();
        var bundled = BundledContentSource.load();

        assertThat(loaded.settings()).isEqualTo(bundled.settings());
        assertThat(loaded.contact()).isEqualTo(bundled.contact());
        assertThat(loaded).usingRecursiveComparison()
                .ignoringFieldsMatchingRegexes(".*[uU]rl")
                .ignoringCollectionOrderInFields("pages")
                .isEqualTo(bundled);
        assertThat(loaded.projects().getFirst().cover().thumbnailUrl())
                .startsWith("https://photos/ImpGazD/img6.jpg?").contains("w=800", "fm=webp");
    }

    @Test
    void keepsLastContentWhenContentfulFails() {
        var settings = (ObjectNode) entry("settings").at("/fields/siteName");
        settings.put("en-US", "Emri i ri");
        var service = new ContentService(properties());
        assertThat(service.settings().siteName()).isEqualTo("Emri i ri");

        failing = true;
        service.refresh();

        assertThat(service.settings().siteName()).isEqualTo("Emri i ri");
    }

    @Test
    void showsBundledContentWhenContentfulFailsAtStartup() {
        failing = true;

        assertThat(new ContentService(properties()).settings().siteName()).isEqualTo("Saldime Tig");
    }

    private ContentfulProperties properties() {
        return new ContentfulProperties("space", "token", "master", Duration.ofMinutes(5),
                "http://127.0.0.1:%d/".formatted(server.getAddress().getPort()));
    }

    private JsonNode entry(String id) {
        for (var entry : content.get("entries")) {
            if (entry.at("/sys/id").asText().equals(id)) {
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
            ObjectNode copy = resource.deepCopy();
            ((ObjectNode) copy.get("sys")).put("locale", "en-US");
            var fields = copy.putObject("fields");
            resource.get("fields").fields().forEachRemaining(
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
