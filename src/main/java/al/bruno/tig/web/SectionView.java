package al.bruno.tig.web;

import al.bruno.tig.content.Page;
import al.bruno.tig.content.Section;

import java.util.List;
import java.util.stream.IntStream;

/** A section with the template that shows it. The first section's title is the title of the page. */
public record SectionView(Section section, String template, boolean first, String id) {

    static List<SectionView> of(Page page) {
        return IntStream.range(0, page.sections().size())
                .mapToObj(i -> new SectionView(
                        page.sections().get(i), template(page.sections().get(i)), i == 0, "section-" + (i + 1)))
                .toList();
    }

    private static String template(Section section) {
        return switch (section) {
            case Section.Hero hero -> "sections/hero";
            case Section.Welding welding -> "sections/welding";
            case Section.Projects projects -> "sections/projects";
            case Section.Contact contact -> "sections/contact";
            case Section.Text text -> "sections/text";
        };
    }

    /** Keeps the visitor at this section after following a link within it. */
    public String anchor() {
        return first ? "" : "#" + id;
    }
}
