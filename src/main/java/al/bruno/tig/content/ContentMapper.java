package al.bruno.tig.content;

import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.stream.Stream;

/** Builds the site from content entries. The content types are defined in content.json. */
final class ContentMapper {

    private ContentMapper() {
    }

    static SiteContent map(List<Entry> entries) {
        return new SiteContent(
                settings(single(entries, "siteSettings")),
                ofType(entries, "page").map(ContentMapper::page).toList(),
                ofType(entries, "project")
                        .sorted(Comparator.comparingInt(entry -> entry.number("order")))
                        .map(ContentMapper::project)
                        .toList(),
                contact(single(entries, "contactInfo"))
        );
    }

    private static Stream<Entry> ofType(List<Entry> entries, String type) {
        return entries.stream().filter(entry -> entry.type().equals(type));
    }

    private static Entry single(List<Entry> entries, String type) {
        return ofType(entries, type).findFirst()
                .orElseThrow(() -> new IllegalStateException("No published '%s' entry".formatted(type)));
    }

    private static SiteSettings settings(Entry entry) {
        return new SiteSettings(
                entry.text("siteName"),
                entry.text("description"),
                entry.has("icon") ? entry.photo("icon") : null,
                theme(entry.entry("theme")),
                links(entry, "menu")
        );
    }

    private static Theme theme(Entry entry) {
        return new Theme(
                new Color(entry.text("primaryColor")),
                new Color(entry.text("accentColor")),
                new Color(entry.text("backgroundColor")),
                new Color(entry.text("surfaceColor")),
                new Color(entry.text("textColor")),
                Theme.Font.valueOf(entry.text("font").toUpperCase(Locale.ROOT)),
                entry.number("cornerRadius")
        );
    }

    private static List<Link> links(Entry entry, String field) {
        return entry.list(field, Entry.class).stream().map(ContentMapper::link).toList();
    }

    private static Link link(Entry entry) {
        return new Link(entry.text("label"), entry.text("url"));
    }

    private static Page page(Entry entry) {
        return new Page(
                entry.text("title"),
                entry.text("path"),
                entry.list("sections", Entry.class).stream().map(ContentMapper::section).toList()
        );
    }

    private static Section section(Entry entry) {
        var title = entry.text("title");
        return switch (entry.type()) {
            case "heroSection" ->
                    new Section.Hero(title, entry.text("text"), entry.photo("image"), links(entry, "buttons"));
            case "weldingSection" -> new Section.Welding(title, entry.list("steps", Entry.class).stream()
                    .map(step -> new Section.Step(step.text("name"), step.text("description")))
                    .toList());
            case "projectsSection" -> new Section.Projects(title, entry.flag("showFilter"));
            case "contactSection" -> new Section.Contact(
                    title, entry.flag("showForm"), entry.has("button") ? link(entry.entry("button")) : null);
            case "textSection" -> new Section.Text(title, entry.text("text"));
            default -> throw new IllegalStateException("Unknown section type: " + entry.type());
        };
    }

    private static Project project(Entry entry) {
        var photos = entry.list("photos", Photo.class);
        if (photos.isEmpty()) {
            throw new IllegalStateException("Project '%s' has no published photos".formatted(entry.id()));
        }
        var category = entry.entry("category");
        return new Project(
                entry.text("slug"),
                entry.text("name"),
                new Category(category.text("name"), new Color(category.text("color"))),
                entry.has("coverImage") ? entry.photo("coverImage") : photos.getFirst(),
                photos
        );
    }

    private static ContactInfo contact(Entry entry) {
        return new ContactInfo(
                entry.text("name"),
                entry.list("phones", String.class),
                entry.text("email"),
                entry.text("address", "")
        );
    }
}
