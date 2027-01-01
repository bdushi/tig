package al.bruno.tig.web;

import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

/** Title, description and link preview of a page. {@code image} may be null. */
public record PageMeta(String title, String description, String url, String image) {

    static PageMeta of(String title, String description, String path, String image) {
        return new PageMeta(title, description, absolute(path), image == null ? null : absolute(image));
    }

    static String absolute(String url) {
        return url.startsWith("/")
                ? ServletUriComponentsBuilder.fromCurrentContextPath().path(url).encode().toUriString()
                : url;
    }
}
