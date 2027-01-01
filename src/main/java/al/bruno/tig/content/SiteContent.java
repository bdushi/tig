package al.bruno.tig.content;

import java.util.List;

/** Everything the website shows, loaded as one consistent snapshot. */
public record SiteContent(SiteSettings settings, List<Page> pages, List<Project> projects, ContactInfo contact) {
}
