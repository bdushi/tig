package al.bruno.tig.content;

import java.util.List;
import java.util.Map;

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

    private <T> T required(String field, Class<T> type) {
        var value = fields.get(field);
        if (!type.isInstance(value)) {
            throw new IllegalStateException("%s '%s' has no valid '%s'".formatted(this.type, id, field));
        }
        return type.cast(value);
    }
}
