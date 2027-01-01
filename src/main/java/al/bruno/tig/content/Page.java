package al.bruno.tig.content;

import java.util.List;

/** A page at {@code path}, for example {@code /} or {@code /punet}, made up of sections. */
public record Page(String title, String path, List<Section> sections) {
}
