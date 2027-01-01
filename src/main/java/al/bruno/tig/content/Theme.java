package al.bruno.tig.content;

/** Look of the whole site. */
public record Theme(
        Color primary, Color accent, Color background, Color surface, Color text, Font font, int cornerRadius) {

    public enum Font {
        SAIRA("'Saira', system-ui, sans-serif"),
        SANS("system-ui, sans-serif"),
        SERIF("Georgia, 'Times New Roman', serif");

        private final String css;

        Font(String css) {
            this.css = css;
        }
    }

    /** The CSS variables that static/assets/styles.css is built on. */
    public String toCss() {
        return """
                html {
                  --primary: %s;
                  --on-primary: %s;
                  --accent: %s;
                  --on-accent: %s;
                  --background: %s;
                  --surface: %s;
                  --text: %s;
                  --font: %s;
                  --radius: %dpx;
                }
                """.formatted(primary, primary.readable(background, text), accent, accent.readable(text, background),
                background, surface, text, font.css, cornerRadius);
    }
}
