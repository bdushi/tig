package al.bruno.tig.content;

/** A menu item or button. The URL is a page path such as {@code /punet}, or an external address. */
public record Link(String label, String url) {
    public Link {
        if (!url.matches("(/|https://|mailto:|tel:).*")) {
            throw new IllegalArgumentException("Unsupported link address: " + url);
        }
    }

    public boolean isPage() {
        return url.startsWith("/") && !url.startsWith("//");
    }
}
