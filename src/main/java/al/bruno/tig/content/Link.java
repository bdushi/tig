package al.bruno.tig.content;

/** A menu item or button. The URL is a page path such as {@code /punet}, or an external address. */
public record Link(String label, String url) {
    public Link {
        if (!url.matches("(/|https://|mailto:|tel:).*")) {
            throw new IllegalArgumentException("Unsupported link address: " + url);
        }
    }

    /** Whether this leads to the page at {@code path} or, except for the home page, to a page above it. */
    public boolean isCurrent(String path) {
        return path.equals(url) || (!url.equals("/") && path.startsWith(url + "/"));
    }
}
