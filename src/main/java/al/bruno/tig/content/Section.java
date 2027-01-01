package al.bruno.tig.content;

import java.util.List;

/** A building block of a page. */
public sealed interface Section {

    String title();

    record Hero(String title, String text, Photo image, List<Link> buttons) implements Section {
        public List<String> paragraphs() {
            return splitParagraphs(text);
        }
    }

    record Welding(String title, List<Step> steps) implements Section {
    }

    record Step(String name, String description) {
    }

    record Projects(String title, boolean showFilter) implements Section {
    }

    /** Contact details with the contact form, or with an optional button (may be null). */
    record Contact(String title, boolean showForm, Link button) implements Section {
    }

    record Text(String title, String text) implements Section {
        public List<String> paragraphs() {
            return splitParagraphs(text);
        }
    }

    /** Empty lines separate paragraphs. */
    private static List<String> splitParagraphs(String text) {
        return List.of(text.strip().split("\\R\\s*\\R"));
    }
}
