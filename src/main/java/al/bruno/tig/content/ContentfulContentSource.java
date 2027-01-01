package al.bruno.tig.content;

import com.contentful.java.cda.CDAAsset;
import com.contentful.java.cda.CDAClient;
import com.contentful.java.cda.CDAEntry;
import com.contentful.java.cda.image.ImageOption;

import java.util.HashMap;
import java.util.List;

import static com.contentful.java.cda.image.ImageOption.Format.png;
import static com.contentful.java.cda.image.ImageOption.Format.webp;

/** Reads the published entries from Contentful. */
final class ContentfulContentSource {
    private final CDAClient client;

    ContentfulContentSource(ContentfulProperties properties) {
        var builder = CDAClient.builder()
                .setSpace(properties.spaceId())
                .setToken(properties.deliveryToken())
                .setEnvironment(properties.environment());
        if (properties.hasEndpoint()) {
            builder.setEndpoint(properties.endpoint());
        }
        client = builder.build();
    }

    List<Entry> load() {
        // The SDK caches content types, which would hide changes to the content model
        client.clearCache();
        return client.fetch(CDAEntry.class).include(3).limit(1000).all().items().stream()
                .map(resource -> entry((CDAEntry) resource))
                .toList();
    }

    private static Entry entry(CDAEntry source) {
        var fields = new HashMap<String, Object>();
        source.rawFields().keySet().forEach(name -> fields.put(name, source.getField(name) instanceof CDAAsset asset
                && name.equals("icon") ? icon(asset) : value(source.getField(name))));
        return new Entry(source.id(), source.contentType().id(), fields);
    }

    private static Object value(Object value) {
        return switch (value) {
            case CDAEntry entry -> entry(entry);
            case CDAAsset asset -> photo(asset);
            case List<?> list -> list.stream().map(ContentfulContentSource::value).toList();
            case null, default -> value;
        };
    }

    private static Photo photo(CDAAsset asset) {
        return new Photo(resized(asset, 2000, webp), resized(asset, 800, webp), title(asset));
    }

    private static String title(CDAAsset asset) {
        return asset.title() == null ? "" : asset.title();
    }

    /** PNG, because not every browser and phone accepts WebP icons. */
    private static Photo icon(CDAAsset asset) {
        return new Photo(resized(asset, 512, png), resized(asset, 180, png), title(asset));
    }

    private static String resized(CDAAsset asset, int width, ImageOption.Format format) {
        return asset.urlForImageWith(
                ImageOption.https(), ImageOption.widthOf(width), ImageOption.formatOf(format));
    }
}
