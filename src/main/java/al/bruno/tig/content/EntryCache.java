package al.bruno.tig.content;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

/**
 * Saves the latest entries from Contentful, for starting when Contentful cannot be reached.
 * Entries rather than the finished {@link SiteContent}, so a newer version of the website can read them too.
 */
final class EntryCache {
    private static final Logger log = LoggerFactory.getLogger(EntryCache.class);
    private static final JsonMapper JSON = new JsonMapper();

    private final Path file;

    EntryCache(Path file) {
        this.file = file;
    }

    void save(List<Entry> entries) throws IOException {
        var json = JSON.writeValueAsBytes(toJson(entries));
        Files.createDirectories(file.getParent());
        if (!Files.exists(file) || !Arrays.equals(json, Files.readAllBytes(file))) {
            PhotoCache.write(file, json);
        }
    }

    /** The saved entries, or an empty list when there are none or they cannot be read. */
    List<Entry> load() {
        if (!Files.exists(file)) {
            return List.of();
        }
        try {
            return JSON.readTree(Files.readAllBytes(file)).valueStream().map(node -> (Entry) fromJson(node)).toList();
        } catch (IOException | RuntimeException e) {
            log.warn("Could not read the saved content", e);
            return List.of();
        }
    }

    private static Object toJson(Object value) {
        return switch (value) {
            case Entry entry -> {
                // Sorted, so that unchanged content gives the same file
                var fields = new TreeMap<String, Object>();
                entry.fields().forEach((name, field) -> fields.put(name, toJson(field)));
                yield Map.of("entry", List.of(entry.id(), entry.type(), fields));
            }
            case Photo photo -> Map.of("photo", List.of(photo.url(), photo.thumbnailUrl(), photo.alt()));
            case List<?> list -> list.stream().map(EntryCache::toJson).toList();
            case null, default -> value;
        };
    }

    private static Object fromJson(JsonNode node) {
        if (node.isArray()) {
            return node.valueStream().map(EntryCache::fromJson).toList();
        }
        if (node.has("entry")) {
            var entry = node.get("entry");
            var fields = new HashMap<String, Object>();
            entry.get(2).properties().forEach(field -> fields.put(field.getKey(), fromJson(field.getValue())));
            return new Entry(entry.get(0).stringValue(), entry.get(1).stringValue(), fields);
        }
        if (node.has("photo")) {
            var photo = node.get("photo");
            return new Photo(photo.get(0).stringValue(), photo.get(1).stringValue(), photo.get(2).stringValue());
        }
        if (node.isNull()) {
            return null;
        }
        if (node.isBoolean()) {
            return node.booleanValue();
        }
        return node.isNumber() ? node.numberValue() : node.stringValue();
    }
}
