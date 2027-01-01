package al.bruno.tig.content;

import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;

import java.nio.file.Path;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.StreamSupport;

/**
 * Reads a folder with content.json and its photos, in the format that is imported into Contentful.
 * Shown when Contentful is not configured.
 */
final class FolderContentSource {
    private static final String LOCALE = "en-US";

    private final Map<String, JsonNode> entries = new HashMap<>();
    private final Map<String, JsonNode> assets = new HashMap<>();

    FolderContentSource(Path folder) {
        var content = new JsonMapper().readTree(folder.resolve("content.json"));
        content.get("entries").forEach(entry -> entries.put(id(entry), entry));
        content.get("assets").forEach(asset -> assets.put(id(asset), asset));
    }

    SiteContent load() {
        return ContentMapper.map(entries.values().stream().map(this::entry).toList());
    }

    private Entry entry(JsonNode source) {
        var fields = new HashMap<String, Object>();
        source.get("fields").properties().forEach(
                field -> fields.put(field.getKey(), value(field.getValue().get(LOCALE))));
        return new Entry(id(source), id(source.get("sys").get("contentType")), fields);
    }

    private Object value(JsonNode value) {
        if (value.isArray()) {
            return list(value);
        }
        if (value.isObject()) {
            var isAsset = value.at("/sys/linkType").asString().equals("Asset");
            return isAsset ? photo(assets.get(id(value))) : entry(entries.get(id(value)));
        }
        if (value.isBoolean()) {
            return value.booleanValue();
        }
        return value.isNumber() ? value.numberValue() : value.stringValue();
    }

    private List<Object> list(JsonNode values) {
        return StreamSupport.stream(values.spliterator(), false).map(this::value).toList();
    }

    /** The files are in the photos folder, each with an 800px wide copy. */
    private static Photo photo(JsonNode asset) {
        var fields = asset.get("fields");
        var url = fields.get("file").get(LOCALE).get("url").asString().substring(1);
        return new Photo(url, url.replace(".jpg", "-800.jpg"), fields.get("title").get(LOCALE).asString());
    }

    private static String id(JsonNode resource) {
        return resource.get("sys").get("id").asString();
    }
}
