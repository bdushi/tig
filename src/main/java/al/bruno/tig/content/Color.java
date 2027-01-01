package al.bruno.tig.content;

/** A colour such as {@code #0b4a94}. Validated because it ends up in the page's CSS. */
public record Color(String hex) {
    public Color {
        if (!hex.matches("#[0-9a-fA-F]{6}")) {
            throw new IllegalArgumentException("Not a colour like #0b4a94: " + hex);
        }
    }

    /** The more readable of two text colours on this background. */
    public Color readable(Color first, Color second) {
        return contrast(first) >= contrast(second) ? first : second;
    }

    /** WCAG contrast ratio, from 1 to 21. */
    double contrast(Color other) {
        var lighter = Math.max(luminance(), other.luminance());
        var darker = Math.min(luminance(), other.luminance());
        return (lighter + 0.05) / (darker + 0.05);
    }

    private double luminance() {
        return 0.2126 * channel(1) + 0.7152 * channel(3) + 0.0722 * channel(5);
    }

    private double channel(int start) {
        var value = Integer.parseInt(hex.substring(start, start + 2), 16) / 255.0;
        return value <= 0.04045 ? value / 12.92 : Math.pow((value + 0.055) / 1.055, 2.4);
    }

    @Override
    public String toString() {
        return hex;
    }
}
