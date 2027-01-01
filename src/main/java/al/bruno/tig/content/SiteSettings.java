package al.bruno.tig.content;

import java.util.List;

public record SiteSettings(String siteName, String description, Theme theme, List<Link> menu) {
}
