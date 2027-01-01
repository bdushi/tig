package al.bruno.tig.content;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.StreamSupport;

/**
 * Reads content.json, the file that is also imported into Contentful.
 * Shown until Contentful is configured, or when it cannot be reached at startup.
 */
final class BundledContentSource {
    private static final String LOCALE = "en-US";

    private final Map<String, JsonNode> entries = new HashMap<>();
    private final Map<String, JsonNode> assets = new HashMap<>();

    private BundledContentSource(JsonNode content) {
        content.get("entries").forEach(entry -> entries.put(id(entry), entry));
        content.get("assets").forEach(asset -> assets.put(id(asset), asset));
    }

    static SiteContent load() {
        try (var json = BundledContentSource.class.getResourceAsStream("/content.json")) {
            var source = new BundledContentSource(new ObjectMapper().readTree(json));
            return ContentMapper.map(source.entries.values().stream().map(source::entry).toList());
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    private Entry entry(JsonNode source) {
        var fields = new HashMap<String, Object>();
        source.get("fields").fields().forEachRemaining(
                field -> fields.put(field.getKey(), value(field.getValue().get(LOCALE))));
        return new Entry(id(source), id(source.get("sys").get("contentType")), fields);
    }

    private Object value(JsonNode value) {
        if (value.isArray()) {
            return list(value);
        }
        if (value.isObject()) {
            var isAsset = value.at("/sys/linkType").asText().equals("Asset");
            return isAsset ? photo(assets.get(id(value))) : entry(entries.get(id(value)));
        }
        if (value.isBoolean()) {
            return value.booleanValue();
        }
        return value.isNumber() ? value.numberValue() : value.textValue();
    }

    private List<Object> list(JsonNode values) {
        return StreamSupport.stream(values.spliterator(), false).map(this::value).toList();
    }

    /** The files are bundled in META-INF/resources, each with an 800px wide copy. */
    private static Photo photo(JsonNode asset) {
        var fields = asset.get("fields");
        var url = fields.get("file").get(LOCALE).get("url").asText().substring(1);
        return new Photo(url, url.replace(".jpg", "-800.jpg"), fields.get("title").get(LOCALE).asText());
    }

    private static String id(JsonNode resource) {
        return resource.get("sys").get("id").asText();
    }
}
