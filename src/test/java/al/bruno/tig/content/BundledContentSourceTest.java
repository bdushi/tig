package al.bruno.tig.content;

import org.junit.jupiter.api.Test;

import java.util.stream.Stream;

import static org.assertj.core.api.Assertions.assertThat;

class BundledContentSourceTest {
    private final SiteContent content = BundledContentSource.load();

    @Test
    void everyPhotoExists() {
        assertThat(content.projects().stream()
                .flatMap(project -> project.photos().stream())
                .flatMap(photo -> Stream.of(photo.url(), photo.thumbnailUrl())))
                .hasSize(2 * 27)
                .allSatisfy(url -> assertThat(getClass().getResource("/META-INF/resources" + url)).isNotNull());
    }

    @Test
    void menuAndButtonsLeadToExistingPages() {
        var paths = content.pages().stream().map(Page::path).toList();
        var buttons = content.pages().stream()
                .flatMap(page -> page.sections().stream())
                .flatMap(section -> section instanceof Section.Hero hero ? hero.buttons().stream() : Stream.empty());

        assertThat(Stream.concat(content.settings().menu().stream(), buttons))
                .hasSize(5)
                .allSatisfy(link -> assertThat(paths).contains(link.url()));
    }
}
