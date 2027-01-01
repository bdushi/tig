package al.bruno.tig.content;

import java.util.List;

/** @param icon shown in browser tabs and on phone home screens, may be null */
public record SiteSettings(String siteName, String description, Photo icon, Theme theme, List<Link> menu) {
}
