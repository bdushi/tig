package al.bruno.tig.content;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.UnaryOperator;
import java.util.stream.Stream;

/** A content entry with its links resolved: field values are plain values, {@link Entry}, {@link Photo} or lists. */
record Entry(String id, String type, Map<String, Object> fields) {

    String text(String field) {
        return required(field, String.class);
    }

    String text(String field, String fallback) {
        return fields.get(field) == null ? fallback : text(field);
    }

    int number(String field) {
        return required(field, Number.class).intValue();
    }

    boolean flag(String field) {
        return Boolean.TRUE.equals(fields.get(field));
    }

    Photo photo(String field) {
        return required(field, Photo.class);
    }

    Entry entry(String field) {
        return required(field, Entry.class);
    }

    boolean has(String field) {
        return fields.get(field) != null;
    }

    <T> List<T> list(String field, Class<T> type) {
        if (!has(field)) {
            return List.of();
        }
        List<?> values = required(field, List.class);
        return values.stream().<T>map(type::cast).toList();
    }

    /** All photos in this entry, also those of linked entries. */
    Stream<Photo> photos() {
        return fields.values().stream().flatMap(Entry::photos);
    }

    private static Stream<Photo> photos(Object value) {
        return switch (value) {
            case Photo photo -> Stream.of(photo);
            case Entry entry -> entry.photos();
            case List<?> list -> list.stream().flatMap(Entry::photos);
            case null, default -> Stream.empty();
        };
    }

    /** A copy of this entry in which every photo is replaced. */
    Entry withPhotos(UnaryOperator<Photo> replace) {
        var replaced = new HashMap<String, Object>();
        fields.forEach((name, value) -> replaced.put(name, withPhotos(value, replace)));
        return new Entry(id, type, replaced);
    }

    private static Object withPhotos(Object value, UnaryOperator<Photo> replace) {
        return switch (value) {
            case Photo photo -> replace.apply(photo);
            case Entry entry -> entry.withPhotos(replace);
            case List<?> list -> list.stream().map(item -> withPhotos(item, replace)).toList();
            case null, default -> value;
        };
    }

    private <T> T required(String field, Class<T> type) {
        var value = fields.get(field);
        if (!type.isInstance(value)) {
            throw new IllegalStateException("%s '%s' has no valid '%s'".formatted(this.type, id, field));
        }
        return type.cast(value);
    }
}
